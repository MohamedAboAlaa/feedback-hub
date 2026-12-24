# Feedback Hub Backend

The Feedback Hub backend is a Java 21 / Spring Boot REST API that handles authentication, authorization, project management, feedback lifecycle management, persistence, auditing, and API documentation.

> Database note: the implemented backend uses **MySQL 8**, including the JDBC driver, Flyway MySQL support, SQL migrations, and Docker Compose service.

## Core Technologies

| Category | Technology |
|---|---|
| Language and framework | Java 21, Spring Boot 3.4.3 |
| HTTP API | Spring Web, Jakarta Validation |
| Persistence | Spring Data JPA, Hibernate |
| Database | MySQL Connector/J, MySQL 8 |
| Migrations | Flyway Core and Flyway MySQL |
| Security | Spring Security, delegating BCrypt password encoding, JJWT 0.12.5 |
| API specification | Springdoc OpenAPI / Swagger UI |
| Boilerplate reduction | Lombok |
| Tests | JUnit 5, Mockito, MockMvc, Spring Security Test, Testcontainers MySQL |
| Containerization | Docker multi-stage Maven/JRE build |

## Package Architecture

```text
com.testingplatform.feedback_hub
├── auth/
│   ├── AuthController.java
│   ├── AuthService.java
│   └── dto/
├── user/
│   ├── UserController.java
│   ├── UserService.java
│   ├── UserRepository.java
│   ├── domain/
│   └── dto/
├── project/
│   ├── ProjectController.java
│   ├── ProjectService.java
│   ├── ProjectRepository.java
│   ├── domain/
│   └── dto/
├── feedback/
│   ├── FeedbackController.java
│   ├── FeedbackService.java
│   ├── FeedbackRepository.java
│   ├── domain/
│   └── dto/
├── common/
│   ├── audit/
│   ├── dto/
│   ├── exception/
│   └── security/
└── config/
```

### Responsibilities

- **Controller** — Defines HTTP routes, response codes, request validation, and authenticated-user injection.
- **Service** — Contains transactional use cases, ownership checks, administrator rules, and business logic.
- **Repository** — Extends `JpaRepository`; query methods and `@EntityGraph` load related entities required by response mapping.
- **DTO** — Java records define validated input contracts and safe response contracts, keeping JPA entities out of the API boundary.
- **Domain/Entity** — Maps the database model using JPA annotations and enums.
- **Common** — Holds reusable API response, auditing, exception, and JWT utilities.
- **Config** — Configures Spring Security's DAO authentication provider, password encoding and password upgrades, auditing, and OpenAPI metadata.

## Domain Model

```text
User (1) ─── creates ───< Project (many)
User (1) ─── submits ───< Feedback (many)
Project (1) ─── receives ───< Feedback (many)
```

### Entities

| Entity | Description |
|---|---|
| `User` | Authenticated platform user with email, BCrypt password hash, full name, role, and earned points. |
| `Project` | A live project created by a developer; includes title, description, live URL, and lifecycle status. |
| `Feedback` | A tester-submitted report attached to a project with type and workflow status. |
| `BaseEntity` | Shared numeric ID, UUID `publicId`, created/updated timestamps, and audit-user fields. |

### Enums

| Enum | Values |
|---|---|
| `Role` | `USER`, `ADMIN` |
| `ProjectStatus` | `ACTIVE`, `COMPLETED`, `ARCHIVED` |
| `FeedbackType` | `BUG`, `UI_UX`, `FEATURE_REQUEST`, `PERFORMANCE`, `GENERAL` |
| `FeedbackStatus` | `OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`, `REJECTED` |

## Security Design

- Authentication uses email/password login with Spring Security's `AuthenticationManager`.
- New passwords are encoded with a `DelegatingPasswordEncoder` using BCrypt and the `{bcrypt}` identifier prefix.
- Existing unprefixed BCrypt hashes remain valid. The authentication provider uses BCrypt as its fallback for these hashes and, after successful authentication, saves an upgraded `{bcrypt}`-prefixed hash through `UserDetailsPasswordService`.
- No database schema change or Flyway migration is needed for this format update; the password column accommodates both hash formats. Existing hashes are upgraded lazily when their users next log in successfully.
- Successful registration and login return a signed JWT.
- `JwtAuthenticationFilter` extracts `Authorization: Bearer <token>` and populates Spring Security's context.
- Sessions are stateless and CSRF is disabled because authentication is token-based.
- Authentication and OpenAPI routes are public; all other routes require a valid JWT.
- Authorization is enforced in services:
  - Project owners or admins can edit, change status, or delete projects.
  - Only admins can access all projects.
  - A project owner or admin can update feedback status.
  - A feedback author or admin can delete feedback.
  - Users cannot submit feedback on their own projects.
- Resolving feedback awards the tester 10 points; a resolved item cannot change status again.

The `ApplicationConfigTest` verifies the configured authentication provider accepts a password encoded by the delegating encoder and that newly encoded BCrypt hashes have the `{bcrypt}` prefix.

## API Endpoints

All application endpoints use the `/api/v1` prefix. Protected routes require a bearer token.

