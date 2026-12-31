set timezone='UTC';
select format('select %L,count(*) from %I; select to_jsonb(t) from %I t order by %s',
 c.relname,c.relname,c.relname,string_agg(quote_ident(a.attname),',' order by k.ordinality))
from pg_class c join pg_index i on i.indrelid=c.oid and i.indisprimary
cross join lateral unnest(i.indkey) with ordinality k(num,ordinality)
join pg_attribute a on a.attrelid=c.oid and a.attnum=k.num
where c.relnamespace='public'::regnamespace
group by c.relname order by c.relname
\gexec
select format('select tenant_id,count(*) from %I group by tenant_id order by tenant_id',table_name)
from information_schema.columns where table_schema='public' and column_name='tenant_id' order by table_name
\gexec
select table_name,column_name,ordinal_position,data_type,is_nullable,column_default
from information_schema.columns where table_schema='public' order by table_name,ordinal_position;
-- O parser do PG17 redistribui casts de arrays e literais no restore.
-- Reinterpretar cada CHECK uma vez nas duas pontas, conservando a flag original.
create temporary table normalized(rel oid, name text, definition text);
do $$
declare r record;
begin
 for r in select conrelid,conname,pg_get_constraintdef(oid) as expr from pg_constraint
   where connamespace='public'::regnamespace and contype='c'
 loop
  execute format('create temporary table shape (like %s)',r.conrelid::regclass);
  execute format('alter table shape add constraint probe %s',r.expr);
  insert into normalized select r.conrelid,r.conname,pg_get_constraintdef(oid) from pg_constraint
    where conrelid='pg_temp.shape'::regclass and conname='probe';
  drop table pg_temp.shape;
 end loop;
end $$;
select conrelid::regclass,conname,convalidated,condeferrable,condeferred,
 coalesce((select definition from normalized where rel=conrelid and name=conname),pg_get_constraintdef(oid))
from pg_constraint where connamespace='public'::regnamespace order by conrelid::regclass::text,conname;
select indexname,indexdef from pg_indexes where schemaname='public' order by indexname;
select tgrelid::regclass,tgname,tgenabled,pg_get_triggerdef(oid) from pg_trigger
where not tgisinternal and tgrelid in (select oid from pg_class where relnamespace='public'::regnamespace)
order by tgrelid::regclass::text,tgname;
select pg_get_functiondef(oid) from pg_proc where pronamespace='public'::regnamespace order by proname;
select tablename,tableowner from pg_tables where schemaname='public' order by tablename;
select * from pg_sequences where schemaname='public' order by sequencename;
