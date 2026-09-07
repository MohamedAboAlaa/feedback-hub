# Feedback Hub

Feedback Hub is a full-stack platform for publishing projects, collecting structured tester feedback, and tracking feedback through resolution. It provides a focused workflow for developers to expose a live project, testers to submit actionable reports, and administrators to oversee the platform.

The backend is the core of the application: a secure Spring Boot REST API with a layered design, JWT authentication, Flyway-managed schema migrations, auditing, pagination, and Docker-based deployment.

## Tech Stack

| Area | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 3.4, Spring Web, Spring Data JPA, Spring Security |
| Security | JWT (JJWT), BCrypt password hashing, stateless authentication |
| Database | MySQL 8, Hibernate/JPA, Flyway |
| API documentation | Springdoc OpenAPI / Swagger UI |
| Frontend | Next.js 15, React 19, TypeScript, Axios |
| Styling | Tailwind CSS, PostCSS, Lucide icons |
| DevOps | Docker, Docker Compose, Maven Wrapper |
| Testing | JUnit 5, Mockito, MockMvc, Spring Security Test, Testcontainers |

## Architecture

```mermaid
flowchart LR
    Browser[Browser / Next.js UI]
    Frontend[Next.js 15\nPort 3000]
    Backend[Spring Boot API\nPort 8080]
    Database[(MySQL 8\nPort 3307 host / 3306 container)]

    Browser --> Frontend
    Frontend -->|REST + Bearer JWT| Backend
    Backend -->|JPA / Hibernate| Database
    Backend -->|Flyway migrations| Database
```

The frontend calls the versioned REST API at `/api/v1`. Spring Security validates JWT bearer tokens before protected requests reach the application services. The backend persists domain data through Spring Data JPA and applies database migrations through Flyway during startup.

## Quickstart with Docker Compose

### Prerequisites

- Docker Engine and Docker Compose plugin

### Run the full stack

From the repository root:

```bash
docker compose up --build
```

Then open:

- Frontend: <http://localhost:3000>
- API: <http://localhost:8080/api/v1>
- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- MySQL: `localhost:3307`

To stop the stack:

```bash
docker compose down
```

To also remove the persisted MySQL volume:

```bash
docker compose down -v
```

> `docker compose down -v` removes local database data.

## Backend Engineering Highlights

The backend lives in [`backend/feedback-hub`](backend/feedback-hub) and follows a feature-oriented, layered structure:

- Controllers expose versioned REST endpoints and validate request DTOs.
- Services own use-case logic, transaction boundaries, authorization checks, and domain rules.
- Repositories use Spring Data JPA and `@EntityGraph` to load required associations efficiently.
- Entities represent persistence models; records provide explicit request and response DTO contracts.
- `BaseEntity` centralizes numeric IDs, UUID public IDs, timestamps, and Spring Data auditing fields.
- Flyway version-controls the MySQL schema under `src/main/resources/db/migration`.
- JWT authentication is stateless; passwords are hashed with BCrypt.
- Global exception handling produces consistent validation, not-found, duplicate-resource, and error responses.
- Docker uses multi-stage builds for both the Java API and the Next.js application.
- Tests cover service behavior and include Testcontainers-backed integration testing.

### Core domain flow

1. A user registers or logs in and receives a JWT.
2. An authenticated user creates a project.
3. Other authenticated users submit feedback for that project.
4. The project owner or an administrator updates feedback status.
5. Resolving feedback awards the submitting tester 10 points.

## Frontend

The Next.js frontend lives in [`frontend/feedback-hub`](frontend/feedback-hub). It is a TypeScript App Router UI with login and registration, protected dashboard routes, project browsing and management, feedback workflows, profiles, pagination, and API integration through Axios. It remains deliberately thin: the Spring Boot API owns authentication, authorization, validation, and business rules.

## API Documentation

The interactive API reference is available while the backend is running:

- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>

All application endpoints are prefixed with `/api/v1`. Except for authentication and OpenAPI routes, endpoints require:

```http
Authorization: Bearer <jwt-token>
```

For endpoint-level details, see the [backend README](backend/feedback-hub/README.md).

## Configuration and Security Notes

The current repository contains development credentials in configuration and Compose files. Before sharing or deploying the project:

1. Rotate the database password and JWT signing key.
2. Move secrets to an untracked `.env` file, deployment secret store, or CI/CD secret manager.
3. Set `SPRING_PROFILES_ACTIVE=prod` outside local development.
4. Use a production database user instead of MySQL root.
5. Restrict CORS origins in `SecurityConfig` to deployed frontend domains.
6. Set `NEXT_PUBLIC_API_URL` when building the frontend for a non-local API.

## Repository Layout

```text
.
├── docker-compose.yml
├── backend/
│   └── feedback-hub/       # Spring Boot API
└── frontend/
    └── feedback-hub/       # Next.js UI
```