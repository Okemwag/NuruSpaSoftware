# Nuru

Nuru is a multi-tenant, multi-branch Beauty and Spa SaaS platform built with Kotlin, Spring Boot, PostgreSQL, Redis, RabbitMQ, and Keycloak.

The long-lived product and architecture guardrails live in [AGENTS.md](AGENTS.md). Treat that file as the development contract for future implementation work.

## Prerequisites

- Java 21
- Docker and Docker Compose
- GNU Make

## Local Development

Create a local environment file:

```bash
make setup
```

Start infrastructure only:

```bash
make up
```

Start infrastructure and the app container:

```bash
make up-app
```

Run the app directly from Maven against the Compose services:

```bash
make up
./mvnw spring-boot:run
```

## Service URLs

- App: http://localhost:8080
- Platform status: http://localhost:8080/api/v1/platform/status
- Actuator health: http://localhost:8080/actuator/health
- PostgreSQL: localhost:5432
- Redis: localhost:6379
- RabbitMQ AMQP: localhost:5672
- RabbitMQ UI: http://localhost:15672
- Keycloak: http://localhost:8081

Default local credentials are intentionally simple and must not be used outside development:

- PostgreSQL: `nuru` / `nuru`
- RabbitMQ: `nuru` / `nuru`
- Keycloak admin: `admin` / `admin`

## Common Commands

```bash
make help
make format
make lint
make test
make verify
make docker-config
make docker-build
make down
make destroy
```

## Repository Structure

```text
src/main/kotlin/com/thespa/nuru
src/main/resources/db/migration
docker/app
docker/postgres
.github/workflows
```

The backend should remain a modular monolith with clear package/module boundaries as described in [AGENTS.md](AGENTS.md).
