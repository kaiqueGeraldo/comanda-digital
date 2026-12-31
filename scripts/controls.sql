begin;
do $$
declare
 p payment;
 o customer_order;
 r cancellation_request;
 c text;
 ctx text;
 d date;
 st text;
begin
 if (select count(*) from pg_constraint where connamespace='public'::regnamespace
 and conname in ('ck_payment_date','ck_payment_shift','ck_order_closed_day','ck_request_decided_day')
 and not convalidated)<>4 or not exists(select from payment where shift_id is null)
 or not exists(select from cancellation_request where status='APPROVED' and decided_operational_date is null)
 then raise exception 'legacy'; end if;
 if (select count(*) from pg_constraint where conrelid='payment'::regclass and not convalidated and
 ((conname='ck_payment_shift' and pg_get_constraintdef(oid)='CHECK ((shift_id IS NOT NULL)) NOT VALID')
 or (conname='ck_payment_date' and pg_get_constraintdef(oid)='CHECK ((operational_date IS NOT NULL)) NOT VALID')))<>2
 then raise exception 'definition'; end if;
 select * into strict p from payment where shift_id is not null limit 1;
 p.id:=gen_random_uuid();
 insert into payment select p.*;
 p.id:=gen_random_uuid();
 p.operational_date:=null;
 begin
  insert into payment select p.*;
  raise exception 'context';
 exception when check_violation then
  get stacked diagnostics c=constraint_name;
  if c<>'ck_payment_context' then raise; end if;
 end;
 p.shift_id:=null;
 begin
  insert into payment select p.*;
  raise exception 'shift';
 exception when raise_exception then
  get stacked diagnostics ctx=pg_exception_context;
  if sqlerrm<>'Open shift required' or ctx not like '%require_open_shift%' then raise; end if;
 end;
 select * into strict o from customer_order where status='CLOSED' and closed_operational_date is not null and service_type='COUNTER' limit 1;
 o.id:=gen_random_uuid();
 select lpad(n::text,9,'0') into o.number from generate_series(1,1000) n
 where not exists(select from customer_order where number=lpad(n::text,9,'0')) limit 1;
 foreach st in array array['CLOSED','CANCELLED'] loop
  o.status:=st;
  if st='CANCELLED' then
   o.cancellation_reason:='Teste';
   o.service_fee_applied:=null;
   o.service_fee_percentage_snapshot:=null;
   o.service_fee_amount_snapshot:=null;
  end if;
  foreach d in array array[null::date,'infinity'::date] loop
   o.closed_operational_date:=d;
   begin
    insert into customer_order select o.*;
    raise exception 'order';
   exception when check_violation then
    get stacked diagnostics c=constraint_name;
    if c<>'ck_order_closed_day' then raise; end if;
   end;
  end loop;
 end loop;
 select * into strict r from cancellation_request where delivered_exception and decided_operational_date is not null limit 1;
 r.id:=gen_random_uuid();
 r.decided_operational_date:=null;
 begin
  insert into cancellation_request select r.*;
  raise exception 'terminal';
 exception when check_violation then
  get stacked diagnostics c=constraint_name,ctx=pg_exception_context;
  if c<>'' or ctx not like '%guard_cancellation%' then raise; end if;
 end;
 r.decided_operational_date:='infinity';
 begin
  insert into cancellation_request select r.*;
  raise exception 'infinity';
 exception when check_violation then
  get stacked diagnostics c=constraint_name;
  if c<>'ck_request_decided_day' then raise; end if;
 end;
 begin
  update cash_register_shift set status='CLOSED',version=1,closed_by=opened_by,closed_at=clock_timestamp() where status='OPEN';
  set constraints check_shift immediate;
  raise exception 'shift';
 exception when raise_exception then
  if sqlerrm<>'Incomplete reconciliation' then raise; end if;
 end;
 begin
  insert into shift_reconciliation select tenant_id,id,'PIX',0,0,0 from cash_register_shift where status='OPEN';
  set constraints check_lines immediate;
  raise exception 'lines';
 exception when raise_exception then
  if sqlerrm<>'Incomplete reconciliation' then raise; end if;
 end;
 begin
  update customer_order set service_fee_amount_snapshot=0 where status='CLOSING' and service_fee_amount_snapshot>0;
  raise exception 'service';
 exception when raise_exception then
  if sqlerrm<>'Frozen settlement' then raise; end if;
 end;
 begin
  update cancellation_request set version=version where status='APPROVED';
  raise exception 'decision';
 exception when check_violation then
  get stacked diagnostics ctx=pg_exception_context;
  if ctx not like '%guard_cancellation%' then raise; end if;
 end;
 begin
  update shift_reconciliation set counted_amount=counted_amount;
  raise exception 'immutable';
 exception when raise_exception then
  if sqlerrm<>'Immutable order history' then raise; end if;
 end;
 begin
  select id into p.shift_id from cash_register_shift where status='CLOSED' and tenant_id=p.tenant_id limit 1;
  p.operational_date:=current_date;
  insert into payment select p.*;
  raise exception 'closed';
 exception when raise_exception then
  if sqlerrm<>'Open shift required' then raise; end if;
 end;
 begin
  insert into customer_order(id,tenant_id,number,service_type,table_id,opened_by)
  select gen_random_uuid(),tenant_id,o.number,'TABLE',table_id,opened_by from customer_order
  where status='CLOSING' and tenant_id=o.tenant_id limit 1;
  raise exception 'occupied';
 exception when unique_violation then
  get stacked diagnostics c=constraint_name;
  if c<>'uq_active_table_order' then raise; end if;
 end;
 begin
  insert into customer_order(id,tenant_id,number,service_type,table_id,opened_by)
  select gen_random_uuid(),o.tenant_id,o.number,'TABLE',id,o.opened_by from dining_table where tenant_id<>o.tenant_id limit 1;
  raise exception 'foreign';
 exception when foreign_key_violation then
  get stacked diagnostics c=constraint_name;
  if c<>'customer_order_tenant_id_table_id_fkey' then raise; end if;
 end;
end $$;
rollback;
