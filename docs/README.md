# DevConnect API — Lab 01 Documentation

- **Group:** Group B (Starter: `ayushsharmasst/DevConnectGroupB`)
- **Stack:** Spring Boot 4.1.2, Java 17, Spring Web MVC, Spring Data JPA, PostgreSQL, Jakarta Validation

## 1. Local Setup & Database Configuration

Database credentials are **not** hardcoded in `src/main/resources/application.properties`; they are read from environment variables with safe local defaults:

- `DB_URL` (default: `jdbc:postgresql://localhost:5432/devconnect`)
- `DB_USERNAME` (default: `postgres`)
- `DB_PASSWORD` (default: empty)
- `SERVER_PORT` (default: `8080`)

### Run locally

1. Ensure PostgreSQL is running and create the database:
   ```bash
   createdb devconnect
   ```
2. Start the application with your local database credentials:
   ```bash
   DB_URL=jdbc:postgresql://localhost:5432/devconnect \
   DB_USERNAME=<your_pg_user> \
   DB_PASSWORD=<your_pg_password> \
   ./mvnw spring-boot:run
   ```
3. Verify health:
   ```bash
   curl http://127.0.0.1:8080/health
   ```

## 2. API Endpoints

### Health
| Method | Path | Description | Status Codes |
|---|---|---|---|
| `GET` | `/health` | Health check | `200` |
| `GET` | `/api/v1/status` | Service status | `200` |

### Developers (`/api/v1/developers`)
| Method | Path | Description | Request Body | Response DTO | Status Codes |
|---|---|---|---|---|---|
| `POST` | `/api/v1/developers` | Create a developer | `CreateDeveloperRequestDTO` | `DeveloperResponseDTO` | `201`, `400`, `409` |
| `GET` | `/api/v1/developers` | List all developers | — | `List<DeveloperResponseDTO>` | `200` |
| `GET` | `/api/v1/developers/{id}` | Get developer by ID | — | `DeveloperResponseDTO` | `200`, `404` |
| `GET` | `/api/v1/developers/search?skill={name}` | Search developers by skill (returns all if `skill` omitted/blank) | — | `List<DeveloperResponseDTO>` | `200` |
| `PUT` | `/api/v1/developers/{id}` | Full replacement update of a developer | `UpdateDeveloperRequestDTO` | `DeveloperResponseDTO` | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of a developer | `PatchDeveloperRequestDTO` | `DeveloperResponseDTO` | `200`, `400`, `404`, `409` |

### Projects (`/api/v1/projects`)
| Method | Path | Description | Request Body | Response DTO | Status Codes |
|---|---|---|---|---|---|
| `POST` | `/api/v1/projects` | Create a project for an existing developer | `CreateProjectRequestDTO` | `ProjectResponseDTO` | `201`, `400`, `404` |
| `GET` | `/api/v1/projects` | List all projects | — | `List<ProjectResponseDTO>` | `200` |
| `GET` | `/api/v1/projects/{id}` | Get project by ID | — | `ProjectResponseDTO` | `200`, `404` |
| `GET` | `/api/v1/projects/search?skill={name}` | Search projects by tech stack skill (returns all if `skill` omitted/blank) | — | `List<ProjectResponseDTO>` | `200` |
| `GET` | `/api/v1/projects/developers/{id}` | List all projects owned by developer `{id}` | — | `List<ProjectResponseDTO>` | `200`, `404` |
| `PUT` | `/api/v1/projects/{id}` | Full replacement update of a project | `UpdateProjectRequestDTO` | `ProjectResponseDTO` | `200`, `400`, `404` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update of a project | `PatchProjectRequestDTO` | `ProjectResponseDTO` | `200`, `400`, `404` |
| `DELETE` | `/api/v1/projects/{id}` | Delete a project by ID | — | `ProjectResponseDTO` | `200`, `404` |

## 3. DTO Contracts & Update Semantics

### `SkillDTO`
Used inside developer `skills` and project `techStack` arrays:
- `skillId` (`Long`, optional): Resolves an existing skill by ID (`404` if unknown).
- `name` (`String`, required when `skillId` is omitted): Case-insensitive lookup; creates a new `Skills` record if not yet present.
- `category` (`String`, optional): Category assigned when creating a new skill (defaults to `"General"`).

