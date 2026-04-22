# TK Spa Platform Roadmap

This roadmap guides the backend from foundation to the full multi-tenant Beauty & Spa SaaS platform. The order matters: later modules depend on tenant isolation, identity, branch scoping, billing entitlements, auditability, and reliable infrastructure being correct first.

## Product Build Flow

```text
FOUNDATION
   |
   v
[Repo + Infra Baseline]
Docker, Compose, Postgres, Redis, RabbitMQ, Keycloak,
Makefile, CI, security scans, linting, docs, AGENTS.md
   |
   v
[Backend Modular Skeleton]
Spring Boot/Kotlin modular monolith,
domain folders, application/domain/infrastructure/adapter layers
   |
   v
[Platform Core]
Tenant provisioning, domain routing, tenant context,
RLS rules, audit baseline, outbox baseline
   |
   v
[Identity + Access]
OIDC/Keycloak integration, RBAC, branch scopes,
platform admin vs tenant users, MFA-ready model
   |
   v
[Subscription + Entitlements]
Plans, trials, feature gates, branch/staff limits,
downgrades, suspension, billing-only access
```

```text
SELLABLE MVP
   |
   v
[Branch + Staff Basics]
Branches, staff records, roles, branch assignment,
competencies, basic availability
   |
   v
[CRM Basics]
Customers, phone-based dedupe, preferences,
visit history, consent fields
   |
   v
[Booking Engine]
Services, availability, bookings, walk-ins,
state machine, no double-booking controls
   |
   v
[Sales + Payments]
Sale model, payment attempts, M-Pesa abstraction,
cash/card/split payment support, receipts
   |
   v
[Notifications]
Booking confirmations, reminders, payment receipts,
async delivery, retry-safe records
   |
   v
[Audit + Basic Reports]
Sensitive action trail, branch sales, bookings,
staff activity, payment breakdown
```

```text
OPERATIONAL CONTROL
   |
   v
[Cash Drawer]
Open/close drawer, float, expected vs actual cash,
variance approval, end-of-day controls
   |
   v
[Inventory]
Products, branch stock, stock ledger,
service consumables, transfers, stocktakes
   |
   v
[Scheduling + Attendance]
Shifts, leave, blocked time, reassignments,
attendance capture
   |
   v
[Commission + Payroll]
Versioned commission rules, commission runs,
disputes, payroll export
   |
   v
[Reconciliation]
Booking-to-sale, sale-to-payment,
provider-to-ledger, orphan payment handling
```

```text
SCALE + EXTENSIBILITY
   |
   v
[Loyalty + Marketing]
Points ledger, packages, gift cards,
promo codes, campaigns, reactivation flows
   |
   v
[Feature Flags]
Tenant flags, plan-based features,
beta cohorts, kill switches
   |
   v
[Custom Domains + Branding]
Tenant branding, receipt/email templates,
custom domain verification, TLS automation
   |
   v
[Public APIs + Webhooks]
Versioned API, signed webhooks,
delivery logs, retries, tenant secrets
   |
   v
[Advanced Reporting]
Snapshot tables, branch comparisons,
staff KPIs, inventory value, retention metrics
```

```text
ENTERPRISE / END STATE
   |
   v
[Support Tooling]
Support impersonation, tenant diagnostics,
support sessions, full audit visibility
   |
   v
[Offline Branch Resilience]
Local queue, cash sales offline, check-in fallback,
sync conflict handling
   |
   v
[Advanced Security]
Security event monitoring, anomaly detection,
privileged access controls, stronger PII boundaries
   |
   v
[Data Platform]
CDC/events, warehouse, BI dashboards,
forecasting, fraud/shrinkage signals
   |
   v
[Premium Isolation]
Schema-per-tenant option, enterprise exports,
SSO, advanced approvals, dedicated infra patterns
```

## Immediate Execution Path

The next practical implementation path is:

```text
Current Scaffold
   |
   v
Tenant + Platform Core
   |
   v
Identity/RBAC
   |
   v
Subscription/Entitlements
   |
   v
Branch + Staff + CRM
   |
   v
Booking MVP
```

## Phase 1: Foundation

Goal: make the repository mature, repeatable, and safe to develop.

Deliverables:

