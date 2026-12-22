![CI](https://github.com/atodirel/spabooking/actions/workflows/ci.yml/badge.svg)

# SpaBooking

A booking backend for a spa salon, built with Spring Boot. Clients log in, book treatments with staff members who offer them, and see their own appointments. Staff see their schedule. The system enforces working hours and prevents double bookings, even when two clients book the same slot at the same moment.

> **Status:** work in progress. Built as a learning and portfolio project.

## Tech stack

- Java 25, Spring Boot 4.1
- Spring Security with JWT (OAuth2 resource server), BCrypt passwords
- PostgreSQL 17, Spring Data JPA, Hibernate, Flyway
- JUnit 5, AssertJ, MockMvc, Testcontainers
- Docker Compose for local development, GitHub Actions for CI

## Features

- **Login with JWT:** `POST /api/auth/login` returns a signed token; every other endpoint requires `Authorization: Bearer <token>`.
- **Roles:** `CLIENT`, `STAFF` and `ADMIN`. Only clients can book, and always as themselves: the client is taken from the token, never from the request body.
- **Booking rules:** the staff member must offer the treatment, the appointment must fit their working hours (in the salon's time zone), and must not overlap another appointment.
- **Access to appointments:** an appointment is visible only to its client and its staff member. Anyone else gets `404`, the same as for an unknown ID, so the API doesn't reveal which appointments exist.
- **My appointments:** a paginated list of the logged-in client's appointments, or the staff member's schedule.
- **Client requests:** create, read, update, delete, filter by status and priority, with status transitions enforced in the domain model.
- **Consistent errors:** every error is a `ProblemDetail` (RFC 9457) with the right status code: `400`, `401`, `403`, `404`, `409`.

## Design decisions

- **Double booking is prevented in two layers.** The service checks for overlapping appointments, and a PostgreSQL exclusion constraint (`btree_gist`, `tstzrange`) guarantees it in the database, which also covers concurrent requests. A concurrency test books the same slot from two threads at once; exactly one succeeds. Constraint violations (`23P01`) and deadlocks between the two inserts (`40P01`) become `409 Conflict`.
- **Time zones:** appointments are stored as `TIMESTAMPTZ` (`Instant`); working hours are a day of the week plus `TIME` values, compared in the salon's configured time zone.
- **Price snapshot:** an appointment stores its own price and end time, so later changes to a treatment don't rewrite past bookings.
- **Optimistic locking:** `@Version` on appointments prevents lost updates.
- **No N+1 queries:** the appointment list loads client, staff and treatment in one query with `@EntityGraph` (measured: 7 queries down to 3).
- **Schema changes only through Flyway:** Hibernate only validates (`ddl-auto: validate`); applied migrations are never edited.

## Running locally

**Requirements:** Java 25 and Docker.

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Spring Boot starts PostgreSQL from `compose.yaml`, Flyway creates the schema, and the `dev` profile adds test data. The API runs on **http://localhost:8081**.

### Run everything in Docker

Only Docker is needed, no local Java:

```bash
docker compose --profile app up --build
```

This builds the application image and starts it with PostgreSQL. The API runs on http://localhost:8081, with the same dev users.

### Dev users

Created by the `dev` profile only. These are local test credentials, not real ones.

| Email | Password | Role |
| --- | --- | --- |
| `client@spasalon.local` | `testPassword` | CLIENT |
| `client2@spasalon.local` | `testClientPassword` | CLIENT |
| `staff@spasalon.local` | `testStaffPassword` | STAFF |

### Try it

```bash
# 1. Log in and copy the token from the response
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "client@spasalon.local", "password": "testPassword"}'

# 2. List your appointments
curl http://localhost:8081/api/appointments \
  -H "Authorization: Bearer <token>"
```

More requests, including bookings and error cases, are in `appointments.http`, `auth.http` and `requests.http` (IntelliJ HTTP client).

The database is available on `localhost:5433` (database, user and password: `spabooking`, local development only).

### Configuration

| Property | Default | Notes |
| --- | --- | --- |
| `JWT_SECRET` | a dev-only value | Set a real secret (32+ bytes) through the environment outside local development. |
| `jwt.expiration` | `1h` | Token lifetime. |
| `salon.time-zone` | `Europe/Chisinau` | Used for working hours. |

## API overview

| Method | Path | Access |
| --- | --- | --- |
| `POST` | `/api/auth/login` | public |
| `POST` | `/api/appointments` | clients |
| `GET` | `/api/appointments` | logged in: own appointments or staff schedule |
| `GET` | `/api/appointments/{id}` | the appointment's client or staff member |
| `POST` | `/api/client-requests` | logged in |
| `GET` | `/api/client-requests` | logged in; filters: `status`, `priority` |
| `GET`, `PATCH`, `DELETE` | `/api/client-requests/{id}` | logged in |
| `PATCH` | `/api/client-requests/{id}/status` | logged in |

## Running tests

```bash
./mvnw verify
```

Tests run against a real PostgreSQL started by Testcontainers, so Docker must be running. They cover the booking rules, concurrent bookings, and the security rules (`401`, `403`, `404`) through MockMvc. GitHub Actions runs them on every pull request and on every push to `main`.

## Roadmap

- [x] PostgreSQL with Docker Compose, schema with Flyway
- [x] Client requests API with pagination, filtering and status transitions
- [x] Consistent error responses with `ProblemDetail`
- [x] Booking domain: treatments, staff, working hours, appointments
- [x] Double-booking prevention with an exclusion constraint, tested under concurrency
- [x] Authentication with JWT, roles and access rules
- [x] CI with GitHub Actions
- [ ] Access rules for client requests (author, staff and admin)
- [ ] Docker image of the application
- [ ] Appointment reminders with Kafka
- [ ] Planned: an AI receptionist (Spring AI) that answers client messages and suggests free time slots
