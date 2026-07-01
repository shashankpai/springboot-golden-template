# Contributing Guide

Thank you for contributing to **${{ values.serviceName }}**. This guide describes the development workflow and coding standards.

## Getting Started

### Prerequisites

- JDK 25 (Eclipse Temurin recommended)
- Maven 3.9+ or use the included Maven Wrapper (`./mvnw`)
- Docker & Docker Compose (for integration tests with Testcontainers)
- Git

### Local Setup

```bash
# Clone the repository
git clone https://github.com/${{ values.githubOrg }}/${{ values.serviceName }}.git
cd ${{ values.serviceName }}

# Run locally with H2 in-memory database
./mvnw spring-boot:run -Dspring-boot.run.profiles=local

# Open Swagger UI
open http://localhost:${{ values.applicationPort }}/swagger-ui.html
```

## Development Workflow

1. Create a feature branch from `develop`
   ```bash
   git checkout -b feat/your-feature-name
   ```
2. Write tests first (TDD encouraged)
3. Implement your changes
4. Ensure all checks pass locally:
   ```bash
   ./mvnw verify
   ```
5. Commit using [Conventional Commits](https://www.conventionalcommits.org/):
   ```
   feat(todo): add priority field to Todo entity
   fix(api): return 404 instead of 500 for missing todo
   chore(deps): bump spring-boot to 3.5.1
   ```
6. Push and open a Pull Request against `develop`

## Code Standards

### Architecture

- Follow **Clean Architecture** — no entity exposure through API layer
- Controllers handle HTTP only; business logic lives exclusively in Services
- Use **constructor injection** — no `@Autowired` field injection
- DTOs are Java **records** (immutable by design)

### Formatting

Spotless enforces **Google Java Format**. Run before committing:

```bash
./mvnw spotless:apply
```

### Testing Requirements

- All new code must have unit tests (target ≥ 80% line coverage)
- Use `@DataJpaTest` for repository tests
- Use `@WebMvcTest` for controller tests (MockMvc)
- Use `@SpringBootTest` + Testcontainers for integration tests (PostgreSQL)
- AssertJ for all assertions — no JUnit `assertEquals`

### Quality Gates

All the following must pass before merge:

| Tool | Command | Threshold |
|------|---------|-----------|
| Checkstyle | `./mvnw checkstyle:check` | Zero violations |
| SpotBugs | `./mvnw spotbugs:check` | Zero Medium+ bugs |
| PMD | `./mvnw pmd:check` | Zero violations |
| JaCoCo | `./mvnw verify` | ≥ 80% line, ≥ 70% branch |
| OWASP | `./mvnw dependency-check:check` | No CVSS ≥ 7 |

## Commit Message Convention

```
<type>(<scope>): <short summary>

[optional body]

[optional footer(s)]
```

Types: `feat`, `fix`, `docs`, `style`, `refactor`, `test`, `chore`, `ci`, `perf`

## Questions?

Open a GitHub Discussion or contact the team via the `catalog-info.yaml` owner reference.
