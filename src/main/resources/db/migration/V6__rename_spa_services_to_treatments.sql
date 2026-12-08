ALTER TABLE spa_services RENAME TO treatments;
ALTER TABLE staff_services RENAME TO staff_treatments;
ALTER TABLE staff_treatments RENAME COLUMN service_id TO treatment_id;
ALTER TABLE appointments RENAME COLUMN service_id TO treatment_id;

-- treatments: primary key and checks
ALTER TABLE treatments RENAME CONSTRAINT spa_services_pkey TO treatments_pkey;
ALTER TABLE treatments RENAME CONSTRAINT spa_services_duration_minutes_check TO treatments_duration_minutes_check;
ALTER TABLE treatments RENAME CONSTRAINT spa_services_price_check TO treatments_price_check;

-- staff_treatments: primary key, foreign keys, index
ALTER TABLE staff_treatments RENAME CONSTRAINT staff_services_pkey TO staff_treatments_pkey;
ALTER TABLE staff_treatments RENAME CONSTRAINT staff_services_staff_id_fkey TO staff_treatments_staff_id_fkey;
ALTER TABLE staff_treatments RENAME CONSTRAINT staff_services_service_id_fkey TO staff_treatments_treatment_id_fkey;
ALTER INDEX idx_staff_services_service_id RENAME TO idx_staff_treatments_treatment_id;

-- appointments: foreign key to treatments
ALTER TABLE appointments RENAME CONSTRAINT appointments_service_id_fkey TO appointments_treatment_id_fkey;