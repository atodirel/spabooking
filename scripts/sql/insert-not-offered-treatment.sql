INSERT INTO treatments (id, name, description, duration_minutes, price)
VALUES (gen_random_uuid(), 'Pedicure', 'Not offered by Dev Staff', 45, 60.00)
    RETURNING id;