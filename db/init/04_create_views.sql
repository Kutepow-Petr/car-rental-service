BEGIN;
CREATE OR REPLACE VIEW vw_get_month_sales AS
SELECT
    r.id AS reservation_id,
    r.user_id,
    r.car_id,
    r.start_date,
    r.end_date,
    r.total_price,
    COALESCE(SUM(p.amount), 0) AS paid_amount,
    r.status
FROM reservations r
LEFT JOIN payments p
    ON p.reservation_id = r.id
    AND p.paid_at >= date_trunc('month', CURRENT_DATE)
    AND p.paid_at <  date_trunc('month', CURRENT_DATE) + INTERVAL '1 month'
WHERE r.status IN ('active', 'completed')
GROUP BY r.id, r.user_id, r.car_id, r.start_date, r.end_date,
    r.total_price, r.status;

CREATE MATERIALIZED VIEW mv_car_rental_summary AS
SELECT
    c.id AS car_id,
    c.model,
    c.license_plate,
    COUNT(r.id) AS reservations_count,
    COALESCE(SUM(r.total_price), 0) AS total_revenue
FROM cars c
LEFT JOIN reservations r ON r.car_id = c.id
GROUP BY c.id, c.model, c.license_plate;
CREATE UNIQUE INDEX ON mv_car_rental_summary (car_id);

COMMIT;