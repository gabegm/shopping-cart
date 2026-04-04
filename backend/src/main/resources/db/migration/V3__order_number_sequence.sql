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
SELECT setval('order_number_seq', COALESCE((SELECT MAX(number) FROM orders), 0));

ALTER TABLE orders
    ALTER COLUMN number SET DEFAULT nextval('order_number_seq');

ALTER TABLE orders
    ADD CONSTRAINT orders_number_unique UNIQUE (number);
