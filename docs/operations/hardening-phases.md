# Hardening Phases

## Phase 1: Repository and Developer Foundation

- Legal and security documents.
- ADRs for architecture decisions.
- README and contributor workflow.
- Makefile targets for local checks.
- Final scaffold validation.

## Phase 2: Automated Quality and Security Gates

- JaCoCo coverage gate.
- Detekt or equivalent Kotlin static analysis.
- SBOM generation.
- Dependency vulnerability scanning.
- Container and filesystem scanning.
- CI workflow refinement.

## Phase 3: Runtime Infrastructure

- Keycloak realm import.
- RabbitMQ topology bootstrap.
- App readiness and liveness hardening.
- Prometheus/Grafana/Loki/Tempo or OpenTelemetry local stack.
- Docker image build and run validation.

## Phase 4: Platform Data Foundation

- Tenant context resolver.
- Request tenant filter.
- Outbox schema and publisher baseline.
- Audit baseline.
- RLS migration strategy.
- Testcontainers integration tests for Postgres, Redis, and RabbitMQ.

