-- V2__seed_data.sql
-- Development seed data — only runs when the 'dev' Spring profile is active
-- (Flyway location 'classpath:db/seed' is added in application-dev.yml)

-- ─────────────────────────────────────────────────────────────────
-- Reference / lookup data
-- ─────────────────────────────────────────────────────────────────

INSERT INTO user_types (id, name, active) VALUES
    ('11111111-0000-0000-0000-000000000001', 'Standard',   TRUE),
    ('11111111-0000-0000-0000-000000000002', 'Wholesale',  TRUE);

INSERT INTO roles (id, code, name, active) VALUES
    ('22222222-0000-0000-0000-000000000001', 'USR', 'User',  TRUE),
    ('22222222-0000-0000-0000-000000000002', 'ADM', 'Admin', TRUE);

INSERT INTO countries (id, name, active) VALUES
    ('33333333-0000-0000-0000-000000000001', 'United Kingdom', TRUE),
    ('33333333-0000-0000-0000-000000000002', 'United States',  TRUE),
    ('33333333-0000-0000-0000-000000000003', 'Malta',          TRUE);

INSERT INTO towns (id, name, active, country_id) VALUES
    ('44444444-0000-0000-0000-000000000001', 'London',   TRUE, '33333333-0000-0000-0000-000000000001'),
    ('44444444-0000-0000-0000-000000000002', 'New York', TRUE, '33333333-0000-0000-0000-000000000002'),
    ('44444444-0000-0000-0000-000000000003', 'Valletta', TRUE, '33333333-0000-0000-0000-000000000003');

-- Active summer sale (20% off)
INSERT INTO sales (id, value, start_date, stop_date, active) VALUES
    ('55555555-0000-0000-0000-000000000001', 20.0, CURRENT_DATE - INTERVAL '7 days',  CURRENT_DATE + INTERVAL '30 days', TRUE),
    ('55555555-0000-0000-0000-000000000002', 10.0, CURRENT_DATE - INTERVAL '60 days', CURRENT_DATE - INTERVAL '1 day',  FALSE);

-- ─────────────────────────────────────────────────────────────────
-- Categories (hierarchical)
-- ─────────────────────────────────────────────────────────────────

INSERT INTO categories (id, name, active, parent_id) VALUES
    ('electronics',       'Electronics',   TRUE, NULL),
    ('laptops',           'Laptops',       TRUE, 'electronics'),
    ('phones',            'Phones',        TRUE, 'electronics'),
    ('accessories',       'Accessories',   TRUE, 'electronics'),
    ('clothing',          'Clothing',      TRUE, NULL),
    ('mens-clothing',     'Men''s',        TRUE, 'clothing'),
    ('womens-clothing',   'Women''s',      TRUE, 'clothing'),
    ('books',             'Books',         TRUE, NULL),
    ('fiction',           'Fiction',       TRUE, 'books'),
    ('non-fiction',       'Non-Fiction',   TRUE, 'books');

-- ─────────────────────────────────────────────────────────────────
-- User accounts (passwords: password123 / admin123 / alice123)
-- ─────────────────────────────────────────────────────────────────

INSERT INTO user_accounts (id, username, password, active) VALUES
    ('aaaaaaaa-0000-0000-0000-000000000001', 'admin', '$2a$10$95LGLvy8EcUt4mYU1L5LguIPVZBipxFKtqVpXHiavSXvzK1ebwXL.', TRUE),
    ('aaaaaaaa-0000-0000-0000-000000000002', 'alice', '$2a$10$6lQdTpa0WNmov6DDrLK3aeqM5GdakTV6/2rKx.G7YUDTSJNjGUsS.', TRUE),
    ('aaaaaaaa-0000-0000-0000-000000000003', 'bob',   '$2a$10$rOYel6zGSNf99tS6h5xXyOgQY4nz.EO0rB3m9HN5yGHC2p8ZZ6Y1K', TRUE);