- Docker and Docker Compose for application dependencies.
- PostgreSQL, Redis, RabbitMQ, and Keycloak local services.
- Maven/Kotlin/Spring Boot backend baseline.
- Makefile for common development commands.
- GitHub Actions for CI, code quality, security, linting, dependency checks, Docker checks, and SBOM generation.
- Repository governance files: license, contribution guide, security policy, code of conduct, ADRs, and agent instructions.
- Baseline package structure for all planned business domains.

Exit criteria:

- `./mvnw -B clean verify` passes.
- `docker compose -f compose.yaml config` passes.
- CI workflow definitions are present.
- Every domain module has consistent layer folders.

## Phase 2: Platform Core

Goal: establish the non-negotiable SaaS foundation.

Deliverables:

- Tenant model and tenant lifecycle states.
- Tenant domain and subdomain resolution.
- Runtime tenant context.
- Branch baseline model.
- PostgreSQL RLS strategy for tenant-scoped records.
- Audit entry baseline.
- Outbox message baseline.
- Support for wildcard subdomain routing assumptions.
- Tenant provisioning service skeleton.

Exit criteria:

- Requests can resolve tenant context from hostname.
- Tenant-scoped database tables include `tenant_id`.
- RLS policy pattern is documented and applied to baseline branch data.
- Audit and outbox tables exist.
- Tenant resolution has unit tests.

## Phase 3: Identity, Access, And Entitlements

Goal: ensure every workflow is tied to correct actors, roles, branch scopes, and plan limits.

Deliverables:

- OIDC/Keycloak integration.
- User and staff account baseline.
- Platform user vs tenant user separation.
- RBAC permissions.
- Branch-scoped role assignments.
- MFA-ready privileged role model.
- Subscription plan model.
- Tenant subscription lifecycle.
- Feature entitlements and usage limits.
- Downgrade validation rules.

Exit criteria:

- Tenant users cannot cross tenant boundaries.
- Branch-scoped users are constrained to assigned branches.
- Entitlement checks can gate features.
- Suspended tenants are restricted without deleting data.

## Phase 4: Sellable MVP

Goal: build enough operational value to sell the product to real beauty and spa businesses.

Deliverables:

- Branch management.
- Staff basics and competencies.
- Service catalog.
- CRM basics and customer dedupe.
- Booking engine with availability and state machine.
- Walk-in support.
- Sale and payment baseline.
- M-Pesa provider abstraction.
- Receipt generation.
- Transactional notifications.
- Basic branch reports.

Exit criteria:

- A tenant can onboard, configure a branch, create staff and services, register customers, book appointments, take payments, and view basic reports.
- Booking conflict prevention exists.
- Payment callbacks are idempotent.
- Critical actions are audited.

## Phase 5: Operational Control

Goal: reduce financial leakage, stock loss, and staff disputes.

Deliverables:

- Cash drawer open/close lifecycle.
- End-of-day reconciliation.
- Inventory product catalog.
- Stock ledger and stock balances.
- Service consumption formulas.
- Inter-branch transfer lifecycle.
- Stocktake workflows.
- Shift and leave management.
- Commission rule versioning.
- Payroll export.
- Commission dispute workflow.

Exit criteria:

- Cash variance is visible and auditable.
- Inventory movement is ledger-backed.
- Commission lines are explainable.
- Completed services can link to payment, stock usage, and commission evidence.

## Phase 6: Scale And Extensibility

Goal: mature the SaaS platform beyond core operations.

Deliverables:

- Loyalty points ledger.
- Packages and gift cards.
- Marketing campaign rules.
- Feature flag administration.
- Tenant branding configuration.
- Custom domain verification flow.
- Public API versioning.
- Signed outbound webhooks.
- Snapshot-based reporting.

Exit criteria:

- Premium features are entitlement-driven.
- Tenant branding is configuration-driven.
- Webhooks are signed, retried, and observable.
- Heavy reports do not overload transactional tables.

## Phase 7: Enterprise And End State

Goal: support larger tenants, stronger governance, advanced analytics, and premium operational models.

Deliverables:

- Support impersonation with approval and full audit.
- Tenant diagnostics tooling.
- Offline branch resilience.
- Sync conflict handling.
- Security event monitoring.
- Fraud and shrinkage signals.
- Data warehouse or lake pipeline.
- Advanced BI dashboards.
- Premium schema-per-tenant option.
- Enterprise SSO.
- Advanced approval workflows.

Exit criteria:

- Enterprise support actions are controlled and auditable.
- Offline branch events sync safely.
- Advanced analytics are separated from OLTP workload.
- Premium isolation can be offered without changing core product behavior.
