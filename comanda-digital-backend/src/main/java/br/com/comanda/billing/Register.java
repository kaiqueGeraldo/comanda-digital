package br.com.comanda.billing;

import br.com.comanda.audit.Audit;
import br.com.comanda.identity.Account;
import br.com.comanda.ordering.Commands;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.*;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.*;
import org.springframework.web.bind.annotation.*;
import static br.com.comanda.billing.Settlement.*;

@RestController
@RequestMapping("/cash-register/shifts")
class Register {
    private final JdbcTemplate db;
    private final Commands commands;
    private final Audit audit;
    private final ApplicationEventPublisher events;

    Register(JdbcTemplate db,Commands commands,Audit audit,ApplicationEventPublisher events) {
        this.db=db;
        this.commands=commands;
        this.audit=audit;
        this.events=events;
    }

    record Settings(ZoneId zone,LocalTime cut,boolean waiter,BigDecimal rate) {
        LocalDate date(Timestamp at) { return day(at.toInstant(),zone,cut); }
        void authorize(Account actor) {
            if ("WAITER".equals(actor.role()) && !waiter) throw ApiFailure.denied();
        }
    }

    Settings settings(UUID tenant) {
        return db.queryForObject("""
                select timezone,business_day_start,allow_waiter_close_order,service_fee_percentage
                from tenant_settings s join tenant t on t.id=s.tenant_id where tenant_id=? for share of s
                """,(r,n)->new Settings(ZoneId.of(r.getString(1)),r.getObject(2,LocalTime.class),
                r.getBoolean(3),r.getBigDecimal(4)),tenant);
    }

    record Shift(UUID shiftId,String status,UUID openedBy,Instant openedAt,String openingFloat,LocalDate operationalDate,
                 UUID closedBy,Instant closedAt,long version) {
        void requireOpen() {
            if (!status.equals("OPEN")) throw new ApiFailure(409,"SHIFT_CLOSED","Turno encerrado.");
        }
    }
    record Current(Shift shift,UUID lastClosedShiftId) {}
    record Open(String openingFloat) {}
    record Move(String type,String amount,String reason) {}
    record ExpectedAmounts(String CASH,String PIX,String CREDIT_CARD,String DEBIT_CARD) {
        void validate() {
            amount("expectedTotals",CASH,29,true);
            amount("expectedTotals",PIX,29,false);
            amount("expectedTotals",CREDIT_CARD,29,false);
            amount("expectedTotals",DEBIT_CARD,29,false);
        }
        List<String> values() { return List.of(CASH,PIX,CREDIT_CARD,DEBIT_CARD); }
    }
    record CountedAmounts(String CASH,String PIX,String CREDIT_CARD,String DEBIT_CARD) {
        List<String> values() {
            for (var v:Arrays.asList(CASH,PIX,CREDIT_CARD,DEBIT_CARD)) amount("countedAmounts",v,28,false);
            return List.of(CASH,PIX,CREDIT_CARD,DEBIT_CARD);
        }
    }
    record Totals(Long paymentCount,Long movementCount,String depositAmount,String withdrawalAmount,
                  String cashAppliedAmount,ExpectedAmounts expectedAmounts) {
        void validate() {
            Commands.revision(paymentCount);
            Commands.revision(movementCount);
            amount("expectedTotals",depositAmount,29,false);
            amount("expectedTotals",withdrawalAmount,29,false);
            amount("expectedTotals",cashAppliedAmount,29,false);
            if (expectedAmounts==null) throw ApiFailure.invalid("expectedTotals");
            expectedAmounts.validate();
        }
    }
    record Close(Long version,Totals expectedTotals,CountedAmounts countedAmounts) {}
    record Line(String method,String expectedAmount,String countedAmount,String differenceAmount) {}
    record Report(Shift shift,Totals totals,List<Line> reconciliation) {}
    static final List<String> METHODS=List.of("CASH","PIX","CREDIT_CARD","DEBIT_CARD");

    Shift find(UUID tenant,UUID id,String lock) {
        String sql="select * from cash_register_shift where tenant_id=? and "+(id==null?"status='OPEN'":"id=?")+lock;
        return db.query(sql,(r,n)->new Shift(r.getObject("id",UUID.class),r.getString("status"),
                r.getObject("opened_by",UUID.class),r.getTimestamp("opened_at").toInstant(),r.getString("opening_float"),
                r.getObject("operational_date",LocalDate.class),r.getObject("closed_by",UUID.class),
                Optional.ofNullable(r.getTimestamp("closed_at")).map(Timestamp::toInstant).orElse(null),r.getLong("version")),
                id==null?new Object[]{tenant}:new Object[]{tenant,id}).stream().findFirst().orElse(null);
    }