INSERT INTO users (id, email, first_name, last_name, contact, dob, gender, active,
                   house, street, town_id, user_account_id, user_type_id) VALUES
    ('bbbbbbbb-0000-0000-0000-000000000001', 'admin@example.com', 'Admin',  'User',  0123456789, '1985-01-01', 'Male',   TRUE, '1',  'Admin St',  '44444444-0000-0000-0000-000000000001', 'aaaaaaaa-0000-0000-0000-000000000001', '11111111-0000-0000-0000-000000000001'),
    ('bbbbbbbb-0000-0000-0000-000000000002', 'alice@example.com', 'Alice',  'Smith', 0712345678, '1992-06-15', 'Female', TRUE, '42', 'Baker St',  '44444444-0000-0000-0000-000000000001', 'aaaaaaaa-0000-0000-0000-000000000002', '11111111-0000-0000-0000-000000000001'),
    ('bbbbbbbb-0000-0000-0000-000000000003', 'bob@example.com',   'Bob',    'Jones', 0798765432, '1988-11-30', 'Male',   TRUE, '7',  'Main Ave',  '44444444-0000-0000-0000-000000000002', 'aaaaaaaa-0000-0000-0000-000000000003', '11111111-0000-0000-0000-000000000002');

INSERT INTO user_account_roles (user_account_id, role_id) VALUES
    ('aaaaaaaa-0000-0000-0000-000000000001', '22222222-0000-0000-0000-000000000002'), -- admin → ADM
    ('aaaaaaaa-0000-0000-0000-000000000002', '22222222-0000-0000-0000-000000000001'), -- alice → USR
    ('aaaaaaaa-0000-0000-0000-000000000003', '22222222-0000-0000-0000-000000000001'); -- bob   → USR

-- ─────────────────────────────────────────────────────────────────
-- Products
-- ─────────────────────────────────────────────────────────────────

