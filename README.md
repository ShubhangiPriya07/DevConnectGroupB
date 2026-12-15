# DevConnect Group B — Lab 01

Spring Boot REST API for managing developer profiles and projects. The API uses request/response DTOs, Spring Data JPA and PostgreSQL.

## Technologies and prerequisites

- Java 17
- PostgreSQL
- Maven (or the included Maven Wrapper)
- Spring Boot, Spring Web MVC, Spring Data JPA, Jakarta Validation

## Setup and database

Create a local PostgreSQL role and database. For example, connect with an administrator account and run:

```sql
CREATE ROLE devconnect_b LOGIN PASSWORD 'replace-with-your-local-password';
CREATE DATABASE devconnectB OWNER devconnect_b;
```

The configured JDBC URL is `jdbc:postgresql://localhost:5432/devconnectB`. `DB_PASSWORD` is required; set it in the shell before starting the application. `DB_USERNAME` is optional and defaults to `devconnect_b`.

PowerShell:

```powershell
$env:DB_USERNAME = "devconnect_b"
$env:DB_PASSWORD = Read-Host "Database password"
```

The application uses `spring.jpa.hibernate.ddl-auto=update` to update the local schema on startup.

## Run

From the repository root:

```powershell
.\mvnw.cmd spring-boot:run
```

The server listens on port `8080`.

Run tests with:

```powershell
.\mvnw.cmd test
```

The context-load test requires a reachable PostgreSQL database and valid credentials.

## API

All module endpoints return DTOs. Empty list results use `204 No Content`; successful create requests return `201 Created`; other successful reads and updates return `200 OK`.

### Developer endpoints

Base path: `/api/v1/developers`

| Method | Path | Parameters / body |
|---|---|---|
| `POST` | `/api/v1/developers` | Create request body |
| `GET` | `/api/v1/developers` | None |
| `GET` | `/api/v1/developers/{id}` | Path variable `id` |
| `PUT` | `/api/v1/developers/{id}` | Path variable `id`; full create-shaped request body |
| `PATCH` | `/api/v1/developers/{id}` | Path variable `id`; partial request body |
| `GET` | `/api/v1/developers/search?skill={skill}` | Required query parameter `skill` |

Developer create and PUT request fields:

- Required: `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`
- Optional: `city`, `gitHubUrl`, `linkedInUrl`, `skills` (string array)

Example create or full-update body:

```json
{
  "name": "Jordan Lee",
  "email": "jordan.lee@example.com",
  "phoneNumber": "+14155552671",
  "bio": "Backend developer building collaborative tools.",
  "city": "San Francisco",
  "yearsOfExperience": 5,
  "gitHubUrl": "https://github.com/jordan-lee",
  "linkedInUrl": "https://www.linkedin.com/in/jordan-lee",
  "skills": ["Java", "Spring Boot", "PostgreSQL"]
}
```

Example partial-update body:

```json
{
  "city": "Oakland",
  "skills": ["Java", "PostgreSQL"]
}
```

Developer response fields: `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills`, `createdAt`, and `updatedAt`.

### Project endpoints

Base path: `/api/v1/projects`

| Method | Path | Parameters / body |
|---|---|---|
| `POST` | `/api/v1/projects` | Create request body |
| `GET` | `/api/v1/projects` | None |
| `GET` | `/api/v1/projects/{id}` | Path variable `id` |
| `PUT` | `/api/v1/projects/{id}` | Path variable `id`; full-update request body |
| `PATCH` | `/api/v1/projects/{id}` | Path variable `id`; partial request body |
| `GET` | `/api/v1/projects/search?skill={skill}` | Required query parameter `skill` |
| `GET` | `/api/v1/projects/developer/{developerId}` | Path variable `developerId`; returns projects owned by that developer |

Project create fields: required `title`, `description`, `ownerId`; optional `status`, `skills` (string array). Status defaults to `OPEN`. Allowed values are `OPEN`, `IN_PROGRESS`, `COMPLETED`, and `CANCELLED`.

Project PUT fields: required `title`, `description`, `ownerId`, `status`; optional `skills`.

Example create or full-update body:

```json
{
  "title": "Community Events API",
  "description": "A REST API for organizing local developer events.",
  "ownerId": 1,
  "status": "OPEN",
  "skills": ["Java", "Spring Boot", "PostgreSQL"]
}
```

Example partial-update body:

```json
{
  "status": "IN_PROGRESS",
  "skills": ["Java", "PostgreSQL"]
}
```

Project response fields: `id`, `title`, `description`, `status`, `ownerId`, `ownerName`, `skills`, `createdAt`, and `updatedAt`.

## Updates, validation, and errors

- For both PATCH endpoints, omitted fields and explicit JSON `null` values leave stored values unchanged. An empty `skills` array clears the skill associations.
- For PUT, omitted `skills` are treated as an empty list and clear existing skills.
- Developer create/PUT requires a nonblank 2–100 character name, valid email, phone number of 10–15 digits (optional leading `+`), nonblank bio (up to 2,000 characters), and experience from 0 to 60. Optional city is limited to 100 characters; GitHub and LinkedIn fields must be profile URLs, with LinkedIn limited to 255 characters.
- Developer PATCH applies those field checks to supplied values; name must be nonblank and at most 100 characters, bio nonblank and at most 2,000 characters, experience from 0 to 60, and skill names nonblank.
- Project titles must be nonblank and at most 200 characters; descriptions must be nonblank and at most 4,000 characters. Create requires an owner ID; PUT also requires status. Owner IDs must resolve to existing developers. Project skill names cannot be blank.
- Project PATCH validates supplied title/description lengths and nonblank values, requires a positive whole-number owner ID when supplied, accepts only `OPEN`, `IN_PROGRESS`, `COMPLETED`, or `CANCELLED` as status, and rejects blank skill names.
- Missing Developer or Project records return `404 Not Found`; duplicate Developer fields or duplicate project titles for the same owner return `409 Conflict`; invalid request values return `400 Bad Request`.
- Validation responses contain field-to-message entries. Other handled errors return a JSON object with an `error` message.
