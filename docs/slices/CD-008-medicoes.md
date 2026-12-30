# CD-008 · PostgreSQL 17 e contenção

Amostra local de 29/12/2026. Execução de AdjustmentTest no Maven Wrapper com Testcontainers. As consultas de plano isolam a elegibilidade da fila e a seleção de IDs no painel. Os GETs usam MockMvc com autenticação e incluem montagem das projeções. Cada p95 corresponde ao 19º tempo em ordem crescente entre 20 leituras após aquecimento. Bytes correspondem ao JSON serializado.

A carga contém 1.100 itens de uma comanda em 22 lotes, 1.000 aprovações totais e 100 solicitações em aberto. O marcador `<tenant>` substitui a unidade aleatória do teste. As filas de locks em conexões distintas são observadas por pg_blocking_pids. queue_ms mede a formação da fila e finish_ms mede da liberação da barreira até a conclusão do último comando. Esses intervalos não representam o tempo exclusivo de posse de cada lock.

~~~text
AdjustmentTest dining_table queue_ms=317 finish_ms=172
AdjustmentTest dining_table queue_ms=56 finish_ms=17
AdjustmentTest dining_table queue_ms=50 finish_ms=34
AdjustmentTest dining_table queue_ms=73 finish_ms=40
/kitchen/items?size=1 calls=3 bytes=559 p95_us=30178
/kitchen/items?size=100 calls=3 bytes=51051 p95_us=41113
/cancellations?size=1 calls=3 bytes=754 p95_us=22838
/cancellations?size=100 calls=3 bytes=70551 p95_us=30511
/cancellations?bucket=HISTORY&size=1 calls=3 bytes=814 p95_us=23382
/cancellations?bucket=HISTORY&size=100 calls=3 bytes=76452 p95_us=31674
plan select count(*) from order_item i cross join lateral (   select coalesce(sum(r.quantity) filter(where r.status='APPROVED'),0)::integer cancelled,          coalesce(max(r.quantity) filter(where r.status='REQUESTED'),0) requested   from cancellation_request r where r.tenant_id=i.tenant_id and r.order_item_id=i.id   and r.status in ('APPROVED','REQUESTED') ) c cross join lateral (select i.quantity-c.cancelled as valid) q  where i.tenant_id=? and i.production_status in ('PENDING','IN_PROGRESS') and q.valid>0
Aggregate  (cost=13913.98..13913.99 rows=1 width=8) (actual time=4.592..4.594 rows=1 loops=1)
  Buffers: shared hit=3326
  ->  Nested Loop  (cost=12.60..13913.06 rows=366 width=0) (actual time=0.112..4.572 rows=100 loops=1)
        Buffers: shared hit=3326
        ->  Seq Scan on order_item i  (cost=0.00..42.58 rows=1098 width=36) (actual time=0.016..0.348 rows=1100 loops=1)
              Filter: ((production_status = ANY ('{PENDING,IN_PROGRESS}'::text[])) AND (tenant_id = '<tenant>'::uuid))
              Rows Removed by Filter: 5
              Buffers: shared hit=26
        ->  Subquery Scan on c  (cost=12.60..12.62 rows=1 width=4) (actual time=0.004..0.004 rows=0 loops=1100)
              Filter: ((i.quantity - c.cancelled) > 0)
              Rows Removed by Filter: 1
              Buffers: shared hit=3300
              ->  Aggregate  (cost=12.60..12.61 rows=1 width=8) (actual time=0.003..0.003 rows=1 loops=1100)
                    Buffers: shared hit=3300
                    ->  Index Scan using cancellation_by_item on cancellation_request r  (cost=0.28..12.59 rows=1 width=13) (actual time=0.002..0.003 rows=1 loops=1100)
                          Index Cond: ((tenant_id = i.tenant_id) AND (order_item_id = i.id) AND (status = ANY ('{APPROVED,REQUESTED}'::text[])))
                          Buffers: shared hit=3300
Planning Time: 0.362 ms
Execution Time: 4.689 ms
plan select id from cancellation_request where tenant_id=? and status='REQUESTED' order by requested_at,id limit 100
Limit  (cost=59.88..60.13 rows=100 width=24) (actual time=0.225..0.240 rows=100 loops=1)
  Buffers: shared hit=40
  ->  Sort  (cost=59.88..60.13 rows=100 width=24) (actual time=0.224..0.230 rows=100 loops=1)
        Sort Key: requested_at, id
        Sort Method: quicksort  Memory: 32kB
        Buffers: shared hit=40
        ->  Seq Scan on cancellation_request  (cost=0.00..56.56 rows=100 width=24) (actual time=0.025..0.157 rows=100 loops=1)
              Filter: ((tenant_id = '<tenant>'::uuid) AND (status = 'REQUESTED'::text))
              Rows Removed by Filter: 1004
              Buffers: shared hit=40
Planning Time: 0.196 ms
Execution Time: 0.283 ms
plan select id from cancellation_request where tenant_id=? and status in ('APPROVED','REJECTED') order by decided_at desc,id desc limit 100
Limit  (cost=0.28..15.28 rows=100 width=24) (actual time=0.047..0.082 rows=100 loops=1)
  Buffers: shared hit=6
  ->  Index Only Scan Backward using cancellation_history on cancellation_request  (cost=0.28..150.28 rows=1000 width=24) (actual time=0.046..0.072 rows=100 loops=1)
        Index Cond: (tenant_id = '<tenant>'::uuid)
        Heap Fetches: 100
        Buffers: shared hit=6
Planning Time: 0.138 ms
Execution Time: 0.145 ms
AdjustmentTest order_item queue_ms=45 finish_ms=30
AdjustmentTest order_item queue_ms=36 finish_ms=32
AdjustmentTest order_item queue_ms=36 finish_ms=17
AdjustmentTest order_item queue_ms=35 finish_ms=29
AdjustmentTest dining_table queue_ms=69 finish_ms=31
AdjustmentTest user_account queue_ms=26 finish_ms=32
AdjustmentTest user_account queue_ms=26 finish_ms=40
AdjustmentTest user_account queue_ms=25 finish_ms=36
AdjustmentTest customer_order queue_ms=35 finish_ms=34
AdjustmentTest customer_order queue_ms=37 finish_ms=29
AdjustmentTest customer_order queue_ms=29 finish_ms=33
AdjustmentTest customer_order queue_ms=43 finish_ms=38
AdjustmentTest order_item queue_ms=36 finish_ms=36
AdjustmentTest customer_order queue_ms=38 finish_ms=35
~~~
