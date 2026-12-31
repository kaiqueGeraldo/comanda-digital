insert into tenant(id,name,display_name,slug,active,timezone) values(gen_random_uuid(),'Legado','Legado','legacy',true,'America/Manaus');
insert into tenant_settings(tenant_id) select id from tenant;
insert into user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password,auth_version)
 select gen_random_uuid(),id,'Ana','legacy@example.test','unused','OWNER',false,false,7 from tenant;
insert into category(id,tenant_id,name) select gen_random_uuid(),id,'Bebidas' from tenant;
insert into product(id,tenant_id,category_id,name,type,destination)
 select gen_random_uuid(),tenant_id,id,'Café','SIMPLE','BAR' from category;
insert into product_variant(id,tenant_id,product_id,price) select gen_random_uuid(),tenant_id,id,6 from product;
insert into customer_order(id,tenant_id,number,service_type,customer_label,status,opened_by,closed_by,closed_at)
 select gen_random_uuid(),tenant_id,'000000001','COUNTER','Cliente','CLOSED',id,id,clock_timestamp()+interval '1 minute'
 from user_account where role='OWNER';
insert into order_batch(id,tenant_id,order_id,sent_by) select gen_random_uuid(),tenant_id,id,opened_by from customer_order;
insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,
 quantity,unit_price_snapshot,total_price_snapshot,destination_snapshot,production_status,version)
 select gen_random_uuid(),b.tenant_id,b.id,v.product_id,v.id,'Café',1,6,6,'BAR','PENDING',0
 from order_batch b join product_variant v using(tenant_id);
insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount)
 select gen_random_uuid(),tenant_id,id,opened_by,'PIX',6,6 from customer_order;
