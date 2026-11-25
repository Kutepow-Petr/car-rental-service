BEGIN;

DELETE FROM audit_logs;
TRUNCATE TABLE audit_logs RESTART IDENTITY CASCADE;

DELETE FROM payments;
TRUNCATE TABLE payments RESTART IDENTITY CASCADE;

DELETE FROM reservations;
TRUNCATE TABLE reservations RESTART IDENTITY CASCADE;

DELETE FROM cars;
TRUNCATE TABLE cars RESTART IDENTITY CASCADE;

DELETE FROM users;
TRUNCATE TABLE users RESTART IDENTITY CASCADE;

DELETE FROM categories;
TRUNCATE TABLE categories RESTART IDENTITY CASCADE;

DELETE FROM manufacturers;
TRUNCATE TABLE manufacturers RESTART IDENTITY CASCADE;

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

COMMIT;