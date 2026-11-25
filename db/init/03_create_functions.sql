BEGIN;

CREATE OR REPLACE FUNCTION fn_search_cars(
    p_category_name VARCHAR(50) DEFAULT NULL,
    p_manufacturer_name VARCHAR(100) DEFAULT NULL,
    p_country_name VARCHAR(100) DEFAULT NULL,
    p_model VARCHAR(100) DEFAULT NULL,
    p_max_daily_rate NUMERIC(8, 2) DEFAULT NULL
) RETURNS TABLE (
    car_id INT,
    category_name VARCHAR(50),
    manufacturer_name VARCHAR(100),
    country VARCHAR(100),
    model VARCHAR(100),
    year INT,
    daily_rate NUMERIC(10, 2),
    deposit_amount NUMERIC(10, 2)
) LANGUAGE plpgsql
AS $$
BEGIN
    RETURN QUERY
    SELECT
        c.id,
        cat.name,
        m.name,
        m.country,
        c.model,
        c.year,
        c.daily_rate,
        c.deposit_amount
    FROM cars c
    JOIN categories cat ON c.category_id = cat.id
    JOIN manufacturers m ON c.manufacturer_id = m.id
    WHERE c.status = 'available'
        AND (p_category_name IS NULL OR cat.name ILIKE '%' || p_category_name || '%')
        AND (p_manufacturer_name IS NULL OR m.name ILIKE '%' || p_manufacturer_name || '%')
        AND (p_country_name IS NULL OR m.country ILIKE '%' || p_country_name || '%')
        AND (p_model IS NULL OR c.model ILIKE '%' || p_model || '%')
        AND (p_max_daily_rate IS NULL OR c.daily_rate <= p_max_daily_rate);
END;
$$;

CREATE OR REPLACE FUNCTION fn_get_reservations_by_user_id_and_status(
    p_user_id INT DEFAULT NULL,
    p_status VARCHAR(20) DEFAULT NULL
) RETURNS TABLE (
    reservation_id INT,
    car_id INT,
    model VARCHAR(100),
    license_plate VARCHAR(20),
    start_date TIMESTAMP,
    end_date TIMESTAMP,
    total_price NUMERIC(10, 2),
    status VARCHAR(20),
    created_at TIMESTAMP
) LANGUAGE plpgsql
AS $$
BEGIN
    RETURN QUERY
    SELECT
        r.id,
        c.id,
        c.model,
        c.license_plate,
        r.start_date,
        r.end_date,
        r.total_price,
        r.status,
        r.created_at
    FROM reservations r
    JOIN cars c ON r.car_id = c.id
    WHERE (p_user_id IS NULL OR r.user_id = p_user_id)
        AND (p_status IS NULL OR r.status = p_status)
    ORDER BY r.created_at DESC;
END;
$$;

CREATE OR REPLACE FUNCTION fn_get_overdue_reservations()
RETURNS TABLE (
    id INT,
    user_id INT,
    car_id INT,
    start_date TIMESTAMP,
    end_date TIMESTAMP,
    overdue TEXT,
    total_price NUMERIC(10, 2),
    status VARCHAR(20),
    created_at TIMESTAMP
) LANGUAGE plpgsql
AS $$
BEGIN
    RETURN QUERY
    SELECT
        r.id,
        r.user_id,
        r.car_id,
        r.start_date,
        r.end_date,
        (CURRENT_TIMESTAMP - r.end_date)::TEXT,
        r.total_price,
        r.status,
        r.created_at
    FROM reservations r
    WHERE r.end_date < CURRENT_TIMESTAMP
      AND r.status = 'active'
    ORDER BY r.end_date ASC;
END;
$$;

CREATE OR REPLACE FUNCTION fn_cancel_expired_reservations()
RETURNS INTEGER AS $$
DECLARE
    updated_count INTEGER;
BEGIN
    UPDATE reservations
    SET status = 'cancelled'
    WHERE end_date < CURRENT_TIMESTAMP AND status = 'pending';
    GET DIAGNOSTICS updated_count = ROW_COUNT;
    RETURN updated_count;
END;
$$ LANGUAGE plpgsql;

COMMIT;