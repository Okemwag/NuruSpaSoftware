# AGENTS.md

This repository is for a critical multi-tenant, multi-branch Beauty Parlor and Spa SaaS platform. Treat this file as the development contract for all future work in this codebase.

The product is not just a booking app. It is a sellable B2B SaaS operating system for salons, beauty parlors, spas, and wellness chains, starting with Kenya and designed for later expansion to the United States and other markets.

## Current Stack Direction

- Backend: Kotlin + Spring Boot.
- Architecture style: modular monolith first, with hard internal module boundaries.
- Database: PostgreSQL.
- Cache/session/fast reads: Redis.
- Messaging: RabbitMQ initially is acceptable; Kafka is an option when event replay and analytics backbone become necessary.
- Events: Spring Modulith/domain events with an outbox pattern for reliable async side effects.
- Migrations: Flyway.
- Auth: OIDC/OAuth2 compatible authentication. Prefer Keycloak or a managed OIDC provider over hand-rolled auth.
- Frontend direction: React admin/staff portal and customer booking web. Native mobile comes later only where justified.
- Runtime direction: Docker first, Kubernetes later when operationally justified.

## Product Vision

Build an operating system for beauty and wellness businesses that lets each tenant run bookings, walk-ins, CRM, payments, staff, payroll support, inventory, loyalty, notifications, analytics, subscription access, and branch operations in one secure platform.

Core value proposition:

> Run your entire beauty or spa business from bookings to payments, stock, staff, and reporting on one platform, across all branches, in real time.

The platform must support:

- Many independent businesses on one platform.
- One tenant equals one business client.
- One tenant can have many branches.
- Tenant-branded subdomain access such as `glowspa.tkspa.com`.
- Premium custom domains such as `app.glowspa.co.ke`.
- Branch switching inside the tenant app by default.
- Country-aware integrations, especially M-Pesa for Kenya.

Per-branch subdomains are not the default. Use one tenant subdomain with branches inside the tenant unless a franchise model explicitly requires different routing.

## Non-Negotiable Engineering Principles

- Tenant isolation: no tenant may ever see another tenant's data.
- Booking correctness: no hidden double-booking under concurrency.
- Payment correctness: no silent loss of money, duplicate charge, orphan payment, or incorrect ledger state.
- Auditability: every sensitive action must be traceable.
- Configurability: business rules must be configurable per tenant where operationally expected.
- Graceful degradation: SMS, analytics, or notification failures must not break booking or payment flows.
- SaaS operability: platform admins must be able to onboard, suspend, upgrade, observe, support, and offboard tenants centrally.
- Historical integrity: old bookings, prices, payments, inventory movements, commissions, and rules must not be silently recalculated using current configuration.
- Ledger discipline: money, stock, loyalty points, gift cards, customer credit, and audit trails must be ledger/event based.
- Idempotency: external callbacks, retries, outbox consumers, notifications, payments, refunds, and webhooks must be retry-safe.

## Product Layers

Use these product layers when deciding module boundaries and priorities:

- Platform layer: tenant provisioning, subdomains, custom domains, subscription billing, auth, authorization, audit logging, feature flags, observability, support tooling.
- Business operations layer: bookings, walk-ins, CRM, payments, inventory, staff, payroll, loyalty, notifications.
- Branch operations layer: calendars, rooms/resources, local stock, staff shifts, cash drawers, branch reports.
- Customer engagement layer: online booking, reminders, loyalty, gift cards, promos, review capture, rebooking.
- Intelligence layer: analytics, forecasts, churn prediction, fraud/shrinkage signals, operational alerts.

## Core Hierarchy

The core business hierarchy is:

- Platform
- Tenant: one business client
- Branch: one physical operating location inside a tenant
- Staff member
- Inventory location
- Cash drawer/POS session
- Customer
- Service catalogue
- Pricing rules
- Promotions
- Subscription

Within a tenant, customer profile and visit history should be shared across branches subject to authorization rules.

## Required Modules

Organize backend code as a modular monolith with explicit domain boundaries. Modules should communicate through application services, domain events, or stable contracts, not direct table reaching.

Required modules:

