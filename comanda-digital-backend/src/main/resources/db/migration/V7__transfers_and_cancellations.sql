CREATE TABLE table_transfer (
 id uuid PRIMARY KEY, tenant_id uuid NOT NULL REFERENCES tenant(id), UNIQUE(tenant_id,id),
 order_id uuid NOT NULL, order_version bigint NOT NULL CHECK(order_version>0),
 UNIQUE(tenant_id,order_id,order_version),
 from_table_id uuid NOT NULL, to_table_id uuid NOT NULL CHECK(to_table_id<>from_table_id),
 from_label varchar(50) NOT NULL CHECK(from_label ~ '[^[:space:]]'),
 to_label varchar(50) NOT NULL CHECK(to_label ~ '[^[:space:]]'),
 transferred_by uuid NOT NULL, transferred_at timestamptz NOT NULL CHECK(isfinite(transferred_at)),
 reason varchar(250) CHECK(reason <> '' AND reason !~ '^[[:space:]]|[[:space:]]$|[[:cntrl:]]'),
 FOREIGN KEY(tenant_id,order_id) REFERENCES customer_order(tenant_id,id),
 FOREIGN KEY(tenant_id,from_table_id) REFERENCES dining_table(tenant_id,id),
 FOREIGN KEY(tenant_id,to_table_id) REFERENCES dining_table(tenant_id,id),
 FOREIGN KEY(tenant_id,transferred_by) REFERENCES user_account(tenant_id,id)
);
CREATE TRIGGER freeze_transfer BEFORE UPDATE OR DELETE OR TRUNCATE ON table_transfer
 FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();

CREATE TABLE cancellation_request (
 id uuid PRIMARY KEY, tenant_id uuid NOT NULL REFERENCES tenant(id), UNIQUE(tenant_id,id),
 order_item_id uuid NOT NULL, quantity integer NOT NULL CHECK(quantity BETWEEN 1 AND 999),
 reason varchar(250) NOT NULL CHECK(reason <> '' AND reason !~ '^[[:space:]]|[[:space:]]$|[[:cntrl:]]'),
 status text NOT NULL, delivered_exception boolean NOT NULL,
 requested_by uuid NOT NULL, requested_at timestamptz NOT NULL CHECK(isfinite(requested_at)),
 decided_by uuid, decided_at timestamptz CHECK(isfinite(decided_at) AND decided_at>=requested_at),
 decision_reason varchar(250) CHECK(decision_reason <> '' AND decision_reason !~ '^[[:space:]]|[[:space:]]$|[[:cntrl:]]'),
 version bigint NOT NULL,
 FOREIGN KEY(tenant_id,order_item_id) REFERENCES order_item(tenant_id,id),
 FOREIGN KEY(tenant_id,requested_by) REFERENCES user_account(tenant_id,id),
 FOREIGN KEY(tenant_id,decided_by) REFERENCES user_account(tenant_id,id),
 CHECK (
   (status='REQUESTED' AND NOT delivered_exception AND version=0 AND decided_by IS NULL
      AND decided_at IS NULL AND decision_reason IS NULL)
   OR (version=1 AND decided_by IS NOT NULL AND decided_at IS NOT NULL AND (
      (status='REJECTED' AND NOT delivered_exception AND decision_reason IS NOT NULL)
      OR (status='APPROVED' AND decision_reason IS NULL AND
          (NOT delivered_exception OR (requested_by=decided_by AND requested_at=decided_at)))))
 )
);
CREATE UNIQUE INDEX uq_pending_cancellation ON cancellation_request(tenant_id,order_item_id) WHERE status='REQUESTED';
CREATE INDEX cancellation_by_item ON cancellation_request(tenant_id,order_item_id,status);
CREATE INDEX cancellation_pending ON cancellation_request(tenant_id,requested_at,id) WHERE status='REQUESTED';
CREATE INDEX cancellation_history ON cancellation_request(tenant_id,decided_at,id) WHERE status IN ('APPROVED','REJECTED');

CREATE FUNCTION guard_cancellation() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 IF TG_OP='INSERT' THEN
   IF NEW.status='REQUESTED' OR NEW.delivered_exception THEN RETURN NEW; END IF;
 ELSIF OLD.status='REQUESTED' AND NEW.status IN ('APPROVED','REJECTED')
   AND (OLD.id,OLD.tenant_id,OLD.order_item_id,OLD.quantity,OLD.reason,OLD.delivered_exception,OLD.requested_by,OLD.requested_at)
    IS NOT DISTINCT FROM
       (NEW.id,NEW.tenant_id,NEW.order_item_id,NEW.quantity,NEW.reason,NEW.delivered_exception,NEW.requested_by,NEW.requested_at)
 THEN RETURN NEW;
 END IF;
 RAISE EXCEPTION 'Invalid cancellation transition' USING ERRCODE='23514';
END $$;
CREATE TRIGGER cancellation_transition BEFORE INSERT OR UPDATE ON cancellation_request
 FOR EACH ROW EXECUTE FUNCTION guard_cancellation();
CREATE TRIGGER keep_cancellation BEFORE DELETE OR TRUNCATE ON cancellation_request
 FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();
