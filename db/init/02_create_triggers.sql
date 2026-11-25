BEGIN;

CREATE OR REPLACE FUNCTION fn_audit_log()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        INSERT INTO audit_logs (table_name, record_id, action, new_data)
        VALUES (TG_TABLE_NAME, NEW.id, 'INSERT', to_jsonb(NEW));
        RETURN NEW;
    ELSIF TG_OP = 'UPDATE' THEN
        INSERT INTO audit_logs (table_name, record_id, action, old_data, new_data)
        VALUES (TG_TABLE_NAME, NEW.id, 'UPDATE', to_jsonb(OLD), to_jsonb(NEW));
        RETURN NEW;
    ELSIF TG_OP = 'DELETE' THEN
        INSERT INTO audit_logs (table_name, record_id, action, old_data)
        VALUES (TG_TABLE_NAME, OLD.id, 'DELETE', to_jsonb(OLD));
        RETURN OLD;
    END IF;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_audit_reservations
AFTER INSERT OR UPDATE OR DELETE ON reservations
FOR EACH ROW
EXECUTE FUNCTION fn_audit_log();

CREATE OR REPLACE FUNCTION fn_activate_reservation_on_payment()
RETURNS TRIGGER AS $$
DECLARE
    v_total NUMERIC(10,2);
BEGIN
    SELECT total_price INTO v_total
    FROM reservations
    WHERE id = NEW.reservation_id;
    IF NEW.amount <> v_total THEN
        RAISE EXCEPTION
            'Сумма платежа (%) не совпадает с total_price брони (%)',
            NEW.amount, v_total;
    END IF;
    UPDATE reservations
    SET status = 'active'
    WHERE id = NEW.reservation_id;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_payment
BEFORE INSERT ON payments
FOR EACH ROW
EXECUTE FUNCTION fn_activate_reservation_on_payment();

CREATE OR REPLACE FUNCTION fn_sync_car_status()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.status = 'active'
        AND (TG_OP = 'INSERT' OR OLD.status IS DISTINCT FROM 'active') THEN
            UPDATE cars
            SET status = 'rented'
            WHERE id = NEW.car_id;
    ELSIF NEW.status IN ('completed', 'cancelled') AND OLD.status = 'active' THEN
        UPDATE cars
        SET status = 'available'
        WHERE id = NEW.car_id;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_reservation_car_status
AFTER INSERT OR UPDATE OF status ON reservations
FOR EACH ROW
EXECUTE FUNCTION fn_sync_car_status();

CREATE OR REPLACE FUNCTION fn_prevent_double_booking()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.status IN ('pending', 'active') THEN
        IF EXISTS (
            SELECT 1
            FROM reservations
            WHERE car_id = NEW.car_id
              AND id IS DISTINCT FROM NEW.id
              AND status IN ('pending', 'active')
              AND (NEW.start_date, NEW.end_date) OVERLAPS (start_date, end_date)
        ) THEN
            RAISE EXCEPTION 'Автомобиль (ID: %) уже забронирован на выбранный период', NEW.car_id;
        END IF;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_check_reservation_overlap
BEFORE INSERT OR UPDATE OF car_id, start_date, end_date, status ON reservations
FOR EACH ROW
EXECUTE FUNCTION fn_prevent_double_booking();

COMMIT;