- `platform`: tenant provisioning, tenant status, domain mapping, plan limits, feature entitlements, branding, support actions.
- `tenant`: tenant settings, branches, tenant lifecycle, tenant-scoped configuration.
- `identity`: users, roles, permissions, branch scopes, auth events, sessions, MFA rules.
- `subscription`: SaaS plans, tenant subscriptions, subscription invoices, billing cycles, usage meters, plan changes, dunning.
- `booking`: appointment lifecycle, slot calculation, resource reservations, deposit policies, state transitions, cancellation and reschedule rules.
- `crm`: customer profiles, preferences, visit history, segments, consent, customer balances.
- `sales` or `billing`: sales, sale lines, service/product charges, taxes, discounts, tips, receipts.
- `payments`: M-Pesa, card, cash, split payment, provider callbacks, attempts, refunds, reversals, reconciliation.
- `cash`: cash drawers, opening floats, cash entries, shift handover, closure, variance approval.
- `inventory`: products, batches, stock ledger, balances, purchase orders, transfers, stocktakes, wastage, expiry.
- `staff`: staff records, competencies, assignments, shifts, leave, attendance.
- `payroll`: commission rules, commission runs, rule versioning, payroll exports, disputes, adjustments.
- `loyalty`: points, campaigns, promo codes, gift cards, packages.
- `notifications`: requests, templates, channel routing, delivery attempts, reminders, fallback, idempotent sends.
- `reporting`: operational reports, KPI snapshots, aggregation jobs, analytics exports.
- `audit`: immutable audit entries, security events, compliance exports.
- `integrations`: provider interfaces for M-Pesa, SMS, WhatsApp, email, card payments, calendar, accounting/export.
- `featureflags`: global, tenant, branch, cohort, entitlement, and kill-switch flags.

Each module should have application, domain, infrastructure, and adapter/API layers where useful. Do not add abstractions for their own sake, but preserve boundaries from the start.

## Tenant Provisioning and Domain Routing

Primary domain model:

- `tkspa.com`: marketing site.
- `app.tkspa.com`: generic platform login.
- `api.tkspa.com`: API.
- `{tenant}.tkspa.com`: tenant entry.

Use wildcard DNS:

- `*.tkspa.com` routes to the application load balancer or ingress.

Do not manually create DNS records per tenant for platform subdomains.

Tenant signup flow:

1. Business details submitted.
2. Requested subdomain slug validated.
3. Reserved-word and uniqueness checks performed.
4. Tenant created.
5. Default branch created.
6. Owner account created.
7. Starter settings seeded.
8. Trial or paid subscription attached.
9. Branding defaults initialized.
10. Tenant immediately reachable at `{slug}.tkspa.com`.

Reserved subdomains include:

- `www`
- `api`
- `app`
- `admin`
- `mail`
- `support`
- `docs`
- `status`
- `help`

Runtime tenant resolution:

1. Inspect `Host`.
2. Detect platform host, tenant subdomain, or custom domain.
3. Resolve against tenant domain mapping.
4. Attach tenant context.
5. Continue to auth, authorization, and business logic.

If a tenant domain does not exist, is suspended, is pending verification, or is archived, return an appropriate state page and do not leak tenant data.

Custom domains are premium. Required states:

- `pending_verification`
- `verified`
- `active`
- `suspended`
- `archived`

Custom domain flow:

1. Tenant submits desired domain.
2. Platform issues verification instructions/token.
3. Tenant updates DNS.
4. Platform verifies ownership.
5. TLS certificate is provisioned.
6. Domain maps to tenant.
7. Routing resolves by full host.

## Tenant Isolation Strategy

Default early architecture:

- Shared PostgreSQL database.
- Shared schema.
- Mandatory `tenant_id` on all tenant-scoped records.
- `branch_id` on branch-scoped records.
- PostgreSQL Row-Level Security where practical.
- Application-layer tenant context.
- Repository/data access guardrails.
- Automated cross-tenant leakage tests.

Isolation must exist at every layer:

- Edge/domain routing layer.
- Auth/session/JWT membership layer.
- Application command/query layer.
- Data access layer.
- Database RLS/policy layer.
- Test layer.

Never rely on only one isolation mechanism.

Premium isolation may later support schema-per-tenant. Database-per-tenant is not an early default.

## Identity and Authorization

Keep platform users separate from tenant users.

Tenant roles include:

- Owner
- Branch Manager
- Receptionist
- Stylist
- Inventory Manager
- Finance/Payroll Manager

