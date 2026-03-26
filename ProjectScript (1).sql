-- Clean drop (drop view first)
DROP VIEW IF EXISTS vw_daily_user_purchases;

DROP TABLE IF EXISTS purchase_items;
DROP TABLE IF EXISTS shopping_trips;
DROP TABLE IF EXISTS store_address;
DROP TABLE IF EXISTS stores;
DROP TABLE IF EXISTS addresses;
DROP TABLE IF EXISTS users;

-- Users
CREATE TABLE users (
    user_id    SERIAL PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name  VARCHAR(50) NOT NULL
);

-- Addresses
CREATE TABLE addresses (
    address_id SERIAL PRIMARY KEY,
    street     VARCHAR(100) NOT NULL,
    city       VARCHAR(50)  NOT NULL,
    state      CHAR(2)      NOT NULL,
    zip        VARCHAR(10)  NOT NULL
);

-- Stores (NO address_id here anymore)
CREATE TABLE stores (
    store_id SERIAL PRIMARY KEY,
    name     VARCHAR(100) NOT NULL
);

-- Junction table: Store ↔ Address (many-to-many)
CREATE TABLE store_address (
    store_address_id SERIAL PRIMARY KEY,
    store_id   INT NOT NULL,
    address_id INT NOT NULL,
    CONSTRAINT fk_store
        FOREIGN KEY (store_id)
        REFERENCES stores(store_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_address
        FOREIGN KEY (address_id)
        REFERENCES addresses(address_id)
        ON DELETE CASCADE,
    CONSTRAINT uq_store_address UNIQUE (store_id, address_id)
);

-- Shopping trips
CREATE TABLE shopping_trips (
    trip_id   SERIAL PRIMARY KEY,
    user_id   INTEGER NOT NULL,
    trip_date DATE    NOT NULL,
    CONSTRAINT fk_trip_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE
);

-- Purchase items
CREATE TABLE purchase_items (
    item_id      SERIAL PRIMARY KEY,
    trip_id      INTEGER NOT NULL,
    store_id     INTEGER NOT NULL,
    name         VARCHAR(100) NOT NULL,
    total_price  NUMERIC(10,2) NOT NULL,
    quantity     INTEGER NOT NULL,
    category     VARCHAR(50) NOT NULL,
    CONSTRAINT fk_item_trip
        FOREIGN KEY (trip_id)
        REFERENCES shopping_trips(trip_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_item_store
        FOREIGN KEY (store_id)
        REFERENCES stores(store_id)
        ON DELETE CASCADE
);

-- Indexes
CREATE INDEX idx_shopping_trips_user_date
    ON shopping_trips(user_id, trip_date);

CREATE INDEX idx_purchase_items_store
    ON purchase_items(store_id);

CREATE INDEX idx_store_address_store
    ON store_address(store_id);

CREATE INDEX idx_store_address_address
    ON store_address(address_id);

-- View (daily report by user)
CREATE VIEW vw_daily_user_purchases AS
SELECT
    u.user_id,
    u.first_name,
    u.last_name,
    st.trip_date,
    pi.item_id,
    pi.name       AS item_name,
    pi.quantity,
    pi.total_price,
    pi.category,
    s.store_id,
    s.name        AS store_name
FROM users u
JOIN shopping_trips st
    ON st.user_id = u.user_id
JOIN purchase_items pi
    ON pi.trip_id = st.trip_id
JOIN stores s
    ON s.store_id = pi.store_id;

-- Seed data

-- Users
INSERT INTO users (first_name, last_name) VALUES
('Ali',    'Ahmed'),
('Layla',  'Hassan'),
('Ameera', 'Gaal');

-- Addresses
INSERT INTO addresses (street, city, state, zip) VALUES
('123 Main St',   'Fargo',    'ND', '58102'), -- 1
('45 Oak Ave',    'Fargo',    'ND', '58103'), -- 2
('9 Pine Road',   'Moorhead', 'MN', '56560'); -- 3

-- Stores (now only name)
INSERT INTO stores (name) VALUES
('Target'),      -- 1
('Walmart'),     -- 2
('Aldi Market'); -- 3

-- Link stores to addresses (many-to-many)
INSERT INTO store_address (store_id, address_id) VALUES
(1, 1),
(2, 2),
(3, 3);

-- Shopping trips
INSERT INTO shopping_trips (user_id, trip_date) VALUES
(1, DATE '2025-03-01'), -- 1
(1, DATE '2025-03-05'), -- 2
(2, DATE '2025-03-01'), -- 3
(3, DATE '2025-03-02'); -- 4

-- Purchase items
INSERT INTO purchase_items (trip_id, store_id, name, total_price, quantity, category) VALUES
(1, 1, 'Milk',        3.50, 2, 'Food'),
(1, 1, 'Bread',       2.25, 1, 'Food'),
(1, 1, 'T-Shirt',    12.99, 1, 'Clothing'),
(2, 2, 'Rice (10 lb)', 14.99, 1, 'Food'),
(2, 2, 'Chair',      35.00, 1, 'Furniture'),
(3, 3, 'Apples',      4.75, 3, 'Food'),
(3, 3, 'Yogurt',      5.20, 4, 'Food'),
(4, 1, 'Notebook',    2.99, 2, 'Stationery'),
(4, 1, 'Pillow',     15.50, 1, 'Home');

ALTER TABLE purchase_items
ALTER COLUMN category DROP NOT NULL;