| Method | Route | Auth | Request | Response |
|---|---|---:|---|---|
| `POST` | `/auth/register` | No | `{ email, password, fullName }` | `201 AuthResponse` |
| `POST` | `/auth/login` | No | `{ email, password }` | `200 AuthResponse` |
| `GET` | `/users/me` | Yes | — | `200 UserResponse` |
| `GET` | `/users/{publicId}` | Yes | — | `200 UserPublicResponse` |
| `POST` | `/projects` | Yes | `{ title, description, liveUrl }` | `201 ProjectResponse` |
| `GET` | `/projects` | Yes | Pagination query parameters | `200 Page<ProjectResponse>` |
| `GET` | `/projects/all` | Admin | Pagination query parameters | `200 Page<ProjectResponse>` |
| `GET` | `/projects/{publicId}` | Yes | — | `200 ProjectResponse` |
| `GET` | `/projects/developer/{developerPublicId}` | Yes | Pagination query parameters | `200 Page<ProjectResponse>` |
| `PUT` | `/projects/{publicId}` | Owner/Admin | `{ title, description, liveUrl }` | `200 ProjectResponse` |
| `PATCH` | `/projects/{publicId}/status?status=ACTIVE` | Owner/Admin | Query parameter | `200 ProjectResponse` |
| `DELETE` | `/projects/{publicId}` | Owner/Admin | — | `204 No Content` |
| `POST` | `/projects/{projectPublicId}/feedbacks` | Yes | `{ title, description, feedbackType }` | `201 FeedbackResponse` |
| `GET` | `/projects/{projectPublicId}/feedbacks` | Yes | `status`, pagination query parameters | `200 Page<FeedbackResponse>` |
| `GET` | `/feedbacks/{publicId}` | Yes | — | `200 FeedbackResponse` |
| `GET` | `/feedbacks/tester/{testerPublicId}` | Yes | Pagination query parameters | `200 Page<FeedbackResponse>` |
| `PATCH` | `/feedbacks/{publicId}/status` | Project owner/Admin | `{ feedbackStatus }` | `200 FeedbackResponse` |
| `DELETE` | `/feedbacks/{publicId}` | Author/Admin | — | `204 No Content` |

Pagination defaults to `size=10`, sorted by `createdAt,DESC` in backend controllers. Common query parameters are `page`, `size`, and `sort`.

Interactive documentation is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

## Error Handling

`GlobalExceptionHandler` maps common failures to API responses:

| Situation | HTTP status |
|---|---:|
| Resource not found | `404` |
| Request validation failure | `400` |
| Invalid business input | `400` |
| Duplicate resource | `409` |
| Unexpected error | `500` |

Validation errors return a field-to-message map within the shared `ApiResponse` wrapper.

## Database Migrations

Flyway migrations are located in:

```text
src/main/resources/db/migration/
```

| Migration | Purpose |
|---|---|
| `V1__init_schema.sql` | Creates `users`, `projects`, and `feedbacks` plus initial indexes. |
| `V2__insert_initial_admin.sql` | Seeds the initial administrator record. |
| `V3__add_status_field_to_projects.sql` | Adds project status. |
| `V4__add_index_and_alter_status.sql` | Adds tester index and sets the project-status default. |

JPA runs with `ddl-auto: validate`; Hibernate validates the schema instead of owning schema creation or modification.

## Configuration

### Profiles

| File | Purpose |
|---|---|
| `application.yml` | Base application name, default `dev` profile, JWT defaults, Springdoc setting. |
| `application-dev.yml` | Local MySQL configuration, SQL logging, Flyway baseline behavior. |
| `application-prod.yml` | Production configuration sourced from environment variables. |

### Production environment variables

```bash
SPRING_PROFILES_ACTIVE=prod
DB_URL=jdbc:mysql://<host>:3306/feedbackHub_db
DB_USERNAME=<database-user>
DB_PASSWORD=<database-password>
JWT_SECRET_KEY=<base64-encoded-secret>
JWT_EXPIRATION=86400000
```

`JWT_SECRET_KEY` must be Base64-encoded because `JwtUtils` decodes it before creating the signing key.

### Local development

Prerequisites:

- Java 21
- MySQL 8
- Maven (or the Maven Wrapper)

```bash
cd backend/feedback-hub
./mvnw spring-boot:run
```

Run tests:

```bash
./mvnw test
```

Build the executable JAR:

```bash
./mvnw clean package
```

## Docker

The backend Dockerfile uses a multi-stage build:

1. Maven + Eclipse Temurin 21 compiles the application and packages the JAR.
2. Eclipse Temurin 21 JRE Alpine runs only the packaged artifact.
3. The container exposes port `8080`.

Build and run the full environment from the repository root:

```bash
docker compose up --build
```

## Production Checklist

- Do not commit database passwords or JWT signing keys.
- Rotate the existing exposed development secrets before deployment.
- Use a dedicated least-privilege database user.
- Set a strong, unique Base64 JWT secret through secret management.
- Limit allowed CORS origins to real production frontend origins.
- Use TLS and a reverse proxy or gateway in production.