Platform roles include:

- Platform Admin
- Platform Support
- Billing Admin
- Operations Admin

Use RBAC plus scope constraints:

- Role defines allowed action.
- Scope defines tenant, branch, ownership, and data visibility boundaries.

Examples:

- Branch manager can manage assigned branches only.
- Owner can view all branches in own tenant.
- Stylist can see own schedule and only allowed customer details.
- Finance manager can refund up to configured threshold.
- Platform support can impersonate only through an audited support session.

Sensitive actions should require elevated permission or approval:

- Discounts above threshold.
- Refunds above threshold.
- Branch closure.
- Payroll export.
- Commission rule edits.
- Custom domain changes.
- Subscription changes.
- Support impersonation.

Apply stronger visibility controls to national ID, payroll data, cross-branch revenue, full audit logs, and support impersonation records.

## Subscription Billing and Entitlements

Do not confuse customer payments with platform subscription billing.

- Customer payments: money spa customers pay tenants for services/products.
- Platform subscription billing: money tenants pay the SaaS platform.

Recommended commercial model:

- Tiered plans.
- Branch limits.
- Staff/user limits.
- Premium feature add-ons.

Example plans:

- Starter: one branch, limited campaigns, no custom domain.
- Growth: multiple branches, loyalty, advanced reports.
- Enterprise: custom domains, white-label, advanced support, premium isolation options.

Subscription states:

- `draft`
- `trialing`
- `active`
- `grace_period`
- `past_due`
- `suspended`
- `canceled`

Feature entitlements must gate:

- Branch count.
- Staff count.
- Loyalty.
- Advanced reports.
- WhatsApp marketing.
- Custom domains.
- Public API access.
- White-label branding.
- Priority support.
- Premium isolation.

Plan downgrades must validate current usage. Do not delete branches, staff, domains, or data silently. Block invalid downgrades or place the tenant into a remediation/restricted workflow.

Dunning policy:

1. Send reminders.
2. Apply grace period.
3. Keep owners able to access billing pages.
4. Restrict operational access after grace period.
5. Retain data for configured retention period.

## Booking Domain Rules

Booking is the operational heart of the product.

A booking captures:

- `tenant_id`
- `branch_id`
- `customer_id`
- service items
- assigned staff and resources
- start/end
- duration
- deposit requirement
- status
- source
- pricing snapshot
- notes
- created_by
- version

Never recalculate historical bookings using current prices.

Booking sources:

- Online self-booking.
- Receptionist-created booking.
- Walk-in.
- Rebooking from prior visit.
- Campaign-generated re-engagement booking.

Resource model must support:

- Staff member.
- Room.
- Bed.
- Station/chair.
- Equipment.

Do not model only stylist availability. Some services require multiple resources.

Availability must consider:

- Branch hours.
- Staff shifts.
- Breaks.
- Leave.
- Blocked time.
- Existing bookings.
- Room/resource constraints.
- Service duration.
- Buffer/turnaround time.
- Public holidays.
- Tenant booking rules.

Booking states:

- `draft`
- `pending_confirmation`
- `deposit_pending`
- `confirmed`
- `checked_in`
- `in_progress`
- `completed`
- `no_show`
- `canceled`
- `rescheduled`
- `abandoned`

Concurrency protection:

- Create bookings transactionally.
- Use optimistic locking where appropriate.
- Use overlap-safe reservation logic and database constraints/indexes.
- Use slot reservations if services are fixed interval.
- Use PostgreSQL exclusion constraints or carefully modeled reservation tables for arbitrary durations.

Rescheduling must preserve history:

- Mark original as rescheduled or canceled by reschedule.
- Create a new booking.
- Link original and replacement.

Check-in flow:

1. Client arrives.
2. Receptionist checks in.
3. Stylist starts service.
4. Consumables recorded/confirmed.
5. Service completed.
6. Payment collected/finalized.
7. Notes, rebooking, and promo prompts surfaced.

## Sales, Payments, and Financial Correctness

Keep these concepts separate:

- Booking: reservation of service capacity.
- Sale: commercial transaction with services/products/discounts/taxes/tips.
- Payment: money movement toward a sale.

A sale may include:

- Services.
- Retail products.
- Add-ons.
- Taxes.
- Discounts.
- Tips.
- Loyalty redemption.
- Gift card redemption.

