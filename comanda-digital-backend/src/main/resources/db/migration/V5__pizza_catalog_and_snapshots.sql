ALTER TABLE product
    DROP CONSTRAINT product_type_check,
    ADD CONSTRAINT ck_product_type CHECK (type IN ('SIMPLE','PIZZA')),
    ADD CONSTRAINT uq_product_type UNIQUE (tenant_id,id,type);
ALTER TABLE product_variant
    ADD COLUMN product_type varchar(16) NOT NULL DEFAULT 'SIMPLE' CONSTRAINT ck_variant_simple CHECK (product_type='SIMPLE'),
    ADD CONSTRAINT fk_variant_simple FOREIGN KEY (tenant_id,product_id,product_type) REFERENCES product(tenant_id,id,type);

CREATE FUNCTION reject_catalog_move() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'Immutable catalog key';
END;
$$;
CREATE TRIGGER freeze_product_type BEFORE UPDATE OF type ON product
    FOR EACH ROW WHEN (OLD.type IS DISTINCT FROM NEW.type) EXECUTE FUNCTION reject_catalog_move();

CREATE TABLE pizza_size (
    id uuid CONSTRAINT pk_pizza_size PRIMARY KEY,
    tenant_id uuid NOT NULL CONSTRAINT fk_pizza_size_tenant REFERENCES tenant(id),
    product_id uuid NOT NULL,
    product_type varchar(16) NOT NULL DEFAULT 'PIZZA' CONSTRAINT ck_pizza_size_type CHECK (product_type='PIZZA'),
    name varchar(150) NOT NULL CONSTRAINT ck_pizza_size_name CHECK (btrim(name)<>''),
    max_flavors integer NOT NULL CONSTRAINT ck_size_max CHECK (max_flavors BETWEEN 1 AND 4),
    active boolean NOT NULL DEFAULT true,
    version bigint NOT NULL DEFAULT 0 CONSTRAINT ck_pizza_size_version CHECK (version>=0),
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    updated_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    CONSTRAINT uq_pizza_size_tenant UNIQUE (tenant_id,id),
    CONSTRAINT uq_pizza_size_product UNIQUE (tenant_id,product_id,id),
    CONSTRAINT fk_pizza_size_product FOREIGN KEY (tenant_id,product_id,product_type) REFERENCES product(tenant_id,id,type)
);
CREATE UNIQUE INDEX uq_size_name ON pizza_size(tenant_id,product_id,lower(name));
CREATE INDEX pizza_size_page ON pizza_size(tenant_id,product_id,name,id);
CREATE TRIGGER freeze_pizza_size BEFORE UPDATE ON pizza_size
    FOR EACH ROW WHEN (OLD.product_id IS DISTINCT FROM NEW.product_id)
    EXECUTE FUNCTION reject_catalog_move();

CREATE TABLE pizza_flavor (
    id uuid CONSTRAINT pk_pizza_flavor PRIMARY KEY,
    tenant_id uuid NOT NULL CONSTRAINT fk_pizza_flavor_tenant REFERENCES tenant(id),
    product_id uuid NOT NULL,
    product_type varchar(16) NOT NULL DEFAULT 'PIZZA' CONSTRAINT ck_pizza_flavor_type CHECK (product_type='PIZZA'),
    name varchar(150) NOT NULL CONSTRAINT ck_pizza_flavor_name CHECK (btrim(name)<>''),
    active boolean NOT NULL DEFAULT true,
    version bigint NOT NULL DEFAULT 0 CONSTRAINT ck_pizza_flavor_version CHECK (version>=0),
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    updated_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    CONSTRAINT uq_pizza_flavor_tenant UNIQUE (tenant_id,id),
    CONSTRAINT uq_pizza_flavor_product UNIQUE (tenant_id,product_id,id),
    CONSTRAINT fk_pizza_flavor_product FOREIGN KEY (tenant_id,product_id,product_type) REFERENCES product(tenant_id,id,type)
);
CREATE UNIQUE INDEX uq_flavor_name ON pizza_flavor(tenant_id,product_id,lower(name));
CREATE INDEX pizza_flavor_page ON pizza_flavor(tenant_id,product_id,name,id);
CREATE TRIGGER freeze_pizza_flavor BEFORE UPDATE ON pizza_flavor
    FOR EACH ROW WHEN (OLD.product_id IS DISTINCT FROM NEW.product_id)
    EXECUTE FUNCTION reject_catalog_move();