INSERT INTO products (id, name, description, image_url, vat_rate, quantity, active, category_id, sale_id) VALUES
    -- Laptops
    ('cccccccc-0000-0000-0000-000000000001', 'ProBook 15',
     'Powerful 15" laptop with Intel Core i7, 16GB RAM, 512GB SSD. Perfect for professionals and creatives.',
     'https://placehold.co/400x300/2c3e50/fff?text=ProBook+15', 0.20, 25, TRUE, 'laptops', NULL),

    ('cccccccc-0000-0000-0000-000000000002', 'AirSlim 13',
     'Ultra-thin 13" laptop weighing just 1.1kg. All-day battery life up to 18 hours.',
     'https://placehold.co/400x300/2980b9/fff?text=AirSlim+13', 0.20, 12, TRUE, 'laptops', '55555555-0000-0000-0000-000000000001'),

    ('cccccccc-0000-0000-0000-000000000003', 'WorkStation Pro',
     'High-performance 17" workstation with NVIDIA RTX 4070, 32GB RAM, 1TB NVMe SSD.',
     'https://placehold.co/400x300/1a252f/fff?text=WorkStation', 0.20, 8, TRUE, 'laptops', NULL),

    -- Phones
    ('cccccccc-0000-0000-0000-000000000004', 'Nova X12',
     'Flagship smartphone with 6.7" OLED display, 200MP camera, and 5000mAh battery.',
     'https://placehold.co/400x300/e74c3c/fff?text=Nova+X12', 0.20, 50, TRUE, 'phones', '55555555-0000-0000-0000-000000000001'),

    ('cccccccc-0000-0000-0000-000000000005', 'Pixel Lite 6',
     'Compact 6.1" smartphone with pure Android experience and guaranteed 5 years of updates.',
     'https://placehold.co/400x300/27ae60/fff?text=Pixel+Lite', 0.20, 35, TRUE, 'phones', NULL),

    ('cccccccc-0000-0000-0000-000000000006', 'BudgetPhone SE',
     'Reliable entry-level smartphone with 6.5" display and all-day battery. Great value.',
     'https://placehold.co/400x300/7f8c8d/fff?text=BudgetPhone', 0.20, 80, TRUE, 'phones', NULL),

    -- Accessories
    ('cccccccc-0000-0000-0000-000000000007', 'Wireless Earbuds Pro',
     'True wireless earbuds with 30hr battery, ANC, and IPX5 water resistance.',
     'https://placehold.co/400x300/8e44ad/fff?text=Earbuds+Pro', 0.20, 60, TRUE, 'accessories', NULL),

    ('cccccccc-0000-0000-0000-000000000008', 'USB-C Hub 7-in-1',
     'Expand your laptop with 4K HDMI, 3× USB-A, SD card reader, and 100W PD charging.',
     'https://placehold.co/400x300/d35400/fff?text=USB-C+Hub', 0.20, 40, TRUE, 'accessories', '55555555-0000-0000-0000-000000000001'),

    -- Clothing
    ('cccccccc-0000-0000-0000-000000000009', 'Classic Oxford Shirt',
     '100% cotton Oxford shirt. Slim fit. Available in white, blue, and light grey.',
     'https://placehold.co/400x300/2c3e50/fff?text=Oxford+Shirt', 0.20, 100, TRUE, 'mens-clothing', NULL),

    ('cccccccc-0000-0000-0000-000000000010', 'Summer Floral Dress',
     'Lightweight floral print midi dress. Perfect for warm weather. Machine washable.',
     'https://placehold.co/400x300/e91e8c/fff?text=Floral+Dress', 0.20, 45, TRUE, 'womens-clothing', NULL),

    ('cccccccc-0000-0000-0000-000000000011', 'Slim Chinos',
     'Versatile slim-fit chinos in stretch cotton. Available in navy, khaki, and olive.',
     'https://placehold.co/400x300/795548/fff?text=Slim+Chinos', 0.20, 70, TRUE, 'mens-clothing', NULL),

    -- Books
    ('cccccccc-0000-0000-0000-000000000012', 'The Pragmatic Programmer',
     'A timeless guide for software developers. 20th anniversary edition with new insights.',
     'https://placehold.co/400x300/f39c12/fff?text=Pragmatic+Prog', 0.00, 200, TRUE, 'non-fiction', NULL),

    ('cccccccc-0000-0000-0000-000000000013', 'Clean Code',
     'A handbook of agile software craftsmanship by Robert C. Martin.',
     'https://placehold.co/400x300/c0392b/fff?text=Clean+Code', 0.00, 150, TRUE, 'non-fiction', NULL),

    ('cccccccc-0000-0000-0000-000000000014', 'Dune',
     'Frank Herbert''s epic science fiction masterpiece. Now a major motion picture.',
     'https://placehold.co/400x300/1a6b3c/fff?text=Dune', 0.00, 90, TRUE, 'fiction', NULL),

    ('cccccccc-0000-0000-0000-000000000015', 'The Midnight Library',
     'A thought-provoking novel about a library between life and death.',
     'https://placehold.co/400x300/2c3e50/fff?text=Midnight+Lib', 0.00, 65, TRUE, 'fiction', NULL);

-- ─────────────────────────────────────────────────────────────────
-- Product prices (Standard and Wholesale)
-- ─────────────────────────────────────────────────────────────────

