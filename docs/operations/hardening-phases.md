# Hardening Phases

## Phase 1: Repository and Developer Foundation

- Legal and security documents.
- ADRs for architecture decisions.
- README and contributor workflow.
- Makefile targets for local checks.
- Final scaffold validation.

## Phase 2: Automated Quality and Security Gates

- JaCoCo coverage gate: configured in Maven `verify`.
- Ktlint formatting gate: configured through Spotless.
- SBOM generation: configured through CycloneDX Maven plugin.
- Dependency vulnerability scanning: available through OWASP Dependency Check.
- Container and filesystem scanning: configured through Trivy in GitHub Actions.
- CI workflow refinement: build, quality, and security workflows are separated.

## Phase 3: Runtime Infrastructure

- Keycloak realm import: configured for local development.
- RabbitMQ topology bootstrap: configured for event, audit, notification, and dead-letter queues.
- App readiness and liveness hardening: actuator health groups configured.
- Prometheus/Grafana local stack: configured in Docker Compose.
- Docker image build and run validation.

## Phase 4: Platform Data Foundation

- Tenant context resolver: initial host/subdomain parser configured.
- Request tenant filter: initial request-scoped tenant context configured.
- Outbox schema and publisher baseline: outbox schema configured; publisher implementation remains pending.
- Audit baseline: audit table configured.
- RLS migration strategy: initial tenant-scoped branch policy configured.
- Testcontainers integration tests for Postgres, Redis, and RabbitMQ.