CREATE TABLE pizza_flavor_price (
    tenant_id uuid NOT NULL CONSTRAINT fk_flavor_price_tenant REFERENCES tenant(id),
    product_id uuid NOT NULL,
    flavor_id uuid NOT NULL,
    pizza_size_id uuid NOT NULL,
    active boolean NOT NULL DEFAULT true,
    price numeric(14,2) NOT NULL CONSTRAINT ck_flavor_price CHECK (price BETWEEN 0.01 AND 999999999999.99),
    CONSTRAINT pk_flavor_price PRIMARY KEY (tenant_id,flavor_id,pizza_size_id),
    CONSTRAINT fk_flavor_price_root FOREIGN KEY (tenant_id,product_id,flavor_id) REFERENCES pizza_flavor(tenant_id,product_id,id),
    CONSTRAINT fk_flavor_price_size FOREIGN KEY (tenant_id,product_id,pizza_size_id) REFERENCES pizza_size(tenant_id,product_id,id)
);
CREATE INDEX active_flavor_prices ON pizza_flavor_price(tenant_id,product_id,pizza_size_id) WHERE active;

CREATE TABLE addon_option (
    id uuid CONSTRAINT pk_addon_option PRIMARY KEY,
    tenant_id uuid NOT NULL CONSTRAINT fk_addon_option_tenant REFERENCES tenant(id),
    product_id uuid NOT NULL,
    product_type varchar(16) NOT NULL DEFAULT 'PIZZA' CONSTRAINT ck_addon_option_type CHECK (product_type='PIZZA'),
    name varchar(150) NOT NULL CONSTRAINT ck_addon_option_name CHECK (btrim(name)<>''),
    kind varchar(8) NOT NULL CONSTRAINT ck_option_kind CHECK (kind IN ('CRUST','ADDON')),
    active boolean NOT NULL DEFAULT true,
    version bigint NOT NULL DEFAULT 0 CONSTRAINT ck_addon_option_version CHECK (version>=0),
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    updated_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    CONSTRAINT uq_addon_option_tenant UNIQUE (tenant_id,id),
    CONSTRAINT uq_addon_option_product UNIQUE (tenant_id,product_id,id),
    CONSTRAINT fk_addon_option_product FOREIGN KEY (tenant_id,product_id,product_type) REFERENCES product(tenant_id,id,type)
);
CREATE UNIQUE INDEX uq_option_name ON addon_option(tenant_id,product_id,kind,lower(name));
CREATE INDEX addon_option_page ON addon_option(tenant_id,product_id,name,id);
CREATE TRIGGER freeze_addon_option BEFORE UPDATE ON addon_option
    FOR EACH ROW WHEN (OLD.product_id IS DISTINCT FROM NEW.product_id OR OLD.kind IS DISTINCT FROM NEW.kind)
    EXECUTE FUNCTION reject_catalog_move();

CREATE TABLE pizza_option_price (
    tenant_id uuid NOT NULL CONSTRAINT fk_option_price_tenant REFERENCES tenant(id),
    product_id uuid NOT NULL,
    option_id uuid NOT NULL,
    pizza_size_id uuid NOT NULL,
    active boolean NOT NULL DEFAULT true,
    price numeric(14,2) NOT NULL CONSTRAINT ck_option_price CHECK (price BETWEEN 0 AND 999999999999.99),
    CONSTRAINT pk_option_price PRIMARY KEY (tenant_id,option_id,pizza_size_id),
    CONSTRAINT fk_option_price_root FOREIGN KEY (tenant_id,product_id,option_id) REFERENCES addon_option(tenant_id,product_id,id),
    CONSTRAINT fk_option_price_size FOREIGN KEY (tenant_id,product_id,pizza_size_id) REFERENCES pizza_size(tenant_id,product_id,id)
);
CREATE INDEX active_option_prices ON pizza_option_price(tenant_id,product_id,pizza_size_id) WHERE active;