INSERT INTO product_prices (product_id, user_type_id, price) VALUES
    -- ProBook 15
    ('cccccccc-0000-0000-0000-000000000001', '11111111-0000-0000-0000-000000000001', 1299.99),
    ('cccccccc-0000-0000-0000-000000000001', '11111111-0000-0000-0000-000000000002', 1049.99),
    -- AirSlim 13 (on 20% sale)
    ('cccccccc-0000-0000-0000-000000000002', '11111111-0000-0000-0000-000000000001', 999.99),
    ('cccccccc-0000-0000-0000-000000000002', '11111111-0000-0000-0000-000000000002', 799.99),
    -- WorkStation Pro
    ('cccccccc-0000-0000-0000-000000000003', '11111111-0000-0000-0000-000000000001', 2499.99),
    ('cccccccc-0000-0000-0000-000000000003', '11111111-0000-0000-0000-000000000002', 1999.99),
    -- Nova X12 (on 20% sale)
    ('cccccccc-0000-0000-0000-000000000004', '11111111-0000-0000-0000-000000000001', 899.99),
    ('cccccccc-0000-0000-0000-000000000004', '11111111-0000-0000-0000-000000000002', 749.99),
    -- Pixel Lite 6
    ('cccccccc-0000-0000-0000-000000000005', '11111111-0000-0000-0000-000000000001', 599.99),
    ('cccccccc-0000-0000-0000-000000000005', '11111111-0000-0000-0000-000000000002', 499.99),
    -- BudgetPhone SE
    ('cccccccc-0000-0000-0000-000000000006', '11111111-0000-0000-0000-000000000001', 249.99),
    ('cccccccc-0000-0000-0000-000000000006', '11111111-0000-0000-0000-000000000002', 199.99),
    -- Wireless Earbuds Pro
    ('cccccccc-0000-0000-0000-000000000007', '11111111-0000-0000-0000-000000000001', 149.99),
    ('cccccccc-0000-0000-0000-000000000007', '11111111-0000-0000-0000-000000000002', 119.99),
    -- USB-C Hub (on 20% sale)
    ('cccccccc-0000-0000-0000-000000000008', '11111111-0000-0000-0000-000000000001', 59.99),
    ('cccccccc-0000-0000-0000-000000000008', '11111111-0000-0000-0000-000000000002', 44.99),
    -- Oxford Shirt
    ('cccccccc-0000-0000-0000-000000000009', '11111111-0000-0000-0000-000000000001', 49.99),
    ('cccccccc-0000-0000-0000-000000000009', '11111111-0000-0000-0000-000000000002', 34.99),
    -- Floral Dress
    ('cccccccc-0000-0000-0000-000000000010', '11111111-0000-0000-0000-000000000001', 69.99),
    ('cccccccc-0000-0000-0000-000000000010', '11111111-0000-0000-0000-000000000002', 54.99),
    -- Slim Chinos
    ('cccccccc-0000-0000-0000-000000000011', '11111111-0000-0000-0000-000000000001', 59.99),
    ('cccccccc-0000-0000-0000-000000000011', '11111111-0000-0000-0000-000000000002', 44.99),
    -- The Pragmatic Programmer
    ('cccccccc-0000-0000-0000-000000000012', '11111111-0000-0000-0000-000000000001', 39.99),
    ('cccccccc-0000-0000-0000-000000000012', '11111111-0000-0000-0000-000000000002', 29.99),
    -- Clean Code
    ('cccccccc-0000-0000-0000-000000000013', '11111111-0000-0000-0000-000000000001', 34.99),
    ('cccccccc-0000-0000-0000-000000000013', '11111111-0000-0000-0000-000000000002', 24.99),
    -- Dune
    ('cccccccc-0000-0000-0000-000000000014', '11111111-0000-0000-0000-000000000001', 14.99),
    ('cccccccc-0000-0000-0000-000000000014', '11111111-0000-0000-0000-000000000002', 10.99),
    -- The Midnight Library
    ('cccccccc-0000-0000-0000-000000000015', '11111111-0000-0000-0000-000000000001', 12.99),
    ('cccccccc-0000-0000-0000-000000000015', '11111111-0000-0000-0000-000000000002',  9.99);

-- ─────────────────────────────────────────────────────────────────
-- Reviews
-- ─────────────────────────────────────────────────────────────────

