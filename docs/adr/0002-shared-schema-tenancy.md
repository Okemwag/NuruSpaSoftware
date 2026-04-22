# ADR 0002: Shared Database and Shared Schema for Early Tenancy

## Status

Accepted.

## Context

The platform must support many tenant businesses while remaining operable by a small team. Early architecture needs strong isolation without the cost and migration burden of database-per-tenant.

## Decision

Use a shared PostgreSQL database and shared schema for the initial SaaS platform.

Tenant-scoped tables must include `tenant_id`. Branch-scoped tables must include `branch_id`. Application-layer tenant context, repository guardrails, and PostgreSQL Row-Level Security are required for production-grade tenant isolation.

## Consequences

- Lower operational cost and simpler migrations.
- Platform-level reporting is easier.
- Cross-tenant leakage tests and RLS discipline are mandatory.
- Premium schema-per-tenant isolation can be introduced later for enterprise tenants.

