ALTER TABLE customer_order ADD COLUMN closed_operational_date date,
 ADD CONSTRAINT ck_order_closed_day CHECK (
 (status IN ('CLOSED','CANCELLED')) = (closed_operational_date IS NOT NULL)
 AND isfinite(closed_operational_date)) NOT VALID;

ALTER TABLE cancellation_request ADD COLUMN decided_operational_date date,
 ADD CONSTRAINT ck_request_decided_day CHECK (
 (status IN ('APPROVED','REJECTED')) = (decided_operational_date IS NOT NULL)
 AND isfinite(decided_operational_date)) NOT VALID;

CREATE OR REPLACE FUNCTION guard_service() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 IF OLD.closed_operational_date IS NOT NULL OR OLD.status IN ('CANCELLED','CLOSED') OR OLD.service_fee_applied IS NOT NULL AND
    (NEW.service_fee_applied,NEW.service_fee_percentage_snapshot,NEW.service_fee_amount_snapshot)
    IS DISTINCT FROM (OLD.service_fee_applied,OLD.service_fee_percentage_snapshot,OLD.service_fee_amount_snapshot)
 THEN RAISE EXCEPTION 'Frozen settlement'; END IF;
 RETURN NEW;
END $$;

CREATE OR REPLACE FUNCTION guard_cancellation() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 IF TG_OP='INSERT' THEN
   IF (NEW.status='REQUESTED' AND NEW.decided_operational_date IS NULL) OR
      (NEW.delivered_exception AND NEW.status='APPROVED' AND NEW.decided_operational_date IS NOT NULL) THEN RETURN NEW; END IF;
 ELSIF OLD.decided_operational_date IS NULL AND NEW.decided_operational_date IS NOT NULL
   AND OLD.status='REQUESTED' AND NEW.status IN ('APPROVED','REJECTED')
   AND (OLD.id,OLD.tenant_id,OLD.order_item_id,OLD.quantity,OLD.reason,OLD.delivered_exception,OLD.requested_by,OLD.requested_at)
    IS NOT DISTINCT FROM
       (NEW.id,NEW.tenant_id,NEW.order_item_id,NEW.quantity,NEW.reason,NEW.delivered_exception,NEW.requested_by,NEW.requested_at)
 THEN RETURN NEW;
 END IF;
 RAISE EXCEPTION 'Invalid cancellation transition' USING ERRCODE='23514';
END $$;

CREATE INDEX report_orders ON customer_order(tenant_id,closed_operational_date DESC,closed_at DESC,id DESC)
 WHERE status IN ('CLOSED','CANCELLED');
CREATE INDEX report_payments ON payment(tenant_id,operational_date,method);
CREATE INDEX report_shifts ON cash_register_shift(tenant_id,operational_date DESC,opened_at DESC,id DESC);
CREATE INDEX report_movements ON cash_register_movement(tenant_id,operational_date,type);
CREATE INDEX report_decisions ON cancellation_request(tenant_id,decided_operational_date DESC,decided_at DESC,id DESC)
 WHERE status IN ('APPROVED','REJECTED');