INSERT INTO reviews (id, description, rating, date, active, user_id, product_id) VALUES
    (gen_random_uuid(), 'Incredible laptop — fast, quiet, and the display is stunning. Worth every penny.',       5, CURRENT_DATE - 20, TRUE, 'bbbbbbbb-0000-0000-0000-000000000002', 'cccccccc-0000-0000-0000-000000000001'),
    (gen_random_uuid(), 'Good performance but runs warm under load. Fans can be loud during heavy tasks.',        3, CURRENT_DATE - 15, TRUE, 'bbbbbbbb-0000-0000-0000-000000000003', 'cccccccc-0000-0000-0000-000000000001'),
    (gen_random_uuid(), 'So lightweight! Perfect travel companion. Battery easily lasts a full workday.',        5, CURRENT_DATE - 10, TRUE, 'bbbbbbbb-0000-0000-0000-000000000002', 'cccccccc-0000-0000-0000-000000000002'),
    (gen_random_uuid(), 'Best camera I''ve used on a phone. The 200MP shots are mind-blowing in daylight.',      5, CURRENT_DATE - 30, TRUE, 'bbbbbbbb-0000-0000-0000-000000000002', 'cccccccc-0000-0000-0000-000000000004'),
    (gen_random_uuid(), 'Great phone overall but it''s a bit large for one-handed use.',                         4, CURRENT_DATE - 25, TRUE, 'bbbbbbbb-0000-0000-0000-000000000003', 'cccccccc-0000-0000-0000-000000000004'),
    (gen_random_uuid(), 'Solid budget phone. Does everything I need without breaking the bank.',                  4, CURRENT_DATE - 12, TRUE, 'bbbbbbbb-0000-0000-0000-000000000003', 'cccccccc-0000-0000-0000-000000000006'),
    (gen_random_uuid(), 'Amazing sound quality and ANC is genuinely impressive for the price.',                  5, CURRENT_DATE -  5, TRUE, 'bbbbbbbb-0000-0000-0000-000000000002', 'cccccccc-0000-0000-0000-000000000007'),
    (gen_random_uuid(), 'Essential hub. Works perfectly with my laptop. Build quality feels premium.',           5, CURRENT_DATE - 18, TRUE, 'bbbbbbbb-0000-0000-0000-000000000003', 'cccccccc-0000-0000-0000-000000000008'),
    (gen_random_uuid(), 'Great fit and fabric. Looks sharp in meetings. Washes well too.',                       4, CURRENT_DATE - 40, TRUE, 'bbbbbbbb-0000-0000-0000-000000000003', 'cccccccc-0000-0000-0000-000000000009'),
    (gen_random_uuid(), 'Changed how I think about software. Every developer should read this.',                 5, CURRENT_DATE - 60, TRUE, 'bbbbbbbb-0000-0000-0000-000000000002', 'cccccccc-0000-0000-0000-000000000012'),
    (gen_random_uuid(), 'A classic. Some examples feel dated but the principles are timeless.',                  4, CURRENT_DATE - 45, TRUE, 'bbbbbbbb-0000-0000-0000-000000000003', 'cccccccc-0000-0000-0000-000000000013'),
    (gen_random_uuid(), 'An absolute masterpiece of world-building. Re-read it every few years.',                5, CURRENT_DATE - 35, TRUE, 'bbbbbbbb-0000-0000-0000-000000000002', 'cccccccc-0000-0000-0000-000000000014');

-- ─────────────────────────────────────────────────────────────────
-- Orders (Alice has 2 completed orders, Bob has 1)
-- ─────────────────────────────────────────────────────────────────

INSERT INTO orders (id, date, status, number, user_id) VALUES
    ('dddddddd-0000-0000-0000-000000000001', CURRENT_DATE - 45, 'DELIVERED', 1001, 'bbbbbbbb-0000-0000-0000-000000000002'),
    ('dddddddd-0000-0000-0000-000000000002', CURRENT_DATE - 10, 'SHIPPED',   1002, 'bbbbbbbb-0000-0000-0000-000000000002'),
    ('dddddddd-0000-0000-0000-000000000003', CURRENT_DATE -  3, 'PENDING',   1003, 'bbbbbbbb-0000-0000-0000-000000000003');