### Developer DTOs
- **`CreateDeveloperRequestDTO`**: `name` (required, 2–100 chars), `email` (required, unique), `phoneNumber` (required, unique, 7–20 phone chars), `bio` (required, max 2000), `city` (optional, max 100), `yearsOfExperience` (required integer 0–60), `gitHubUrl` (optional GitHub username `^[a-zA-Z0-9]([a-zA-Z0-9-]{0,37}[a-zA-Z0-9])?$`, unique), `linkedInUrl` (optional, max 255, unique), `skills` (`List<SkillDTO>`).
- **`UpdateDeveloperRequestDTO` (`PUT`)**: Replaces all mutable profile fields (`name`, `email`, `phoneNumber`, `bio`, `city`, `yearsOfExperience`, `gitHubUrl`, `linkedInUrl`, `skills`) while preserving server-managed `id` and `createdAt`.
- **`PatchDeveloperRequestDTO` (`PATCH`)**: Uses setter-tracked field presence flags:
  - **Omitted fields** remain unchanged.
  - **Explicit `null` on nullable fields** (`bio`, `city`, `yearsOfExperience`, `gitHubUrl`, `linkedInUrl`, `skills`) clears the stored value (`null`, or empty list for `skills`).
  - **Explicit `null` (or blank string) on required fields** (`name`, `email`, `phoneNumber`) is rejected with `400 Bad Request`.
- **`DeveloperResponseDTO`**: `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `skills` (`List<SkillDTO>`), `activeProjectCount`, `linkedInUrl`, `gitHubUrl`, `yearsOfExperience`, `createdAt`, `updatedAt`.
- **`DeveloperSummaryDTO`**: Bounded owner summary (`id`, `name`, `email`) embedded in `ProjectResponseDTO` to prevent recursive entity serialization.
- **`ErrorResponseDTO`**: Standard error payload contract (`status`, `error`, `message`, `path`, `timestamp`, optional `errors` field map).

### Project DTOs
- **`CreateProjectRequestDTO`**: `developerId` (required existing developer ID), `title` (required, 2–200), `description` (required, max 5000), `status` (optional enum `OPEN | IN_PROGRESS | COMPLETED | CANCELLED`, defaults to `OPEN`), `techStack` (`List<SkillDTO>`), `githubUrl` (optional), `deployedUrl` (optional).
- **`UpdateProjectRequestDTO` (`PUT`)**: Replaces `title`, `description`, `status` (required), `githubUrl`, `deployedUrl`, and `techStack`, preserving `id` and `createdAt`. If `developerId` is provided, reassigns ownership (`404` if developer not found); if omitted, retains the existing owner.
- **`PatchProjectRequestDTO` (`PATCH`)**: Uses setter-tracked field presence flags:
  - **Omitted fields** remain unchanged.
  - **Explicit `null` on nullable fields** (`githubUrl`, `deployedUrl`, `techStack`) clears the stored value (`null`, or empty list for `techStack`).
  - **Explicit `null` (or blank string) on required fields** (`developerId`, `title`, `description`, `status`) is rejected with `400 Bad Request`.
- **`ProjectResponseDTO`**: `id`, `developerId`, `owner` (`DeveloperSummaryDTO`), `title`, `description`, `status`, `techStack` (`List<SkillDTO>`), `githubUrl`, `deployedUrl`, `createdAt`, `updatedAt`.

## 4. Verification Performed

All checks were executed locally against PostgreSQL (`devconnect`):
- `./mvnw test-compile` and `./mvnw test` (`DevConnectApplicationTests.contextLoads()`) passed.
- Created, retrieved (`GET /{id}`), and listed (`GET`) records for both Developer and Project modules (`201`, `200`).
- Verified duplicate conflict (`409 Conflict`) on duplicate developer email and `404 Not Found` for unknown developer and project IDs.
- Verified full replacement (`PUT`) preserved `id` and `createdAt` while replacing mutable fields and skills.
- Verified partial updates (`PATCH`) kept omitted fields unchanged, cleared nullable fields (`bio`, `deployedUrl`) on explicit `null`, and returned `400 Bad Request` on explicit `null` for required fields (`name`, `title`).
- Verified skill search (`GET /search?skill=...`) for matching skills (case-insensitive, deduplicated) and non-matching skills (`[]`).
- Verified `GET /api/v1/projects/developers/{id}` returned projects owned by the developer and `404` for an unknown developer ID.
- Restarted the Spring Boot application and re-queried created/updated records to confirm persistence in PostgreSQL across restarts.
- Verified `DELETE /api/v1/projects/{id}` deleted the project and returned its `ProjectResponseDTO`.
- Postman collection included at [`DevConnect.postman_collection.json`](../DevConnect.postman_collection.json).

## 5. Incomplete Work

None. All required Developer and Project endpoints, DTO contracts, service logic, and repository queries are complete.
