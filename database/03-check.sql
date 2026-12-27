BEGIN;
DO $$
BEGIN
    IF (SELECT count(*) FROM issued_documents) <> 2 THEN
        RAISE EXCEPTION 'Expected two documents';
    END IF;
    UPDATE education_orders SET posted=false WHERE id=2;
    IF EXISTS (SELECT FROM issued_documents) THEN
        RAISE EXCEPTION 'Draft leaked into register';
    END IF;
    BEGIN
        UPDATE order_items SET enrollment_id=3 WHERE id=1;
        RAISE EXCEPTION 'Foreign group accepted';
    EXCEPTION WHEN foreign_key_violation THEN NULL;
    END;
    BEGIN
        UPDATE enrollments SET student_id=1 WHERE id=2;
        RAISE EXCEPTION 'Duplicate enrollment accepted';
    EXCEPTION WHEN unique_violation THEN NULL;
    END;
    BEGIN
        UPDATE contracts SET amount=-1 WHERE id=1;
        RAISE EXCEPTION 'Negative amount accepted';
    EXCEPTION WHEN check_violation THEN NULL;
    END;
    BEGIN
        DELETE FROM programs WHERE id=1;
        RAISE EXCEPTION 'Program in use deleted';
    EXCEPTION WHEN foreign_key_violation THEN NULL;
    END;
END $$;
ROLLBACK;
SELECT registration_number, full_name, code
FROM issued_documents d JOIN enrollments e ON d.enrollment_id=e.id
JOIN students s ON s.id=e.student_id JOIN study_groups g ON g.id=e.group_id
ORDER BY registration_number;
