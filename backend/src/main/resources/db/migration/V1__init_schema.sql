-- V1__init_schema.sql
-- Migrated from SQL Server Express (Entity Framework 6 model)
-- Target: PostgreSQL

CREATE EXTENSION IF NOT EXISTS "pgcrypto";  -- for gen_random_uuid()

-- -------------------------
-- Reference / lookup tables
-- -------------------------

CREATE TABLE user_types (
    id          UUID         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE roles (
    id          UUID         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    code        VARCHAR(50)  NOT NULL UNIQUE,
    name        VARCHAR(50)  NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE countries (
    id          UUID         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE towns (
    id          UUID         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    country_id  UUID         NOT NULL REFERENCES countries(id)
);

CREATE TABLE sales (
    id          UUID         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    value       DOUBLE PRECISION NOT NULL,
    start_date  DATE         NOT NULL,
    stop_date   DATE         NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE categories (
    id          VARCHAR(100) NOT NULL PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    parent_id   VARCHAR(100) REFERENCES categories(id)
);

-- -------------------------
-- User tables
-- -------------------------

CREATE TABLE user_accounts (
    id          UUID         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE users (
    id              UUID         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    email           VARCHAR(50)  NOT NULL UNIQUE,
    first_name      VARCHAR(50)  NOT NULL,
    last_name       VARCHAR(50)  NOT NULL,
    contact         INTEGER      NOT NULL,
    dob             DATE         NOT NULL,
    gender          VARCHAR(50)  NOT NULL,
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    house           VARCHAR(50)  NOT NULL,
    street          VARCHAR(50)  NOT NULL,
    town_id         UUID         NOT NULL REFERENCES towns(id),
    user_account_id UUID         NOT NULL REFERENCES user_accounts(id),
    user_type_id    UUID         NOT NULL REFERENCES user_types(id)
);

CREATE TABLE user_account_roles (
    user_account_id UUID NOT NULL REFERENCES user_accounts(id),
    role_id         UUID NOT NULL REFERENCES roles(id),
    PRIMARY KEY (user_account_id, role_id)
);

-- -------------------------
-- Product tables
-- -------------------------

CREATE TABLE products (
    id          UUID         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL,
    description VARCHAR(500) NOT NULL,
    image_url   VARCHAR(200) NOT NULL,
    vat_rate    DOUBLE PRECISION NOT NULL,
    quantity    INTEGER      NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    category_id VARCHAR(100) NOT NULL REFERENCES categories(id),
    sale_id     UUID         REFERENCES sales(id)
);

CREATE TABLE product_prices (
    product_id    UUID NOT NULL REFERENCES products(id),
    user_type_id  UUID NOT NULL REFERENCES user_types(id),
    price         DOUBLE PRECISION NOT NULL,
    PRIMARY KEY (product_id, user_type_id)
);

CREATE TABLE reviews (
    id          UUID         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    description VARCHAR(500) NOT NULL,
    rating      INTEGER      NOT NULL CHECK (rating BETWEEN 1 AND 5),
    date        DATE         NOT NULL DEFAULT CURRENT_DATE,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    user_id     UUID         NOT NULL REFERENCES users(id),
    product_id  UUID         NOT NULL REFERENCES products(id)
);

-- -------------------------
-- Cart & Orders
-- -------------------------

CREATE TABLE cart_items (
    id          UUID    NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    quantity    INTEGER NOT NULL CHECK (quantity > 0),
    product_id  UUID    NOT NULL REFERENCES products(id),
    user_id     UUID    NOT NULL REFERENCES users(id),
    UNIQUE (product_id, user_id)
);

CREATE TABLE orders (
    id          UUID         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    date        DATE         NOT NULL DEFAULT CURRENT_DATE,
    status      VARCHAR(50)  NOT NULL,
    number      INTEGER      NOT NULL,
    user_id     UUID         NOT NULL REFERENCES users(id)
);

CREATE TABLE order_details (
    id                  UUID             NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    product_quantity    INTEGER          NOT NULL,
    product_price       DOUBLE PRECISION NOT NULL,
    product_vat_rate    DOUBLE PRECISION NOT NULL,
    order_id            UUID             NOT NULL REFERENCES orders(id),
    product_id          UUID             NOT NULL REFERENCES products(id)
);

-- -------------------------
-- Navigation / UI
-- -------------------------

CREATE TABLE menus (
    id              VARCHAR(50) NOT NULL PRIMARY KEY,
    name            VARCHAR(50) NOT NULL,
    active          BOOLEAN     NOT NULL DEFAULT TRUE,
    action_name     VARCHAR(50) NOT NULL,
    controller_name VARCHAR(50) NOT NULL,
    parent_id       VARCHAR(50) REFERENCES menus(id)
);

CREATE TABLE menu_roles (
    menu_id VARCHAR(50) NOT NULL REFERENCES menus(id),
    role_id UUID        NOT NULL REFERENCES roles(id),
    PRIMARY KEY (menu_id, role_id)
);

CREATE TABLE carousel_items (
    id          UUID         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    image_url   VARCHAR(50)  NOT NULL,
    description VARCHAR(50)  NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE menu_carousel_items (
    menu_id          VARCHAR(50) NOT NULL REFERENCES menus(id),
    carousel_item_id UUID        NOT NULL REFERENCES carousel_items(id),
    PRIMARY KEY (menu_id, carousel_item_id)
);

-- -------------------------
-- Audit
-- -------------------------

CREATE TABLE audits (
    id          UUID        NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    description VARCHAR(50) NOT NULL,
    type        VARCHAR(50) NOT NULL,
    user_id     UUID        REFERENCES users(id)
);

-- -------------------------
-- Indexes
-- -------------------------

CREATE INDEX idx_products_category   ON products(category_id);
CREATE INDEX idx_products_sale       ON products(sale_id);
CREATE INDEX idx_reviews_product     ON reviews(product_id);
CREATE INDEX idx_cart_items_user     ON cart_items(user_id);
CREATE INDEX idx_orders_user         ON orders(user_id);
CREATE INDEX idx_order_details_order ON order_details(order_id);
CREATE INDEX idx_users_account       ON users(user_account_id);
