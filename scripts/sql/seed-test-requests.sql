-- Inserts 10,000 test client requests for query performance checks (EXPLAIN ANALYZE).
-- Status distribution: about 90% CLOSED, 5% RESOLVED, 3% IN_PROGRESS, 2% OPEN.
-- Priority: random.
--
-- Requires the dev users: start the app once with the "dev" profile first
--   ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
--
-- Run from the project root:
--   docker exec -i spabooking-postgres-1 psql -U spabooking -d spabooking < scripts/sql/seed-test-requests.sql
--
-- Remove the test data:
--   DELETE FROM client requests WHERE title LIKE 'Test client request %';

INSERT INTO client requests (id, title, description, status, priority, created_by)
SELECT
    gen_random_uuid(),
    'Test client request ' || n,
    'Generated for EXPLAIN tests',
    CASE
        WHEN n % 50 = 0 THEN 'OPEN'
        WHEN n % 20 = 0 THEN 'IN_PROGRESS'
        WHEN n % 10 = 0 THEN 'RESOLVED'
        ELSE 'CLOSED'
        END,
    (ARRAY['LOW', 'MEDIUM', 'HIGH', 'URGENT'])[1 + floor(random() * 4)::int],
    (SELECT id FROM users WHERE email = 'client@spasalon.local')
FROM generate_series(1, 10000) AS n;

ANALYZE client requestas;