Payment methods:

- M-Pesa.
- Cash.
- Card.
- Split payment.
- Customer credit.
- Gift card.
- Loyalty redemption.

Payment states:

- `initiated`
- `pending_provider`
- `partially_paid`
- `paid`
- `failed`
- `canceled`
- `refunded`
- `reversed`
- `under_review`

Idempotency is mandatory for:

- Provider callbacks.
- Payment retries.
- Payment status polling.
- Refund requests.
- Outbox consumers.

M-Pesa flow:

1. Sale generated.
2. STK push initiated.
3. Payment attempt created.
4. Provider reference stored.
5. Callback accepted.
6. Callback source/signature and business correlation validated.
7. Sale balance updated.
8. Receipt/event emitted.

Never trust webhooks blindly. Delayed confirmations and duplicate callbacks must reconcile correctly.

Reconciliation types:

- Booking-to-sale: was completed service sold?
- Sale-to-payment: was sale fully settled?
- Provider-to-ledger: does platform record match M-Pesa/card truth?

Daily reconciliation should surface:

- Orphan payments.
- Unpaid completed bookings.
- Duplicate payments.
- Suspicious cash entries.
- Stale pending provider states.

## Cash Drawer Controls

Cash handling is high-risk and must be modeled explicitly.

Support:

- Cash drawer/POS sessions per branch.
- Opening float.
- Cash collection.
- Manual payouts.
- Manual adjustments.
- Shift handover.
- Drawer close.

Closure process:

1. Expected cash computed.
2. Actual cash counted.
3. Variance recorded.
4. Significant discrepancy requires manager approval and reason.
5. Closure audited.

Flag:

- Repeated unexplained shortfalls.
- Suspicious manual adjustments.
- Payment entries without sale linkage.
- Reopened closed drawers.

## CRM Rules

Primary customer identity within a tenant is phone number. Same tenant plus same phone number should resolve to one customer unless explicitly separated.

CRM must support:

- Full name.
- Phone.
- Email.
- Date of birth.
- Gender.
- Preferred channel.
- Allergies and sensitivities.
- Skin/hair profile.
- Stylist preferences.
- Notes.
- Visit history.
- Spend history.
- Branch history.
- Segments.
- Consent.

Customer ledgers:

- Loyalty points.
- Store credit.
- Outstanding debt.
- Gift card balance.

Do not mix transactional communication preferences with marketing consent. Marketing requires opt-in; transactional notifications may still be required.

## Inventory Rules

Inventory must be ledger-driven, not just mutable stock balances.

Product types:

- Retail products.
- Professional/consumable products.

Stock ledger entry types:

- Purchase.
- Retail sale.
- Service consumption.
- Adjustment.
- Wastage.
- Transfer out.
- Transfer in.
- Stocktake correction.
- Expiry write-off.

Track batches where relevant:

- Supplier.
- Batch number.
- Purchase date.
- Expiry date.
- Cost price.

Service formulas should define expected product usage. At service completion:

1. Standard deduction is proposed.
2. Staff can adjust actual usage within configured limits.
3. Large variance is flagged.

Inter-branch transfers must have lifecycle states:

- `requested`
- `approved`
- `in_transit`
- `received`
- `reconciled`

Do not instantly teleport stock across branches.

Stocktakes:

- Full or partial.
- Variance thresholds.
- Mandatory notes for large discrepancies.
- Escalation rules for unresolved shrinkage.

## Staff, Scheduling, Commission, and Payroll

Staff profile supports:

- One tenant.
- One or many branches.
- One or many competencies.
- Role assignments.
- Employment status.
- Commission eligibility.
- Payout preferences where needed.

Scheduling supports:

- Weekly hours.
- Temporary overrides.
- Leave blocks.
- Public holidays.
- Shift swaps.
- Emergency unavailability.
- Cross-branch staffing where allowed.

Competency mapping:

- Services map to required competencies.
- Staff map to competency and level.
- Assignment must respect competency and level.

Commission rules must be versioned by effective date:

- `effective_from`
- `effective_to`
- rule version

Historical services must keep the rule version that applied at the time.

Every commission line must be explainable:

- Service.
- Value.
- Rate.
- Rule version.
- Adjustments.
- Overrides.
- Approver.

Commission disputes must have a logged evidence trail and resolution workflow.

## Notifications

