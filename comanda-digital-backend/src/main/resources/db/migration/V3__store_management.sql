ALTER TABLE user_account ADD COLUMN version bigint NOT NULL DEFAULT 0 CHECK (version >= 0);
CREATE INDEX team_page ON user_account (tenant_id, name, id);

CREATE TABLE dining_table (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    label varchar(50) NOT NULL CHECK (btrim(label) <> ''),
    capacity integer NOT NULL CHECK (capacity > 0),
    active boolean NOT NULL DEFAULT true,
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
    created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (tenant_id, id)
);
CREATE UNIQUE INDEX uq_table_label ON dining_table (tenant_id, lower(label));
CREATE INDEX dining_table_page ON dining_table (tenant_id, label, id);

CREATE TABLE category (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    name varchar(150) NOT NULL CHECK (btrim(name) <> ''),
    active boolean NOT NULL DEFAULT true,
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
    created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (tenant_id, id)
);
CREATE UNIQUE INDEX uq_category_name ON category (tenant_id, lower(name));
CREATE INDEX category_page ON category (tenant_id, name, id);

CREATE TABLE product (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    category_id uuid NOT NULL,
    name varchar(150) NOT NULL CHECK (btrim(name) <> ''),
    type varchar(16) NOT NULL CHECK (type = 'SIMPLE'),
    destination varchar(16) NOT NULL CHECK (destination IN ('BAR','KITCHEN')),
    FOREIGN KEY (tenant_id, category_id) REFERENCES category(tenant_id, id),
    active boolean NOT NULL DEFAULT true,
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
    created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (tenant_id, id)
);
CREATE UNIQUE INDEX uq_product_name ON product (tenant_id, category_id, lower(name));
CREATE INDEX product_page ON product (tenant_id, name, id);

CREATE TABLE product_variant (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    product_id uuid NOT NULL,
    price numeric(14,2) NOT NULL CHECK (price BETWEEN 0.01 AND 999999999999.99),
    FOREIGN KEY (tenant_id, product_id) REFERENCES product(tenant_id, id),
    UNIQUE (tenant_id, product_id),
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
    created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (tenant_id, id)
);
