# Security Policy

## Supported Versions

This backend is in early platform development. Security fixes apply to the active development branch until formal release branches are created.

## Reporting a Vulnerability

Do not open a public issue for suspected vulnerabilities.

Report security concerns privately to the project owner, Okemwag, with:

- a clear description of the issue
- affected component or file path
- steps to reproduce, if available
- potential impact
- suggested mitigation, if known

## Security Expectations

- Never commit secrets, credentials, private keys, certificates, or production environment files.
- Use `.env.example` for local configuration examples only.
- Treat tenant isolation, payment correctness, support impersonation, audit logs, and authorization bypasses as high severity.
- Treat leaked customer, staff, payroll, payment, or tenant data as high severity.
- Validate dependency and container vulnerability reports before suppressing them.

## Disclosure

Security findings are handled privately until a fix or mitigation is available. Public disclosure requires approval from Okemwag.