    private Shift require(UUID tenant,UUID id,String lock) {
        var shift=find(tenant,id,lock);
        if (shift==null) throw ApiFailure.missing();
        return shift;
    }

    Timestamp now(Shift shift) {
        return db.queryForObject("select greatest(clock_timestamp(),?::timestamptz)",Timestamp.class,
                shift==null?null:Timestamp.from(shift.openedAt));
    }

    @GetMapping("/current")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Current current(@AuthenticationPrincipal Account actor,HttpServletRequest http) {
        if (http.getQueryString()!=null) throw ApiFailure.invalid("query");
        return new Current(find(actor.tenantId(),null,""),db.queryForList("""
                select id from cash_register_shift where tenant_id=? and status='CLOSED'
                order by closed_at desc,id desc limit 1
                """,UUID.class,actor.tenantId()).stream().findFirst().orElse(null));
    }

    @GetMapping("/{id}")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Report report(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        if (http.getQueryString()!=null) throw ApiFailure.invalid("query");
        UUID tenant=actor.tenantId(),target=StoreInput.uuid(id);
        var shift=require(tenant,target,"");
        var lines=db.query("""
                select method,expected_amount,counted_amount,difference_amount from shift_reconciliation
                where tenant_id=? and shift_id=? order by array_position(array['CASH','PIX','CREDIT_CARD','DEBIT_CARD'],method)
                """,(r,n)->new Line(r.getString(1),r.getString(2),r.getString(3),r.getString(4)),tenant,target);
        return new Report(shift,totals(tenant,shift,lines),lines);
    }

    private Totals totals(UUID tenant,Shift shift,List<Line> lines) {
        var sums=new HashMap<String,BigDecimal>();
        long payments=db.query("""
                select method,count(*),sum(applied_amount) from payment where tenant_id=? and shift_id=?
                and status='CONFIRMED' group by method
                """,(r,n)->{ sums.put(r.getString(1),r.getBigDecimal(3)); return r.getLong(2); },
                tenant,shift.shiftId).stream().mapToLong(Long::longValue).sum();
        long movements=db.query("""
                select type,count(*),sum(amount) from cash_register_movement where tenant_id=? and shift_id=? group by type
                """,(r,n)->{ sums.put(r.getString(1),r.getBigDecimal(3)); return r.getLong(2); },
                tenant,shift.shiftId).stream().mapToLong(Long::longValue).sum();
        var cash=sums.getOrDefault("CASH",ZERO);
        var deposit=sums.getOrDefault("DEPOSIT",ZERO);
        var withdrawal=sums.getOrDefault("WITHDRAWAL",ZERO);
        var expected=lines.isEmpty()?new ExpectedAmounts(
                checked(new BigDecimal(shift.openingFloat).add(cash).add(deposit).subtract(withdrawal)),
                checked(sums.getOrDefault("PIX",ZERO)),checked(sums.getOrDefault("CREDIT_CARD",ZERO)),
                checked(sums.getOrDefault("DEBIT_CARD",ZERO))):
                new ExpectedAmounts(lines.get(0).expectedAmount,lines.get(1).expectedAmount,
                        lines.get(2).expectedAmount,lines.get(3).expectedAmount);
        return new Totals(payments,movements,checked(deposit),checked(withdrawal),checked(cash),expected);
    }

    @PostMapping(consumes="application/json")
    Object open(@AuthenticationPrincipal Account actor,HttpServletRequest http) {
        var request=commands.keys().read(http,Open.class);
        var opening=amount("openingFloat",request.body().openingFloat,18,false);
        return commands.run(actor,"OPEN_SHIFT",null,request,201,c->{
            var settings=settings(c.tenant());
            var at=now(null);
            var date=settings.date(at);
            var id=UUID.randomUUID();
            db.update("""
                    insert into cash_register_shift(id,tenant_id,opened_by,opened_at,opening_float,operational_date)
                    values(?,?,?,?,?,?)
                    """,id,c.tenant(),c.actor(),at,opening,date);
            audit.record(c.audit(),c.tenant(),"CASH_REGISTER_SHIFT",id,"SHIFT_OPENED",
                    Map.of("openingFloat",opening.toPlainString(),"operationalDate",date,"status","OPEN","version",0));
            events.publishEvent(Signal.order(c.tenant(),"SHIFT_OPENED",null));
            return require(c.tenant(),id,"");
        });
    }

