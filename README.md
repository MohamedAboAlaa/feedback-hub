# Feedback Hub

> A full-stack platform for publishing projects, collecting structured tester feedback, and tracking feedback through resolution.

[![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4-brightgreen?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.4-blue?style=flat-square&logo=mysql)](https://www.mysql.com/)
[![Next.js](https://img.shields.io/badge/Next.js-15-black?style=flat-square&logo=next.js)](https://nextjs.org/)
[![Tests](https://img.shields.io/badge/tests-233%20passing-success?style=flat-square)](backend/feedback-hub/src/test)
[![Coverage](https://img.shields.io/badge/coverage-98%25%20instructions%20%7C%2094%25%20branches-brightgreen?style=flat-square)](backend/feedback-hub/target/site/jacoco/index.html)

Feedback Hub is a full-stack platform where developers publish live projects, testers submit actionable feedback, and project owners track feedback through a strict state machine until resolution. Resolving feedback awards the submitting tester 10 points, turning testing into a measurable contribution.

The backend is the core of the application: a secure Spring Boot REST API with a layered, feature-oriented design, stateless JWT authentication, Flyway-managed schema migrations, Spring Data auditing, pagination, and a comprehensive test suite.

## Table of Contents

- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Core Domain Flow](#core-domain-flow)
- [API Overview](#api-overview)
- [Testing](#testing)
- [Quickstart with Docker Compose](#quickstart-with-docker-compose)
- [Local Development](#local-development)
- [Configuration & Security](#configuration--security)
- [Repository Layout](#repository-layout)

## Tech Stack

| Area | Technologies |
|---|---|
| **Backend** | Java 21, Spring Boot 3.4, Spring Web, Spring Data JPA, Spring Security |
| **Security** | JWT (JJWT 0.12), BCrypt password hashing, stateless authentication, refresh token rotation |
| **Database** | MySQL 8.4, Hibernate/JPA, Flyway |
| **API documentation** | Springdoc OpenAPI 2.8 / Swagger UI |
| **Frontend** | Next.js 15, React 19, TypeScript, Axios |
| **Styling** | Tailwind CSS, PostCSS, Lucide icons |
| **DevOps** | Docker, Docker Compose, Maven Wrapper |
| **Testing** | JUnit 5, Mockito, AssertJ, MockMvc, Spring Security Test, Testcontainers 1.20 (MySQL), JaCoCo 0.8.12 |

## Architecture

```mermaid
flowchart LR
    Browser[Browser]
    Frontend[Next.js 15<br/>Port 3000]
    Backend[Spring Boot API<br/>Port 8080]
    Database[(MySQL 8.4<br/>Port 3307 host)]

    Browser --> Frontend
    Frontend -->|REST + Bearer JWT| Backend
    Backend -->|JPA / Hibernate| Database
    Backend -->|Flyway migrations| Database
```

The backend follows a feature-oriented, layered structure under `com.testingplatform.feedback_hub`:

```text
auth/        → registration, login, refresh token rotation, logout
user/        → profile, public user lookup
project/     → project CRUD, status lifecycle, ownership checks
feedback/    → feedback CRUD, state machine, voting, point awards
common/      → BaseEntity, ApiResponse, exceptions, JWT filter, JwtUtils
config/      → Security, JPA auditing, OpenAPI, password encoder
```

Each feature module contains:

- **Controllers** — versioned REST endpoints (`/api/v1/...`), request DTO validation
- **Services** — use-case logic, transaction boundaries, authorization checks, domain rules
- **Repositories** — Spring Data JPA with `@EntityGraph` for efficient association loading
- **Entities** — persistence models extending `BaseEntity`
- **DTOs** — Java records for explicit request/response contracts

### Cross-cutting concerns

- **`BaseEntity`** — numeric ID, UUID `publicId`, `createdAt`/`updatedAt`, `createdBy`/`updatedBy` via Spring Data auditing (`ApplicationAuditAware`)
- **Global exception handling** — consistent JSON error envelopes for validation, not-found, duplicate-resource, access-denied, illegal-state, and type-mismatch errors
- **Stateless JWT** — `JwtAuthenticationFilter` validates bearer tokens and populates `SecurityContext`; `JwtUtils` handles generation, extraction, and validation (including `ExpiredJwtException`)
- **Refresh token rotation** — `RefreshTokenService` stores SHA-256 hashes, detects reuse, and revokes all active tokens on suspected theft

## Core Domain Flow

Feedback state machine (enforced in `FeedbackService`):

```text
OPEN ──► IN_PROGRESS ──► RESOLVED  (awards 10 points to tester)
                  └──► REJECTED    (requires rejection reason)
```

- `OPEN → RESOLVED` is rejected — must go through `IN_PROGRESS`
- `IN_PROGRESS → OPEN` is rejected
- `RESOLVED` and `REJECTED` are terminal states
- Only the project developer or an admin can update status
- Only `OPEN` feedback can be deleted
- Project developers cannot submit feedback or vote on their own projects

## API Overview

All endpoints are prefixed with `/api/v1`. Except for `/auth/**` and OpenAPI routes, all require:

```http
Authorization: Bearer <access-token>
```

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/auth/register` | Register a new user, returns `AuthResponse` (201) |
| `POST` | `/auth/login` | Authenticate, returns `AuthResponse` (200) |
| `POST` | `/auth/refresh` | Rotate refresh token, returns new `AuthResponse` (200) |
| `POST` | `/auth/logout` | Revoke refresh token (204) |

### Users

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/users/me` | Current authenticated user profile |
| `GET` | `/users/{publicId}` | Public user info (admins hidden) |

### Projects

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/projects` | Create project (201) |
| `GET` | `/projects` | Paginated active projects |
| `GET` | `/projects/all` | Paginated all projects (admin only) |
| `GET` | `/projects/{publicId}` | Project details |
| `GET` | `/projects/developer/{developerPublicId}` | Projects by developer |
| `PUT` | `/projects/{publicId}` | Update project (owner/admin) |
| `PATCH` | `/projects/{publicId}/status` | Update status (owner/admin) |

### Feedback

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/projects/{projectPublicId}/feedbacks` | Create feedback (201) |
| `GET` | `/projects/{projectPublicId}/feedbacks` | Paginated feedback (optional `?status=`) |
| `GET` | `/feedbacks/{publicId}` | Feedback details |
| `GET` | `/feedbacks/tester/{testerPublicId}` | Feedback by tester |
| `PATCH` | `/feedbacks/{publicId}/status` | Update status (developer/admin) |
| `DELETE` | `/feedbacks/{publicId}` | Delete `OPEN` feedback (tester/admin) |
| `POST` | `/feedbacks/{publicId}/vote` | Toggle vote |

Interactive docs: http://localhost:8080/swagger-ui/index.html

## Testing

The project ships with **233 tests** covering every module, with **98% instruction coverage** and **94% branch coverage**.

### Test breakdown

| Module | Unit Tests | Integration Tests |
|---|---|---|
| common + config | 59 | — |
| auth | 32 | 2 |
| user | 27 | — |
| project | 39 | 2 |
| feedback | 62 | 2 |
| **Total** | **227** | **6** |

### What's covered

**Unit tests** (JUnit 5 + Mockito + AssertJ):

- **Entities** — `BaseEntity`, `User`, `Project`, `Feedback`, `FeedbackVote`, `FeedbackPointAward`, `RefreshToken`
- **DTO validation** — every `@NotBlank`, `@Email`, `@Size`, `@URL`, `@NotNull` constraint via `jakarta.validation.Validator`
- **Services** — all business logic, state transitions, ownership checks, point awards, vote toggling, pagination mapping
- **Controllers** — `@WebMvcTest` with `@AutoConfigureMockMvc(addFilters = false)` for routing, validation, error envelopes
- **Security** — `JwtUtils` (generation, extraction, expiry, wrong-key), `JwtAuthenticationFilter` (valid/invalid/missing/expired tokens), `SecurityConfig` CORS
- **Exception handling** — every `@ExceptionHandler` in `GlobalExceptionHandler`

**Integration tests** (Testcontainers MySQL 8.4 + `@SpringBootTest`):

- **`AuthIntegrationTest`** — register → login → refresh → logout, duplicate email → 409
- **`ProjectIntegrationTest`** — create → get → update → status change, non-owner → 403
- **`FeedbackIntegrationTest`** — create → vote → `OPEN` → `IN_PROGRESS` → `RESOLVED` → tester gets 10 points, developer self-feedback → 400

Integration tests share a single MySQL container via a static initializer in `BaseIntegrationTest`, with `@ServiceConnection` injecting datasource properties automatically. Flyway runs all 8 migrations against the container.

### Running tests

```bash
# All tests (unit + integration)
./mvnw test

# Unit tests only
./mvnw test -Dtest="com.testingplatform.feedback_hub.**.*Test,!com.testingplatform.feedback_hub.**.*IntegrationTest"

# Integration tests only (requires Docker)
./mvnw test -Dtest="com.testingplatform.feedback_hub.**.*IntegrationTest"

# Single module
./mvnw test -Dtest="com.testingplatform.feedback_hub.feedback.**.*Test"
```

### Coverage report

JaCoCo runs automatically with `./mvnw test`. Open the report:

```bash
xdg-open target/site/jacoco/index.html
```

Current coverage:

| Metric | Coverage |
|---|---|
| Instructions | 98% (24 missed of 2,175) |
| Branches | 94% (6 missed of 102) |
| Lines | 98.7% (6 missed of 485) |
| Methods | 98.6% (2 missed of 141) |
| Classes | 100% (0 missed of 40) |

### Prerequisites for integration tests

- Docker running locally (Testcontainers pulls `mysql:8.4`)
- ~500 MB free disk for the MySQL image
- First run takes ~30–60s (image pull + container start + Flyway); subsequent runs are faster

## Quickstart with Docker Compose

### Prerequisites

- Docker Engine + Docker Compose plugin

### Run the full stack

From the repository root:

```bash
docker compose up --build
```

Then open:

- **Frontend** — http://localhost:3000
- **API** — http://localhost:8080/api/v1
- **Swagger UI** — http://localhost:8080/swagger-ui/index.html
- **MySQL** — `localhost:3307`

Stop the stack:

```bash
docker compose down
```

Remove the persisted MySQL volume too:

```bash
docker compose down -v
```

> ⚠️ `docker compose down -v` deletes local database data.

## Local Development

### Backend only

```bash
cd backend/feedback-hub
./mvnw spring-boot:run
```

The default profile is `dev` (`application-dev.yml`), which connects to MySQL at `localhost:3306`. Start MySQL first:

```bash
docker run -d --name feedback-hub-mysql \
  -e MYSQL_ROOT_PASSWORD=aboalaa11 \
  -e MYSQL_DATABASE=feedbackHub_db \
  -p 3306:3306 mysql:8.4
```

### Frontend only

```bash
cd frontend/feedback-hub
npm install
npm run dev
```

Set `NEXT_PUBLIC_API_URL` (default `http://localhost:8080/api/v1`) in `.env.local` if the API runs elsewhere.

### Run tests without Docker

Unit tests run without Docker:

```bash
./mvnw test -Dtest="com.testingplatform.feedback_hub.**.*Test,!com.testingplatform.feedback_hub.**.*IntegrationTest"
```

Integration tests require Docker (Testcontainers).

## Configuration & Security

### JWT configuration

`application.yml` reads the signing key from an environment variable:

```yaml
application:
  security:
    jwt:
      secret-key: ${JWT_SECRET_KEY}
      expiration-ms: 900000              # 15 minutes
      refresh-token-expiration-ms: 604800000  # 7 days
```

`application-dev.yml` provides a development-only base64-encoded default so local dev works out of the box.

### Production checklist

The repository contains development credentials in configuration and Compose files. Before sharing or deploying:

- [ ] Rotate the database password and JWT signing key.
- [ ] Move secrets to an untracked `.env` file, a deployment secret store, or a CI/CD secret manager.
- [ ] Set `SPRING_PROFILES_ACTIVE=prod` outside local development.
- [ ] Use a dedicated production database user instead of MySQL root.
- [ ] Restrict CORS origins in `SecurityConfig` to deployed frontend domains.
- [ ] Set `NEXT_PUBLIC_API_URL` when building the frontend for a non-local API.
- [ ] Enable HTTPS; the API does not terminate TLS itself.

### Security notes

- Passwords are hashed with BCrypt (strength 10).
- Refresh tokens are stored as SHA-256 hashes; reuse detection revokes all active tokens for the user.
- Stateless authentication — no server-side session.
- `@AuthenticationPrincipal(expression = "user")` resolves the `User` entity directly from the `SecurityUser` principal.
- Public user endpoints hide `ADMIN` users by returning 404.

## Repository Layout

```text
.
├── docker-compose.yml
├── README.md
├── backend/
│   └── feedback-hub/
│       ├── pom.xml
│       ├── src/
│       │   ├── main/
│       │   │   ├── java/com/testingplatform/feedback_hub/
│       │   │   │   ├── auth/
│       │   │   │   ├── user/
│       │   │   │   ├── project/
│       │   │   │   ├── feedback/
│       │   │   │   ├── common/
│       │   │   │   ├── config/
│       │   │   │   └── FeedbackHubApplication.java
│       │   │   └── resources/
│       │   │       ├── application.yml
│       │   │       ├── application-dev.yml
│       │   │       ├── application-prod.yml
│       │   │       └── db/migration/       # V1–V8 Flyway migrations
│       │   └── test/
│       │       ├── java/com/testingplatform/feedback_hub/
│       │       │   ├── BaseIntegrationTest.java
│       │       │   ├── common/
│       │       │   ├── config/
│       │       │   ├── auth/
│       │       │   ├── user/
│       │       │   ├── project/
│       │       │   └── feedback/
│       │       └── resources/application-test.yml
│       └── README.md                        # Backend-specific docs
└── frontend/
    └── feedback-hub/                        # Next.js UI
```
