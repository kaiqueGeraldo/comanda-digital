package br.com.comanda.identity;

import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.*;
import org.springframework.jdbc.core.namedparam.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named="reports.load",matches="true")
@Import(ReportingLoadTest.Capture.class)
class ReportingLoadTest extends OrderingFixture {
    static final List<String> plans=new ArrayList<>();

    @org.springframework.boot.test.context.TestConfiguration
    static class Capture {
        @Bean @Primary NamedParameterJdbcTemplate measured(JdbcTemplate jdbc) {
            return new NamedParameterJdbcTemplate(jdbc) {
                @Override protected PreparedStatementCreator getPreparedStatementCreator(String query,SqlParameterSource args) {
                    var explain=super.getPreparedStatementCreator("explain (analyze,buffers) "+query,args);
                    plans.add(String.join("\n",jdbc.query(explain,(rs,n)->rs.getString(1))));
                    return super.getPreparedStatementCreator(query,args);
                }
            };
        }
    }

    @Test void volume() throws Exception {
        var small=account(b,"OWNER");
        sql.execute("""
                set local timezone='America/Manaus';
                do $$ declare t uuid:='%s'; actor uuid:='%s'; s uuid:='%s'; d date; begin
                insert into shift_reconciliation select t,s,m,n,n,0 from (values ('CASH',100),('PIX',0),('CREDIT_CARD',0),('DEBIT_CARD',0)) x(m,n);
                update cash_register_shift set status='CLOSED',version=1,closed_at=opened_at,closed_by=actor where id=s;
                insert into product(id,tenant_id,category_id,name,type,destination)
                  select gen_random_uuid(),t,'%s','Item '||n,'SIMPLE','BAR' from generate_series(1,100) n;
                insert into product_variant(id,tenant_id,product_id,price)
                  select gen_random_uuid(),t,id,6 from product where tenant_id=t and name like 'Item %%';
                insert into customer_order(id,tenant_id,number,service_type,customer_label,status,opened_by,opened_at,
                  closed_by,closed_at,closed_operational_date,service_fee_applied,service_fee_percentage_snapshot,service_fee_amount_snapshot)
                  select gen_random_uuid(),t,lpad(n::text,9,'0'),'COUNTER','Teste','CLOSED',actor,
                    business_date+time '21:00',actor,business_date+1+time '02:00',business_date,false,10,0
                  from (select n,date '2025-01-01'+(n%%600) business_date from generate_series(1,100200) n) x;
                analyze customer_order;
                insert into order_batch select gen_random_uuid(),t,id,actor,opened_at+n*interval '1 hour'
                  from customer_order cross join generate_series(1,2) n where tenant_id=t;
                analyze order_batch;
                analyze product_variant;
                insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,
                    unit_price_snapshot,quantity,total_price_snapshot,destination_snapshot,item_type,base_price_snapshot,
                    addons_price_snapshot,flavor_count,option_count)
                  select gen_random_uuid(),t,b.id,p.product_id,p.id,'Item',6,2,12,'BAR','SIMPLE',6,0,0,0
                  from (select id,row_number() over () n from order_batch where tenant_id=t) b
                  join (select id,product_id,row_number() over () n from product_variant where tenant_id=t) p on p.n=(b.n%%102)+1;
                analyze order_item;
                insert into cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
                  requested_by,requested_at,decided_by,decided_at,version,decided_operational_date)
                  select gen_random_uuid(),t,i.id,1,'Erro','APPROVED',true,actor,b.sent_at,actor,b.sent_at,1,o.closed_operational_date
                  from order_item i join order_batch b on i.batch_id=b.id join customer_order o on o.id=b.order_id
                  where o.tenant_id=t and b.sent_at=o.opened_at+interval '1 hour';
                for n in 0..599 loop
                  d:=date '2025-01-01'+n;
                  s:=gen_random_uuid();
                  insert into cash_register_shift(id,tenant_id,opened_by,opened_at,operational_date,opening_float)
                    values(s,t,actor,d+time '20:00',d,20);
                  insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount,change_amount,shift_id,confirmed_at,operational_date)
                    select gen_random_uuid(),t,id,actor,'PIX',9,9,0,s,closed_at,d from customer_order cross join generate_series(1,2)
                    where tenant_id=t and status in ('CLOSED','CANCELLED') and closed_operational_date=d;
                  insert into cash_register_movement values(gen_random_uuid(),t,s,actor,d+1+time '05:30',d+1,'DEPOSIT',3,'Teste');
                  insert into shift_reconciliation select t,s,m,v,v,0 from (values ('CASH',23),('PIX',3006),('CREDIT_CARD',0),('DEBIT_CARD',0)) x(m,v);
                  update cash_register_shift set status='CLOSED',version=1,closed_at=d+1+time '06:00',closed_by=actor where id=s;
                end loop;
                insert into customer_order(id,tenant_id,number,service_type,customer_label,status,opened_by,closed_by,closed_at,closed_operational_date,cancellation_reason)
                  values(gen_random_uuid(),'%s','000000001','COUNTER','Outra','CANCELLED','%s','%s',clock_timestamp()+interval '1 minute',current_date,'Erro');
                end $$;
                """.formatted(a,ownerId,shift,cat,b,small,small));
        sql.execute("analyze");
        var output=Path.of("target/report-plans-final.log");
        Files.writeString(output,sql.queryForList("select relname,pg_relation_size(oid) bytes from pg_class where relname like 'report_%'").toString());
        for (String range:List.of("DAY","MONTH","YEAR","EMPTY","DEEP")) {
            for(String view:List.of("summary","products","orders","shifts","cancellations")) {
                for(int size:List.of(1,100)) {
                    if (view.equals("summary") && size==100) continue;
                    String path="/reports/"+view+"?date="+(range.equals("EMPTY")?"2030":"2025")+"-06-10&period="+
                            (range.equals("DEEP")||range.equals("EMPTY")?"YEAR":range);
                    if (!view.equals("summary")) path+="&size="+size+"&page="+(range.equals("DEEP")?50000/size:0);
                    plans.clear();
                    long start=System.nanoTime();
                    var response=read(path);
                    String result="\n"+path+" "+plans.size()+" SQL "+(System.nanoTime()-start)/1000000+" ms including explain\n";
                    Files.writeString(output,result+String.join("\n",plans),StandardOpenOption.APPEND);
                    if (view.equals("products")) assertEquals(response.get("items").isEmpty()?2:3,plans.size(),result);
                    assertTrue(!plans.isEmpty()&&plans.size()<=switch(view) {
                        case "products","cancellations" -> 3;
                        case "orders" -> 4;
                        default -> 6;
                    },result);
                }
            }
        }
    }
}
