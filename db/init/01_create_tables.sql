BEGIN;

CREATE TABLE manufacturers (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    country VARCHAR(100) NOT NULL
);

CREATE TABLE categories (
    id SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description TEXT
);

CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(12) NOT NULL UNIQUE
        CHECK (phone ~ '^(\+7|8)\d{10}$'),
    driver_license VARCHAR(30) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL
        DEFAULT 'client' CHECK (role IN ('client', 'admin'))
);

INSERT INTO users (first_name,
    last_name,
    email,
    phone,
    driver_license,
    password_hash,
    role
) VALUES (
    'administrator',
    'administrator',
    'admin@mymail.com',
    '+77777777777',
    '7777 777777',
    '$2a$10$ipna4jv0Ez3B/HeIlI97quKrQTj/tknKn6jpiOg9uxEatyiKbuX46',
    'admin'
);

CREATE TABLE cars (
    id SERIAL PRIMARY KEY,
    manufacturer_id INT NOT NULL
        REFERENCES manufacturers(id) ON DELETE RESTRICT,
    category_id INT NOT NULL
        REFERENCES categories(id) ON DELETE RESTRICT,
    model VARCHAR(100) NOT NULL,
    year INT NOT NULL
        CHECK (year >= 1900 AND year <= EXTRACT(YEAR FROM CURRENT_DATE)::int),
    license_plate VARCHAR(9) NOT NULL UNIQUE
        CHECK (license_plate ~ '^[АВЕКМНОРСТУХ]{1}\d{3}[АВЕКМНОРСТУХ]{2}\d{2,3}$'),
    daily_rate NUMERIC(8, 2) NOT NULL
        CHECK (daily_rate > 0),
    deposit_amount NUMERIC(8, 2) NOT NULL
        CHECK (deposit_amount >= 0),
    status VARCHAR(20) NOT NULL DEFAULT 'available'
        CHECK (status IN ('available', 'rented', 'maintenance'))
);

CREATE TABLE reservations (
    id SERIAL PRIMARY KEY,
    user_id INT NOT NULL
        REFERENCES users(id) ON DELETE RESTRICT,
    car_id INT NOT NULL
        REFERENCES cars(id) ON DELETE RESTRICT,
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    total_price NUMERIC(10, 2) NOT NULL
        CHECK (total_price >= 0),
    status VARCHAR(20) NOT NULL DEFAULT 'pending'
        CHECK (status IN ('pending', 'active', 'completed', 'cancelled')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
        CHECK (end_date > start_date)
);

CREATE TABLE payments (
    id SERIAL PRIMARY KEY,
    reservation_id INT NOT NULL
        REFERENCES reservations(id) ON DELETE RESTRICT,
    amount NUMERIC(10, 2) NOT NULL
        CHECK (amount > 0),
    payment_method VARCHAR(30) NOT NULL
        CHECK (payment_method IN ('card', 'sbp', 'cash')),
    paid_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE audit_logs (
    id SERIAL PRIMARY KEY,
    table_name VARCHAR(50) NOT NULL,
    record_id INT NOT NULL,
    action VARCHAR(10) NOT NULL
        CHECK (action IN ('INSERT', 'UPDATE', 'DELETE')),
    old_data JSONB,
    new_data JSONB
);

COMMIT;