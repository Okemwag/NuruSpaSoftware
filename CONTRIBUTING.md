# Contributing

## Development Standard

- Read `AGENTS.md` before making architecture or domain changes.
- Preserve tenant isolation, payment correctness, booking correctness, auditability, and idempotency.
- Keep changes scoped to the module being worked on.
- Add or update tests for cross-tenant behavior, payment callbacks, booking concurrency, ledgers, and other critical flows.

## Local Checks

Run before opening a pull request:

```bash
make format
make verify
make docker-config
```

## Commit and PR Expectations

- Explain the business behavior changed.
- Mention migrations and operational impact.
- Include test evidence.
- Do not commit secrets or local `.env` files.
