CREATE TABLE tenant (
    id uuid PRIMARY KEY,
    name varchar(150) NOT NULL CHECK (btrim(name) <> ''),
    active boolean NOT NULL
);

CREATE TABLE user_account (
    id uuid PRIMARY KEY,
    tenant_id uuid REFERENCES tenant(id),
    name varchar(150) NOT NULL CHECK (btrim(name) <> ''),
    email varchar(254) NOT NULL UNIQUE CHECK (email = lower(btrim(email)) AND email <> ''),
    password_hash varchar(60) NOT NULL,
    role varchar(16) NOT NULL CHECK (role IN ('ADMIN','OWNER','MANAGER','WAITER','CASHIER','KITCHEN')),
    active boolean NOT NULL,
    must_change_password boolean NOT NULL,
    auth_version bigint NOT NULL DEFAULT 0 CHECK (auth_version >= 0),
    CHECK ((role = 'ADMIN') = (tenant_id IS NULL))
);

CREATE INDEX account_by_tenant ON user_account(tenant_id);
