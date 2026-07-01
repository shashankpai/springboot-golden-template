# Security Policy

## Supported Versions

| Version | Supported |
|---------|-----------|
| latest  | ✅        |

## Reporting a Vulnerability

**Please do not open a public GitHub issue for security vulnerabilities.**

Report security vulnerabilities by emailing: **security@example.com**

Include:
- Description of the vulnerability
- Steps to reproduce
- Potential impact assessment
- Suggested fix (if any)

We will acknowledge receipt within **48 hours** and aim to provide a fix within **14 days** for critical issues.

## Security Scanning

This repository uses the following automated security controls:

- **OWASP Dependency Check** — scans Maven dependencies for CVEs on every CI run; fails on CVSS ≥ 7
- **GitHub CodeQL** — static analysis for Java security vulnerabilities
- **Trivy** — container image scanning on every CD run; fails on HIGH or CRITICAL findings
- **GitHub Dependabot** — automatic dependency updates with security alerts
- **GitHub Secret Scanning** — prevents accidental secret commits

## Security Best Practices for Contributors

- Never commit secrets, credentials, or API keys
- Use environment variables or GitHub Secrets for sensitive configuration
- Review OWASP Top 10 before adding new endpoints
- Ensure all user input is validated with Spring Validation
- Use parameterised queries only — no raw SQL string concatenation
