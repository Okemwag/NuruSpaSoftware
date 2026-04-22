# ADR 0003: Transactional Outbox for Domain Events

## Status

Accepted.

## Context

The platform needs async side effects for notifications, analytics, reconciliation, loyalty, webhooks, and operational alerts. Core business transactions cannot fail because an external provider or queue is unavailable.

## Decision

Use a transactional outbox pattern for domain events created inside business transactions.

The transaction writes both business state and an outbox row. A publisher relays the event to RabbitMQ or another broker. Consumers must be idempotent.

## Consequences

- Prevents database commit succeeded but event publish failed inconsistency.
- Adds operational tables and publisher processing.
- Requires event versioning and retry-safe consumers.