Use event-driven notifications. Do not send SMS, WhatsApp, or email synchronously inside core booking/payment transactions.

Notification records should include:

- Request.
- Template version.
- Channel.
- Recipient.
- Dedupe key.
- Delivery status.
- Retry count.
- Fallback policy.

Channels:

- SMS.
- WhatsApp.
- Email.
- Push later.

Rules:

- Transactional notifications are allowed/required according to business policy.
- Marketing notifications require consent.
- Sends must be idempotent.
- Dedupe by semantic event, not raw payload.
- Provider failures should retry and optionally fall back.

## Reporting and Analytics

Separate operational reporting from advanced analytics.

Operational reports:

- Sales and payments.
- Payment method breakdown.
- Branch performance.
- Staff productivity.
- Occupancy.
- No-show rate.
- Retention.
- Inventory valuation.
- Shrinkage.
- Commission/payroll.
- Campaign performance.

Use snapshots for expensive reports:

- `daily_branch_kpis`
- `daily_staff_kpis`
- `daily_inventory_value`
- `daily_customer_metrics`

Do not overload OLTP with heavy predictive analytics early. Later architecture can use CDC/event export, warehouse/lake, BI dashboards, and forecasting models.

## Audit, Compliance, and Fraud Controls

Audit all sensitive actions:

- Booking overrides.
- Manual discounts.
- Refunds.
- Stock adjustments.
- Commission overrides.
- Payroll export.
- Domain changes.
- Subscription changes.
- Support impersonation.
- Cash closure and drawer reopening.

Audit entry fields:

- Actor.
- Role.
- Tenant.
- Branch.
- Action.
- Entity type/id.
- Before state.
- After state.
- Reason.
- Source IP/device.
- Timestamp.
- Support session flag.

Support impersonation requires:

- Explicit support session.
- Time limit.
- Required reason.
- Visible UI banner.
- Full audit trail.
- Optional tenant owner approval for premium tenants.

Fraud/shrinkage signals:

- Repeated max discounts by same cashier.
- Completed services with no payment.
- Negative stock or stock growth anomalies.
- Frequent refunds.
- Cash drawer mismatches.
- Repeated no-show/deposit refund patterns.
- Frequent manual stock or cash adjustments.

## Observability, Reliability, and DR

Structured logs must include:

- `request_id`
- `tenant_id`
- `branch_id`
- `user_id`
- important entity IDs such as booking, sale, payment, or stock movement.

Metrics:

- Bookings created per minute.
- Booking failure/conflict rate.
- Payment success/failure rate.
- Payment callback lag.
- Notification delivery rate.
- API latency.
- DB query latency.
- Queue backlog.
- Stock adjustment count.
- Failed login count.
- Reconciliation anomalies.

Tracing should cover critical sync and async flows end to end.

Critical alerts:

- Payment callback failures.
- Elevated booking conflict failures.
- SMS/WhatsApp/email provider outage.
- Reconciliation mismatches over threshold.
- DB saturation.
- Queue backlog.
- Auth failure spike.
- Branch offline sync backlog.

Backups:

- Daily full backups.
- Point-in-time recovery where possible.
- Encrypted backups.
- Defined retention.
- Regular restore drills.

Define RPO and RTO. Payments and bookings require tighter objectives than analytics.

## Offline and Branch Resilience

Start online-first, branch-resilient where essential. Full offline-first everywhere is too expensive early.

Offline-capable minimum scope:

- Walk-in creation.
- Local appointment check-in.
- Cash sale capture.
- Recent customer lookup from cache.
- Basic receipt generation.
- Local queueing for later sync.

Do not fully trust offline state for:

- Real-time cross-branch inventory truth.
- Online payment finality.
- Loyalty global balance.
- Exact remote staff availability.

Offline sync needs:

- Local event queue.
- Sync status.
- Explicit conflict resolution.
- Entity-specific conflict policies.

Conflicts must be visible and auditable, not hidden.

## Public APIs and Webhooks

Internal APIs are for platform-owned frontends and apps. External APIs are premium capabilities.

External API candidates:

- Create booking.
- Query availability.
- Customer sync.
- Sales export.
- Inventory export.
- Loyalty lookup.
- Webhook subscription management.

Use explicit public API versioning such as `/api/v1`.

Outbound webhook events:

