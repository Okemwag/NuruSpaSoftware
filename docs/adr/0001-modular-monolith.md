# ADR 0001: Modular Monolith First

## Status

Accepted.

## Context

The platform is a multi-tenant, multi-branch SaaS backend for beauty and spa businesses. The main complexity is business correctness: tenant isolation, booking concurrency, payments, cash control, inventory ledgers, payroll explainability, auditability, and subscription governance.

Starting with distributed services would add operational and transactional complexity before the domain model has stabilized.

## Decision

Build the backend as a Kotlin/Spring Boot modular monolith with explicit package/module boundaries under `com.tkspa.platform`.

Modules communicate through application services, stable contracts, and domain events. Direct table-reaching across module boundaries is not allowed unless explicitly documented.

## Consequences

- One deployable backend early on.
- Easier local development and end-to-end testing.
- Stronger transactional consistency for booking, payments, stock, and audit flows.
- Future extraction remains possible when there is a concrete scale, isolation, or team boundary reason.