ALTER TABLE order_item
    DROP CONSTRAINT order_item_unit_price_snapshot_check,
    ALTER COLUMN unit_price_snapshot TYPE numeric(16,2),
    ALTER COLUMN total_price_snapshot TYPE numeric(19,2),
    ALTER COLUMN product_variant_id DROP NOT NULL,
    ADD COLUMN item_type varchar(16),
    ADD COLUMN pizza_size_id uuid,
    ADD COLUMN size_name_snapshot varchar(150),
    ADD COLUMN pricing_rule_snapshot varchar(20),
    ADD COLUMN base_price_snapshot numeric(14,2),
    ADD COLUMN addons_price_snapshot numeric(16,2),
    ADD COLUMN flavor_count integer,
    ADD COLUMN option_count integer;

UPDATE order_item SET item_type='SIMPLE',base_price_snapshot=unit_price_snapshot,
    addons_price_snapshot=0,flavor_count=0,option_count=0;

ALTER TABLE order_item
    ALTER COLUMN item_type SET NOT NULL,
    ALTER COLUMN base_price_snapshot SET NOT NULL,
    ALTER COLUMN addons_price_snapshot SET NOT NULL,
    ALTER COLUMN flavor_count SET NOT NULL,
    ALTER COLUMN option_count SET NOT NULL,
    ADD CONSTRAINT fk_item_type FOREIGN KEY (tenant_id,product_id,item_type) REFERENCES product(tenant_id,id,type),
    ADD CONSTRAINT fk_item_size FOREIGN KEY (tenant_id,product_id,pizza_size_id) REFERENCES pizza_size(tenant_id,product_id,id),
    ADD CONSTRAINT uq_item_flavors UNIQUE (tenant_id,product_id,id,flavor_count),
    ADD CONSTRAINT uq_item_options UNIQUE (tenant_id,product_id,id,option_count),
    ADD CONSTRAINT ck_item_sum CHECK (base_price_snapshot BETWEEN 0.01 AND 999999999999.99
        AND unit_price_snapshot=base_price_snapshot+addons_price_snapshot),
    ADD CONSTRAINT ck_item_shape CHECK (
        (item_type='SIMPLE' AND product_variant_id IS NOT NULL AND pizza_size_id IS NULL
         AND size_name_snapshot IS NULL AND pricing_rule_snapshot IS NULL
         AND addons_price_snapshot=0 AND flavor_count=0 AND option_count=0)
        OR (item_type='PIZZA' AND product_variant_id IS NULL AND pizza_size_id IS NOT NULL
         AND size_name_snapshot IS NOT NULL AND btrim(size_name_snapshot)<>''
         AND pricing_rule_snapshot IS NOT NULL AND pricing_rule_snapshot IN ('HIGHEST_PRICE','AVERAGE_PRICE')
         AND flavor_count BETWEEN 1 AND 4 AND option_count BETWEEN 0 AND 21
         AND addons_price_snapshot BETWEEN 0 AND option_count*999999999999.99
         AND unit_price_snapshot BETWEEN 0.01 AND 21999999999999.78));

CREATE OR REPLACE FUNCTION protect_order_history() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_LEVEL='ROW' THEN
        IF ROW(OLD.id,OLD.tenant_id,OLD.batch_id,OLD.product_id,OLD.product_variant_id,OLD.product_name_snapshot,OLD.unit_price_snapshot,OLD.quantity,OLD.total_price_snapshot,OLD.destination_snapshot,OLD.notes,OLD.item_type,OLD.pizza_size_id,OLD.size_name_snapshot,OLD.pricing_rule_snapshot,OLD.base_price_snapshot,OLD.addons_price_snapshot,OLD.flavor_count,OLD.option_count)
            IS NOT DISTINCT FROM ROW(NEW.id,NEW.tenant_id,NEW.batch_id,NEW.product_id,NEW.product_variant_id,NEW.product_name_snapshot,NEW.unit_price_snapshot,NEW.quantity,NEW.total_price_snapshot,NEW.destination_snapshot,NEW.notes,NEW.item_type,NEW.pizza_size_id,NEW.size_name_snapshot,NEW.pricing_rule_snapshot,NEW.base_price_snapshot,NEW.addons_price_snapshot,NEW.flavor_count,NEW.option_count) THEN
            RETURN NEW;
        END IF;
    END IF;
    RAISE EXCEPTION 'Immutable order history';
