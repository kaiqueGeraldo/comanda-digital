ALTER TABLE tenant
    ADD COLUMN display_name varchar(150),
    ADD COLUMN slug varchar(63),
    ADD COLUMN timezone varchar(100),
    ADD COLUMN created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN updated_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN version bigint NOT NULL DEFAULT 0 CHECK (version >= 0);

UPDATE tenant SET display_name = btrim(name), slug = 'unit-' || id, timezone = 'America/Sao_Paulo';

ALTER TABLE tenant
    ALTER COLUMN display_name SET NOT NULL,
    ALTER COLUMN slug SET NOT NULL,
    ALTER COLUMN timezone SET NOT NULL,
    ADD CHECK (display_name = btrim(display_name) AND display_name <> ''),
    ADD CHECK (btrim(timezone) <> ''),
    ADD CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    ADD CONSTRAINT uq_tenant_slug UNIQUE (slug);
CREATE INDEX tenant_page ON tenant(created_at DESC, id ASC);

ALTER TABLE user_account RENAME CONSTRAINT user_account_email_key TO uq_account_email;
ALTER TABLE user_account ADD UNIQUE (tenant_id, id);

CREATE TABLE tenant_settings (
    tenant_id uuid PRIMARY KEY REFERENCES tenant(id),
    service_fee_percentage numeric(5,2) NOT NULL DEFAULT 10.00 CHECK (service_fee_percentage BETWEEN 0 AND 100),
    pizza_pricing_rule varchar(20) NOT NULL DEFAULT 'HIGHEST_PRICE'
        CHECK (pizza_pricing_rule IN ('HIGHEST_PRICE','AVERAGE_PRICE')),
    allow_waiter_close_order boolean NOT NULL DEFAULT false,
    business_day_start time NOT NULL DEFAULT '05:00',
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0)
);
INSERT INTO tenant_settings (tenant_id) SELECT id FROM tenant;

CREATE TABLE audit_event (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    actor_id uuid NOT NULL REFERENCES user_account(id),
    actor_role varchar(16) NOT NULL CHECK (actor_role IN ('ADMIN','OWNER','MANAGER','WAITER','CASHIER','KITCHEN')),
    occurred_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    action varchar(64) NOT NULL,
    target_type varchar(64) NOT NULL,
    target_id uuid NOT NULL,
    correlation_id uuid NOT NULL,
    reason text,
    changes jsonb NOT NULL CHECK (jsonb_typeof(changes) = 'object')
);
CREATE INDEX audit_history ON audit_event(tenant_id, occurred_at, id);
CREATE INDEX audit_correlation ON audit_event(correlation_id);

CREATE FUNCTION reject_audit_mutation() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'Audit history is append only';
END;
$$;
CREATE TRIGGER audit_append_only BEFORE UPDATE OR DELETE OR TRUNCATE ON audit_event
    FOR EACH STATEMENT EXECUTE FUNCTION reject_audit_mutation();