- `booking.created`
- `booking.confirmed`
- `payment.completed`
- `customer.created`
- `inventory.low`
- `subscription.updated`

Webhook design:

- Signed payloads.
- Tenant-specific secrets.
- Retries.
- Dead-letter handling.
- Delivery logs.
- Idempotent consumer guidance.

## Feature Flags and Release Governance

Feature flags are mandatory for SaaS operations.

Flag types:

- Global feature flag.
- Tenant-specific flag.
- Plan/entitlement flag.
- Branch-specific flag when truly needed.
- User cohort beta flag.
- Operational kill switch.

Examples:

- Disable WhatsApp sends globally.
- Enable custom domains for enterprise tenants.
- Beta inventory formulas for selected tenants.

Sensitive releases must support:

- Gradual rollout.
- Rollback.
- Audit of enable/disable actions.
- Monitoring after release.

## White-Label and Branding

Branding is configuration-driven, not code-fork driven.

Levels:

- Basic: logo, colors, receipt footer, booking page styling.
- Advanced: email templates, branded communications, branded subdomain.
- Premium: custom domain, white-label shell, advanced theme assets, governed tenant-specific overrides.

## Country and Localization Rules

Kenya is primary. United States is expansion.

Localizable concerns:

- Currency.
- Taxes.
- Payment providers.
- Phone formats.
- Time zones.
- Public holidays.
- Payroll deduction/export formats.
- Message templates.
- Consent and legal requirements.
- Receipt/invoice format.

Country-specific integrations must sit behind provider interfaces. Do not hardcode M-Pesa assumptions deep into the core billing domain.

## Security Rules

Required controls:

- MFA for owners and platform admins.
- IP/device anomaly alerts for privileged users.
- Signed webhooks.
- Rate limiting.
- Login throttling.
- Secrets management.
- Encrypted backups.
- Masked logs.
- Session invalidation after suspension, password reset, or sensitive changes.

PII exposure must be minimized:

- Stylists may not need national ID visibility.
- Receptionists may not need payroll visibility.
- Support staff should not access sensitive fields by default.

## Event-Driven Design and Outbox

Good domain events:

- `tenant.provisioned`
- `subscription.activated`
- `booking.created`
- `booking.confirmed`
- `booking.checked_in`
- `booking.completed`
- `booking.canceled`
- `sale.closed`
- `payment.completed`
- `payment.failed`
- `refund.completed`
- `stock.low`
- `stock.adjusted`
- `customer.segment_changed`
- `campaign.triggered`

Use an outbox pattern for async events:

1. Business transaction commits.
2. Outbox row stored in the same DB transaction.
3. Publisher relays to broker.
4. Consumers process idempotently.

Events should be:

- Immutable.
- Versioned.
- Identifier-focused.
- Retry-safe.
- Idempotently consumed.

## Critical End-to-End Flows

Tenant onboarding:

1. Tenant signs up.
2. Subdomain selected.
3. Subdomain validated/reserved.
4. Tenant created.
5. Default branch created.
6. Owner account created.
7. Trial subscription activated.
8. Starter templates seeded.
9. Welcome notification sent.
10. Tenant domain live instantly.

Online booking:

1. Client visits tenant booking page.
2. Selects branch, service, date, time, and optionally staff.
3. Availability checked.
4. Provisional hold created.
5. Deposit policy evaluated.
6. Payment initiated if required.
7. Payment confirmed or timeout handled.
8. Booking confirmed.
9. Confirmation event emitted.
10. Reminder jobs scheduled.

Walk-in:

1. Receptionist creates or identifies customer.
2. Selects services.
3. Assigns staff/resource.
4. Booking/check-in created directly.
5. Service delivered.
6. Sale generated.
7. Payment settled.
8. Receipt sent.
9. Visit recorded.

Completed service with inventory and commission:

1. Stylist completes booking.
2. Expected consumables proposed.
3. Adjustments approved if above threshold.
4. Stock ledger updated.
5. Sale finalized if not already.
6. Commission event recorded.
7. Customer history updated.
8. Rebooking/promo suggestion surfaced.

Refund:

1. Refund requested.
2. Policy and time window checked.
3. Authorization threshold checked.
4. Refund initiated.
5. Provider result received.
6. Sale/payment ledger updated.
7. Audit entry written.
8. Customer notified.

