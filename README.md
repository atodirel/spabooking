![CI](https://github.com/atodirel/spabooking/actions/workflows/ci.yml/badge.svg)

# SpaBooking AI

A booking backend for a spa salon, built with Spring Boot. Clients book treatments with available staff, the system prevents double bookings, and an AI receptionist answers client messages in Romanian, Russian and English, suggesting free time slots.

> **Status:** work in progress. Built as a learning and portfolio project.

## Tech stack

- Java 25, Spring Boot 4
- PostgreSQL 17, Flyway, Spring Data JPA
- Docker Compose for local development
- JUnit 5 and Testcontainers

## Roadmap

- [x] Project setup with PostgreSQL via Docker Compose
- [x] Database schema with Flyway migrations
- [x] REST API for requests: create, read, update (PATCH), delete
- [x] Pagination, sorting and filtering by status and priority
- [x] Consistent error responses with `ProblemDetail` (RFC 9457)
- [x] Requests status transitions enforced in the domain model (invalid → 409)
- [x] Index usage measured with `EXPLAIN ANALYZE` on 10,000 rows (`scripts/sql`)
- [ ] REST API for comments
- [ ] Authentication with JWT and roles
- [ ] Asynchronous processing with Kafka
- [ ] CI pipeline with GitHub Actions
- [ ] AI features with Spring AI and RAG (pgvector)

## Running locally

**Requirements:** Java 25 and Docker.

```bash
./mvnw spring-boot:run
```

Spring Boot starts the PostgreSQL container from `compose.yaml` automatically, and Flyway creates the schema on startup.

Health check: http://localhost:8080/actuator/health

The database is available on `localhost:5433` (database, user and password: `spabooking`). These are local development credentials only.

Test data for performance checks: scripts/sql/seed-test-requests.sql

## Running tests

```bash
./mvnw test
```

Integration tests run against a real PostgreSQL instance started by Testcontainers, so Docker must be running.

## Database migrations

Migrations live in `src/main/resources/db/migration` and are applied automatically by Flyway at startup. Applied migrations are never edited; every schema change is a new versioned file.