    @PostMapping(value="/{id}/movements",consumes="application/json")
    Object move(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var request=commands.keys().read(http,Move.class);
        var move=request.body();
        var value=amount("amount",move.amount,18,false);
        if (value.signum()==0) throw ApiFailure.invalid("amount");
        if (move.type==null || !move.type.matches("DEPOSIT|WITHDRAWAL") || move.reason==null)
            throw ApiFailure.invalid("request");
        StoreInput.text(move.reason,"reason",250);
        UUID target=StoreInput.uuid(id);
        return commands.run(actor,"REGISTER_MOVEMENT",target,request,201,c->{
            var shift=require(c.tenant(),target," for update");
            shift.requireOpen();
            var settings=settings(c.tenant());
            var at=now(shift);
            var date=settings.date(at);
            var movement=UUID.randomUUID();
            db.update("""
                    insert into cash_register_movement(id,tenant_id,shift_id,type,amount,reason,created_by,occurred_at,operational_date)
                    values(?,?,?,?,?,?,?,?,?)
                    """,movement,c.tenant(),target,move.type,value,move.reason,c.actor(),at,date);
            var changes=new HashMap<String,Object>(Map.of("shiftId",target,"type",move.type,"amount",move.amount,"operationalDate",date));
            audit.record(c.audit(),c.tenant(),"CASH_REGISTER_MOVEMENT",movement,
                    move.type.equals("DEPOSIT")?"CASH_DEPOSITED":"CASH_WITHDRAWN",changes,move.reason);
            events.publishEvent(Signal.order(c.tenant(),"SHIFT_MOVEMENT_RECORDED",null));
            changes.putAll(Map.of("movementId",movement,"reason",move.reason,"createdBy",c.actor(),"occurredAt",at.toInstant()));
            return changes;
        });
    }

    @PostMapping(value="/{id}/close",consumes="application/json")
    Object close(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var request=commands.keys().read(http,Close.class);
        var close=request.body();
        Commands.revision(close.version);
        if (close.expectedTotals==null || close.countedAmounts==null) throw ApiFailure.invalid("request");
        close.expectedTotals.validate();
        var counts=close.countedAmounts.values();
        UUID target=StoreInput.uuid(id);
        return commands.run(actor,"CLOSE_SHIFT",target,request,200,c->{
            var shift=require(c.tenant(),target," for update");
            shift.requireOpen();
            StoreCommands.check(shift.version,close.version);
            var totals=totals(c.tenant(),shift,List.of());
            if (!totals.equals(close.expectedTotals))
                throw new ApiFailure(409,"RECONCILIATION_CHANGED","Os lançamentos mudaram. Revise a conferência.");
            var expected=totals.expectedAmounts.values();
            var lines=new ArrayList<Line>();
            for (int i=0;i<4;i++) {
                var difference=new BigDecimal(counts.get(i)).subtract(new BigDecimal(expected.get(i)));
                lines.add(new Line(METHODS.get(i),expected.get(i),counts.get(i),checked(difference)));
            }
            db.batchUpdate("""
                    insert into shift_reconciliation(tenant_id,shift_id,method,expected_amount,counted_amount,difference_amount)
                    values(?,?,?,?,?,?)
                    """,lines.stream().map(l->new Object[]{c.tenant(),target,l.method,new BigDecimal(l.expectedAmount),
                    new BigDecimal(l.countedAmount),new BigDecimal(l.differenceAmount)}).toList());
            db.update("""
                    update cash_register_shift set status='CLOSED',version=version+1,closed_by=?,
                    closed_at=greatest(clock_timestamp(),opened_at) where tenant_id=? and id=?
                    """,c.actor(),c.tenant(),target);
            audit.record(c.audit(),c.tenant(),"CASH_REGISTER_SHIFT",target,"SHIFT_CLOSED",
                    Map.of("status",Map.of("before","OPEN","after","CLOSED"),"version",Map.of("before",0,"after",1),"reconciliation",lines));
            events.publishEvent(Signal.order(c.tenant(),"SHIFT_CLOSED",null));
            return new Report(require(c.tenant(),target,""),totals,lines);
        });
    }
}