## Failure Modes to Design Explicitly

Booking:

- Race for same slot.
- Resource unavailable after selection.
- Deposit paid after provisional hold expired.
- Canceled booking rescheduled repeatedly.
- Staff becomes unavailable after confirmation.
- Customer arrives after grace period.

Payments:

- Webhook delayed.
- Duplicate callback.
- Provider success but local timeout.
- Local success but receipt send failure.
- Split payment partially settles then customer leaves.
- Payment succeeds but booking creation failed.
- Duplicate payment received.

Notifications:

- Provider outage.
- Duplicate sends due to retries.
- Invalid phone formats.
- Marketing sent without consent.

Inventory:

- Negative stock due to missed stocktake.
- Transfer discrepancy.
- Service completed with unavailable product.
- Wrong formula version applied.
- Product expires.

Staff/payroll:

- Commission rule changes mid-cycle.
- Staff moved branches mid-period.
- Commission disputes with insufficient evidence.
- Attendance device failure.

SaaS/platform:

- Duplicate subdomain request.
- Tenant suspended but active sessions exist.
- Custom domain misconfigured.
- Plan downgrade below current usage.

## Delivery Roadmap

Phase 1: Sellable foundation

- Tenant provisioning.
- Wildcard subdomains.
- Subscription plans/trials.
- Auth/RBAC.
- Booking engine.
- CRM basics.
- Sales/payment basics.
- M-Pesa.
- Receipts.
- Notifications.
- Audit logs.
- Branch reports.

Phase 2: Operational control

- Inventory.
- Cash drawer.
- Staff scheduling.
- Attendance.
- Commission engine.
- Payroll export support.
- Reconciliation dashboards.
- Loyalty basics.

Phase 3: Scale and extensibility

- Custom domains.
- Webhooks.
- Public APIs.
- Advanced analytics.
- White-label upgrades.
- Feature flag maturity.
- Support impersonation tooling.

Phase 4: Enterprise and expansion

- Premium tenant isolation.
- Enterprise SSO.
- Advanced approvals.
- Premium support and exports.
- Dedicated infrastructure patterns where justified.
- Deeper US localization.
- Advanced resilience and reporting.

## Implementation Guardrails

- Start as a modular monolith. Do not introduce microservices until a concrete scale, isolation, team, or operational reason exists.
- Prefer PostgreSQL plus Redis early. Do not add Elasticsearch, MongoDB, or other stores without proven need.
- Use Flyway migrations for schema changes.
- All tenant-scoped tables must have `tenant_id`.
- All branch-scoped tables must have `branch_id`.
- Rules affecting money, stock, commissions, prices, and policies must be versioned where historical correctness matters.
- Avoid raw mutable totals for value balances. Use ledgers with derived or maintained balances.
- Put country-specific payment, messaging, tax, and phone behavior behind interfaces.
- Do not make notification, analytics, or external webhook delivery part of the core transaction path.
- Use outbox for events created inside transactions.
- Write cross-tenant leakage tests for tenant-scoped functionality.
- Test booking concurrency and payment idempotency paths before treating those modules as production-ready.
- Keep platform subscription billing separate from customer-side sales/payments.
- Never silently delete or mutate tenant data due to plan changes, downgrades, or suspension.
- Keep audit trails immutable or append-only for sensitive actions.
- Preserve product and architecture context when updating documentation. Do not delete requirements from this file unless they are deliberately superseded and the replacement is documented.

## Glossary

- Tenant: a business client using the platform.
- Branch: a physical operating location within a tenant.
- Subdomain: tenant-specific URL under the platform domain, such as `glowspa.tkspa.com`.
- Custom domain: tenant-owned domain mapped to the platform, such as `app.glowspa.co.ke`.
- RLS: PostgreSQL Row-Level Security for tenant-aware access control.
- RBAC: Role-Based Access Control.
- Outbox pattern: transactional event persistence followed by reliable async publication.
- Ledger: traceable record of value-changing events such as payments, stock movements, loyalty points, or credits.
- Entitlement: feature or usage allowance granted by a subscription plan.
- Dunning: process of collecting overdue platform subscription payments.
- No-show: customer who fails to attend a confirmed appointment within the policy window.
- Reconciliation: verification that bookings, sales, payments, provider records, and ledgers agree.
- White-label: tenant branding support under governed configuration.
