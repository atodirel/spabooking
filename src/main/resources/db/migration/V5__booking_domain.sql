ALTER TABLE users
    ADD phone VARCHAR(30);

CREATE TABLE spa_services
(
    id               UUID PRIMARY KEY,
    name             VARCHAR(255)   NOT NULL,
    description      TEXT,
    duration_minutes INTEGER        NOT NULL CHECK (duration_minutes > 0),
    price            DECIMAL(10, 2) NOT NULL CHECK (price >= 0),
    active           BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE TABLE staff_services
(
    staff_id   UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    service_id UUID NOT NULL REFERENCES spa_services (id) ON DELETE CASCADE,
    PRIMARY KEY (staff_id, service_id)
);

-- day_of_week: ISO numbering, 1 = Monday ... 7 = Sunday (same as java.time.DayOfWeek)
CREATE TABLE staff_working_hours
(
    id          UUID PRIMARY KEY,
    staff_id    UUID     NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    day_of_week SMALLINT NOT NULL CHECK (day_of_week BETWEEN 1 AND 7),
    start_time  TIME     NOT NULL,
    end_time    TIME     NOT NULL,
    CHECK (start_time < end_time)
);

CREATE TABLE appointments
(
    id         UUID PRIMARY KEY,
    client_id  UUID           NOT NULL REFERENCES users (id),
    staff_id   UUID           NOT NULL REFERENCES users (id),
    service_id UUID           NOT NULL REFERENCES spa_services (id),
    starts_at  TIMESTAMPTZ    NOT NULL,
    ends_at    TIMESTAMPTZ    NOT NULL,
    status     VARCHAR(50)    NOT NULL CHECK (status IN ('BOOKED', 'CANCELLED', 'COMPLETED', 'NO_SHOW')),
    price      DECIMAL(10, 2) NOT NULL CHECK (price >= 0),
    notes      TEXT,
    version    INTEGER        NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CHECK (starts_at < ends_at),
    CHECK ( client_id <> staff_id )
);

CREATE INDEX idx_appointments_staff_id_starts_at ON appointments (staff_id, starts_at);
CREATE INDEX idx_appointments_client_id_starts_at ON appointments (client_id, starts_at);
CREATE INDEX idx_staff_working_hours_staff_id_day_of_week ON staff_working_hours (staff_id, day_of_week);
CREATE INDEX idx_staff_services_service_id ON staff_services (service_id);