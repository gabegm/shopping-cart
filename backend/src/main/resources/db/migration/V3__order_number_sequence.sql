-- Replace the MAX(number)+1 pattern with an atomic sequence to avoid
-- duplicate order numbers under concurrent checkouts.
-- Seed the sequence from the current max so existing data stays consistent.
CREATE SEQUENCE order_number_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- Advance past any existing orders so the next number is always unique.
-- setval(name, value, is_called => false): nextval() will return exactly `value` on
-- the first call, not value+1. This correctly handles both a fresh database
-- (MAX is NULL → advance to 1) and an existing database with orders (advance past MAX).
SELECT setval('order_number_seq', COALESCE((SELECT MAX(number) FROM orders), 0) + 1, false);

ALTER TABLE orders
    ALTER COLUMN number SET DEFAULT nextval('order_number_seq');

ALTER TABLE orders
    ADD CONSTRAINT orders_number_unique UNIQUE (number);
