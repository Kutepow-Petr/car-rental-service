--ищем свободные машины
SELECT * FROM fn_search_cars('Economy');

--бронируем солярис от имени Павла (id = 5)
INSERT INTO reservations (user_id, car_id, start_date, end_date, total_price, status)
VALUES (5, 16, '2026-11-24 10:00', '2026-11-25 10:00', 12400.00, 'pending');

--Павел оплачивает, но денег не хватает
INSERT INTO payments (reservation_id, amount, payment_method)
VALUES (52, 100.00, 'sbp');

--У Павла нашлись деньги, машина автоматически забронирована
INSERT INTO payments (reservation_id, amount, payment_method)
VALUES (52, 12400.00, 'sbp');

-- Кирилл захотел покататься на солярисе, но машина занята
INSERT INTO reservations (user_id, car_id, start_date, end_date, total_price, status)
VALUES (2, 16, '2026-11-24 10:00', '2026-11-25 10:00', 12400.00, 'pending');

-- Павел вернул машину
UPDATE reservations SET status = 'completed' WHERE id = 52;
SELECT * FROM cars WHERE id = 16;

-- Кирилл забронировал, но не вернул
INSERT INTO reservations (user_id, car_id, start_date, end_date, total_price, status)
VALUES (2, 16, '2025-11-24 10:00', '2025-11-25 10:00', 12400.00, 'active');
SELECT * FROM fn_get_overdue_reservations();

-- менеджеры захотели получить продажи за месяц
SELECT * FROM vw_get_month_sales;

-- и заодно статистику по машинам
SELECT * FROM mv_car_rental_summary;