INSERT INTO order_details (id, product_quantity, product_price, product_vat_rate, order_id, product_id) VALUES
    -- Alice order 1: ProBook 15 + Earbuds
    (gen_random_uuid(), 1, 1299.99, 0.20, 'dddddddd-0000-0000-0000-000000000001', 'cccccccc-0000-0000-0000-000000000001'),
    (gen_random_uuid(), 1,  149.99, 0.20, 'dddddddd-0000-0000-0000-000000000001', 'cccccccc-0000-0000-0000-000000000007'),
    -- Alice order 2: Nova X12 + USB-C Hub
    (gen_random_uuid(), 1,  899.99, 0.20, 'dddddddd-0000-0000-0000-000000000002', 'cccccccc-0000-0000-0000-000000000004'),
    (gen_random_uuid(), 2,   59.99, 0.20, 'dddddddd-0000-0000-0000-000000000002', 'cccccccc-0000-0000-0000-000000000008'),
    -- Bob order: Clean Code + Dune + Oxford Shirt
    (gen_random_uuid(), 1,   34.99, 0.00, 'dddddddd-0000-0000-0000-000000000003', 'cccccccc-0000-0000-0000-000000000013'),
    (gen_random_uuid(), 1,   14.99, 0.00, 'dddddddd-0000-0000-0000-000000000003', 'cccccccc-0000-0000-0000-000000000014'),
    (gen_random_uuid(), 2,   49.99, 0.20, 'dddddddd-0000-0000-0000-000000000003', 'cccccccc-0000-0000-0000-000000000009');

-- Widen carousel image_url to fit full placeholder URLs
ALTER TABLE carousel_items ALTER COLUMN image_url TYPE VARCHAR(200);

-- ─────────────────────────────────────────────────────────────────
-- Carousel items
-- ─────────────────────────────────────────────────────────────────

INSERT INTO carousel_items (id, image_url, description, active) VALUES
    ('eeeeeeee-0000-0000-0000-000000000001', 'https://placehold.co/1200x400/e74c3c/fff?text=Summer+Sale', 'Summer Sale — Up to 20% off', TRUE),
    ('eeeeeeee-0000-0000-0000-000000000002', 'https://placehold.co/1200x400/2980b9/fff?text=New+Laptops', 'New Laptop Collection',       TRUE),
    ('eeeeeeee-0000-0000-0000-000000000003', 'https://placehold.co/1200x400/27ae60/fff?text=Smartphones', 'Latest Smartphones',          TRUE),
    ('eeeeeeee-0000-0000-0000-000000000004', 'https://placehold.co/1200x400/8e44ad/fff?text=Books',       'Books for Every Reader',      FALSE);

-- ─────────────────────────────────────────────────────────────────
-- Menus
-- ─────────────────────────────────────────────────────────────────

INSERT INTO menus (id, name, active, action_name, controller_name, parent_id) VALUES
    ('shop',         'Shop',         TRUE,  'Index',    'Products',   NULL),
    ('electronics',  'Electronics',  TRUE,  'Category', 'Products',   'shop'),
    ('clothing',     'Clothing',     TRUE,  'Category', 'Products',   'shop'),
    ('books',        'Books',        TRUE,  'Category', 'Products',   'shop'),
    ('account',      'My Account',   TRUE,  'Index',    'User',       NULL),
    ('orders',       'My Orders',    TRUE,  'Index',    'Order',      'account'),
    ('profile',      'Profile',      TRUE,  'Profile',  'User',       'account');

-- Give all menus the USR role so logged-in users can see them
INSERT INTO menu_roles (menu_id, role_id)
SELECT m.id, '22222222-0000-0000-0000-000000000001'
FROM menus m;