END;
$$;

CREATE TABLE order_item_flavor (
    tenant_id uuid NOT NULL CONSTRAINT fk_order_item_flavor_tenant REFERENCES tenant(id),
    order_item_id uuid NOT NULL,
    product_id uuid NOT NULL,
    flavor_id uuid NOT NULL,
    flavor_name_snapshot varchar(150) NOT NULL CONSTRAINT ck_order_item_flavor_name CHECK (btrim(flavor_name_snapshot)<>''),
    flavor_price_snapshot numeric(14,2) NOT NULL CONSTRAINT ck_order_item_flavor_price CHECK (flavor_price_snapshot BETWEEN 0.01 AND 999999999999.99),
    fraction_numerator integer NOT NULL CONSTRAINT ck_numerator CHECK (fraction_numerator=1),
    fraction_denominator integer NOT NULL CONSTRAINT ck_order_item_flavor_count CHECK (fraction_denominator BETWEEN 1 AND 4),
    position integer NOT NULL CONSTRAINT ck_order_item_flavor_position CHECK (position BETWEEN 1 AND fraction_denominator),
    CONSTRAINT pk_order_item_flavor PRIMARY KEY (tenant_id,order_item_id,flavor_id),
    CONSTRAINT uq_order_item_flavor_position UNIQUE (tenant_id,order_item_id,position),
    CONSTRAINT fk_order_item_flavor_component FOREIGN KEY (tenant_id,product_id,flavor_id) REFERENCES pizza_flavor(tenant_id,product_id,id),
    CONSTRAINT fk_order_item_flavor_item FOREIGN KEY (tenant_id,product_id,order_item_id,fraction_denominator) REFERENCES order_item(tenant_id,product_id,id,flavor_count)
);
CREATE TRIGGER freeze_order_item_flavor BEFORE UPDATE OR DELETE OR TRUNCATE ON order_item_flavor
    FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();

CREATE TABLE order_item_addon (
    tenant_id uuid NOT NULL CONSTRAINT fk_order_item_addon_tenant REFERENCES tenant(id),
    order_item_id uuid NOT NULL,
    product_id uuid NOT NULL,
    option_id uuid NOT NULL,
    option_name_snapshot varchar(150) NOT NULL CONSTRAINT ck_order_item_addon_name CHECK (btrim(option_name_snapshot)<>''),
    option_price_snapshot numeric(14,2) NOT NULL CONSTRAINT ck_order_item_addon_price CHECK (option_price_snapshot BETWEEN 0 AND 999999999999.99),
    option_kind_snapshot varchar(8) NOT NULL CONSTRAINT ck_item_kind CHECK (option_kind_snapshot IN ('CRUST','ADDON')),
    option_count integer NOT NULL CONSTRAINT ck_order_item_addon_count CHECK (option_count BETWEEN 1 AND 21),
    position integer NOT NULL CONSTRAINT ck_order_item_addon_position CHECK (position BETWEEN 1 AND option_count),
    CONSTRAINT ck_crust_first CHECK (option_kind_snapshot <> 'CRUST' OR position = 1),
    CONSTRAINT pk_order_item_addon PRIMARY KEY (tenant_id,order_item_id,option_id),
    CONSTRAINT uq_order_item_addon_position UNIQUE (tenant_id,order_item_id,position),
    CONSTRAINT fk_order_item_addon_component FOREIGN KEY (tenant_id,product_id,option_id) REFERENCES addon_option(tenant_id,product_id,id),
    CONSTRAINT fk_order_item_addon_item FOREIGN KEY (tenant_id,product_id,order_item_id,option_count) REFERENCES order_item(tenant_id,product_id,id,option_count)
);
CREATE TRIGGER freeze_order_item_addon BEFORE UPDATE OR DELETE OR TRUNCATE ON order_item_addon
    FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();
CREATE UNIQUE INDEX single_crust ON order_item_addon(tenant_id,order_item_id) WHERE option_kind_snapshot='CRUST';
