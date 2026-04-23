# Local Development

## Prerequisites

- Java 21
- Docker and Docker Compose
- GNU Make

## First Run

```bash
make setup
make up
./mvnw spring-boot:run
```

## Useful URLs

- App: http://localhost:8080
- Platform status: http://localhost:8080/api/v1/platform/status
- Health: http://localhost:8080/actuator/health
- PostgreSQL: localhost:5438
- Redis: localhost:6380
- RabbitMQ UI: http://localhost:15672
- Keycloak: http://localhost:8081
- Prometheus: http://localhost:9090
- Grafana: http://localhost:3000

## Local Credentials

Local defaults are intentionally simple and must not be reused outside development.

- PostgreSQL: `nuru` / `nuru`
- RabbitMQ: `nuru` / `nuru`
- Keycloak admin: `admin` / `admin`
- Keycloak realm: `tkspa`
- Keycloak local users: `owner@tkspa.local` / `password`, `admin@tkspa.local` / `password`
- Grafana: `admin` / `admin`

## Validation

```bash
make format
make verify
make docker-config
```
