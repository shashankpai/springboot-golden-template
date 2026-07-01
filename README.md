# ${{ values.serviceName }}

> ${{ values.description }}

**Owner:** ${{ values.owner }} | **Group:** ${{ values.groupId }} | **Port:** ${{ values.applicationPort }}

---

## Table of Contents

- [Architecture](#architecture)
- [Quick Start](#quick-start)
- [API Documentation](#api-documentation)
- [Configuration Profiles](#configuration-profiles)
- [Testing](#testing)
- [Docker](#docker)
- [GitHub Actions CI/CD](#github-actions-cicd)
- [Quality Gates](#quality-gates)
- [Security](#security)
- [Health & Observability](#health--observability)
- [Extending This Template](#extending-this-template)
- [Troubleshooting](#troubleshooting)

---

## Architecture

This service follows **Clean Architecture** with strict layer separation:

```
src/main/java/${{ values.javaPackage }}/
├── Application.java              # Spring Boot entry point
├── todo/
│   ├── controller/               # HTTP layer — request/response only
│   ├── service/                  # Business logic
│   ├── repository/               # Data access (Spring Data JPA)
│   ├── entity/                   # JPA entities (never exposed)
│   ├── dto/                      # Request / Response records
│   ├── mapper/                   # MapStruct mappers
│   └── exception/                # Domain exceptions
├── exception/                    # Global exception handler + ErrorResponse
├── config/                       # Spring configuration beans
└── web/filter/                   # Servlet filters (CorrelationId, etc.)
```

**Rules enforced by architecture:**
- Entities never cross the service→controller boundary
- Business logic lives exclusively in Services
- Constructor injection only — no `@Autowired` field injection
- DTOs are Java records (immutable)

---

## Quick Start

### Prerequisites

- JDK 25 (Eclipse Temurin)
- Maven 3.9+ (or use `./mvnw`)
- Docker & Docker Compose

### Run locally (H2 in-memory)

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

### Run with Docker Compose (PostgreSQL)

```bash
docker compose up --build
```

### Build & verify all quality gates

```bash
./mvnw clean verify
```

---

## API Documentation

When running locally, Swagger UI is available at:

```
http://localhost:${{ values.applicationPort }}/swagger-ui.html
```

OpenAPI JSON spec:

```
http://localhost:${{ values.applicationPort }}/v3/api-docs
```

### Todo API

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/v1/todos` | Create a new Todo |
| `GET` | `/api/v1/todos/{id}` | Get a Todo by ID |
| `GET` | `/api/v1/todos?query=&status=&completed=&page=&size=&sortBy=&sortDir=` | Search / list Todos |
| `PATCH` | `/api/v1/todos/{id}` | Partially update a Todo |
| `DELETE` | `/api/v1/todos/{id}` | Delete a Todo |

Error responses follow RFC 7807 structure with `status`, `error`, `message`, `path`, `traceId`, `timestamp`, and `fieldErrors`.

---

## Configuration Profiles

| Profile | Database | Use case |
|---------|----------|----------|
| `local` | H2 in-memory | Developer workstation |
| `dev` | PostgreSQL | Shared dev environment |
| `test` | H2 in-memory | Automated tests |
| `prod` | PostgreSQL | Production |

Set via: `SPRING_PROFILES_ACTIVE=dev` or `--spring.profiles.active=dev`

Key environment variables for `dev`/`prod`:

```
DB_HOST, DB_PORT, DB_NAME, DB_USERNAME, DB_PASSWORD
APP_PORT, MANAGEMENT_PORT
NVD_API_KEY (for OWASP scans in CI)
```

---

## Testing

```bash
# Unit tests only
./mvnw test

# Unit + integration tests + all quality gates
./mvnw verify

# Run a specific test class
./mvnw test -Dtest=TodoServiceTest

# Run integration tests only
./mvnw failsafe:integration-test failsafe:verify
```

JaCoCo HTML report: `target/site/jacoco/index.html`

### Test structure

| Class | Type | Tool |
|-------|------|------|
| `TodoServiceTest` | Unit — service layer | Mockito |
| `TodoControllerTest` | Unit — web layer | MockMvc + `@WebMvcTest` |
| `TodoRepositoryTest` | Slice — repository | `@DataJpaTest` + H2 |
| `TodoMapperTest` | Unit — mapper | `@SpringBootTest(classes={TodoMapperImpl})` |
| `TodoControllerIT` | Integration | `@SpringBootTest` + H2 |
| `CorrelationIdFilterTest` | Integration | `@SpringBootTest` |

---

## Docker

```bash
# Build image
docker build -t ${{ values.artifactId }}:latest .

# Run with environment variables
docker run -p ${{ values.applicationPort }}:${{ values.applicationPort }} \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e DB_HOST=postgres \
  -e DB_NAME=tododb \
  -e DB_USERNAME=todo \
  -e DB_PASSWORD=secret \
  ${{ values.artifactId }}:latest

# Full stack with PostgreSQL
docker compose up --build
```

The Dockerfile uses a **multi-stage build** with layered JARs for optimal cache performance.

---

## GitHub Actions CI/CD

### CI (`ci.yml`) — triggers on push/PR to `main`/`develop`

1. Compile
2. Unit tests (Surefire)
3. Integration tests (Failsafe)
4. JaCoCo coverage gate (≥ 80% line, ≥ 70% branch)
5. Checkstyle
6. SpotBugs
7. PMD
8. OWASP Dependency Check (fails on CVSS ≥ 7)
9. CodeQL analysis
10. Trivy container scan (fails on HIGH/CRITICAL)

Reports are uploaded as workflow artifacts.

### CD (`cd.yml`) — triggers on version tags (`v*.*.*`)

1. Build and push Docker image to GitHub Container Registry (GHCR)
2. Create GitHub Release with auto-generated release notes
3. Deploy to **staging** (requires environment approval)
4. Deploy to **production** (requires staging success + approval)
5. Rollback placeholder on failure

---

## Quality Gates

| Tool | Config | Threshold |
|------|--------|-----------|
| Checkstyle | `checkstyle/checkstyle.xml` | Zero violations |
| SpotBugs | `spotbugs/spotbugs-exclude.xml` | Zero Medium+ |
| PMD | `pmd/pmd-ruleset.xml` | Zero violations |
| Spotless | Google Java Format | Zero formatting diffs |
| JaCoCo | Inline `pom.xml` | ≥ 80% line, ≥ 70% branch |
| OWASP | `owasp/suppressions.xml` | No CVSS ≥ 7 CVEs |

Run all locally:
```bash
./mvnw verify
```

Auto-fix formatting:
```bash
./mvnw spotless:apply
```

---

## Security

See [SECURITY.md](SECURITY.md) for the vulnerability reporting policy.

Automated controls:
- OWASP Dependency Check (CI)
- GitHub CodeQL (CI)
- Trivy container scan (CD)
- GitHub Dependabot (weekly)
- GitHub Secret Scanning

---

## Health & Observability

| Endpoint | Description |
|----------|-------------|
| `GET :8081/actuator/health` | Overall health |
| `GET :8081/actuator/health/liveness` | Liveness probe |
| `GET :8081/actuator/health/readiness` | Readiness probe (includes DB) |
| `GET :8081/actuator/prometheus` | Prometheus metrics scrape |
| `GET :8081/actuator/info` | Application info |

Correlation IDs are propagated via `X-Correlation-Id` header and injected into SLF4J MDC for structured logging.

---

## Extending This Template

### Adding a new domain entity

1. Create `entity/YourEntity.java` with `@Entity`, `@EntityListeners(AuditingEntityListener.class)`, and `@Version`
2. Create `dto/CreateYourRequest.java`, `UpdateYourRequest.java`, `YourResponse.java` (records)
3. Create `mapper/YourMapper.java` (MapStruct `@Mapper` interface)
4. Create `repository/YourRepository.java` (extends `JpaRepository`)
5. Create `service/YourService.java` with `@Transactional(readOnly=true)` at class level
6. Create `controller/YourController.java` under `/api/v1/your-resources`
7. Create `exception/YourNotFoundException.java`
8. Add Flyway migration in `src/main/resources/db/migration/`
9. Write `YourServiceTest`, `YourControllerTest`, `YourRepositoryTest`, `YourControllerIT`

### Adding a new profile

Create `src/main/resources/application-<profile>.yml` and set `SPRING_PROFILES_ACTIVE=<profile>`.

---

## Troubleshooting

**Build fails on Checkstyle**
```bash
./mvnw spotless:apply   # Fix formatting
./mvnw checkstyle:check # See remaining violations
```

**OWASP scan fails / times out**
```bash
export NVD_API_KEY=<your-key>
./mvnw dependency-check:check
```
Get a free NVD API key at https://nvd.nist.gov/developers/request-an-api-key

**H2 console (local profile)**
```
http://localhost:${{ values.applicationPort }}/h2-console
JDBC URL: jdbc:h2:mem:tododb
Username: sa
Password: (empty)
```

**Port conflict**
```bash
APP_PORT=9090 ./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```
