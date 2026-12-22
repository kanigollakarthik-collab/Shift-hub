# Volunteer Shift Hub — Lab 02

Spring Boot backend for **Volunteer Shift Hub** (`edu.sst.volunteershifthub`), providing a persisted directory of volunteer organizer profiles (`OrganizerProfile`) and the volunteer shift listings they publish (`VolunteerShift`).

## Tech Stack

- **Language:** Java 17
- **Framework:** Spring Boot `4.1.2` (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`)
- **Database:** PostgreSQL (`org.postgresql:postgresql`) with HikariCP and Hibernate ORM
- **Testing:** JUnit 5, Mockito, and Spring MockMvc (`spring-boot-starter-webmvc-test`)
- **Build Tool:** Apache Maven Wrapper (`./mvnw` / `mvnw.cmd`)

## Package Structure

```text
src/main/java/edu/sst/volunteershifthub/
├── VolunteerShiftHubApplication.java
├── controller/
│   ├── ControllerSupport.java
│   ├── OrganizerProfileController.java
│   └── VolunteerShiftController.java
├── dto/
│   ├── OrganizerProfileCreateRequest.java
│   ├── OrganizerProfileReplaceRequest.java
│   ├── OrganizerProfilePatchRequest.java
│   ├── OrganizerProfileResponse.java
│   ├── VolunteerShiftCreateRequest.java
│   ├── VolunteerShiftReplaceRequest.java
│   ├── VolunteerShiftPatchRequest.java
│   └── VolunteerShiftResponse.java
├── entity/
│   ├── OrganizerProfile.java
│   └── VolunteerShift.java
├── repository/
│   ├── OrganizerProfileRepository.java
│   └── VolunteerShiftRepository.java
└── service/
    ├── OrganizerProfileService.java
    ├── VolunteerShiftService.java
    └── ServiceValidationHelper.java
```

## Setup & PostgreSQL Database Instructions

### 1. Create the Database

Run in `psql` as a PostgreSQL superuser (such as `postgres`):

```sql
CREATE DATABASE volunteer_shift_hub OWNER devconnect_b;
GRANT ALL PRIVILEGES ON DATABASE volunteer_shift_hub TO devconnect_b;
```

*(If creating a dedicated database role instead of `devconnect_b`, create the role first and grant ownership of `volunteer_shift_hub`.)*

### 2. Configure Database Credentials

`src/main/resources/application.properties` imports optional local configuration and supports environment variable overrides:

```properties
spring.config.import=optional:classpath:application-local.properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/volunteer_shift_hub}
spring.datasource.username=${DB_USERNAME:devconnect_b}
spring.datasource.password=${DB_PASSWORD:}
```

Choose either option:

- **Option A — Gitignored Local Properties File:**
  Copy `src/main/resources/application-local.properties.example` to `src/main/resources/application-local.properties` and set your password:
  ```properties
  spring.datasource.url=jdbc:postgresql://localhost:5432/volunteer_shift_hub
  spring.datasource.username=devconnect_b
  spring.datasource.password=your_local_password
  ```

- **Option B — Environment Variables:**
  ```powershell
  $env:DB_URL = "jdbc:postgresql://localhost:5432/volunteer_shift_hub"
  $env:DB_USERNAME = "devconnect_b"
  $env:DB_PASSWORD = "your_local_password"
  ```

### 3. Run the Application & Tests

- **Start the API server** (`http://localhost:8080`, `spring.jpa.hibernate.ddl-auto=update`):
  ```cmd
  mvnw.cmd spring-boot:run
  ```
- **Run unit and controller slice tests (no database required):**
  ```cmd
  mvnw.cmd test -Dtest="OrganizerProfileServiceTest,VolunteerShiftServiceTest,OrganizerProfileControllerTest,VolunteerShiftControllerTest"
  ```
- **Run the full test suite including PostgreSQL integration tests** (requires `volunteer_shift_hub` database and configured credentials):
  ```cmd
  mvnw.cmd test
  ```

---

## API Reference & Endpoint Examples

### OrganizerProfile (`/api/profiles`)

| Method | Path | Query / Path Params | Status Codes |
| --- | --- | --- | --- |
| `POST` | `/api/profiles` | — | `201 Created`, `400`, `409` |
| `GET` | `/api/profiles` | — | `200 OK` (returns `[]` when empty) |
| `GET` | `/api/profiles/{id}` | `id` (`Long`) | `200 OK`, `400`, `404` |
| `PUT` | `/api/profiles/{id}` | `id` (`Long`) | `200 OK`, `400`, `404`, `409` |
| `PATCH` | `/api/profiles/{id}` | `id` (`Long`) | `200 OK`, `400`, `404`, `409` |
| `GET` | `/api/profiles/search` | `tag` (`String`, required) | `200 OK` (`[]` if no match), `400` |

**Create Organizer Profile (`POST /api/profiles`):**
```json
{
  "organizationName": "River Cleanup Collective",
  "email": "river-team@example.test",
  "mission": "Organizes riverside cleanups",
  "causes": ["environment"]
}
```
Response (`201 Created`):
```json
{
  "id": 1,
  "organizationName": "River Cleanup Collective",
  "email": "river-team@example.test",
  "mission": "Organizes riverside cleanups",
  "causes": ["environment"],
  "createdAt": "2026-12-22T17:45:00",
  "updatedAt": "2026-12-22T17:45:00"
}
```

### VolunteerShift (`/api/listings`)

| Method | Path | Query / Path Params | Status Codes |
| --- | --- | --- | --- |
| `POST` | `/api/listings` | — | `201 Created`, `400`, `404` |
| `GET` | `/api/listings` | — | `200 OK` (returns `[]` when empty) |
| `GET` | `/api/listings/{id}` | `id` (`Long`) | `200 OK`, `400`, `404` |
| `PUT` | `/api/listings/{id}` | `id` (`Long`) | `200 OK`, `400`, `404` |
| `PATCH` | `/api/listings/{id}` | `id` (`Long`) | `200 OK`, `400`, `404` |
| `GET` | `/api/listings/search` | `tag` (`String`, required) | `200 OK` (`[]` if no match), `400` |
| `GET` | `/api/listings/by-owner/{ownerId}` | `ownerId` (`Long`) | `200 OK` (`[]` if owner has no shifts), `400`, `404` |

**Create Volunteer Shift (`POST /api/listings`):**
```json
{
  "title": "Riverside sorting shift",
  "description": "Saturday 09:00 at the east entrance",
  "causeTags": ["cleanup"],
  "ownerId": 1
}
```
Response (`201 Created`):
```json
{
  "id": 1,
  "title": "Riverside sorting shift",
  "description": "Saturday 09:00 at the east entrance",
  "causeTags": ["cleanup"],
  "ownerId": 1,
  "ownerOrganizationName": "River Cleanup Collective",
  "createdAt": "2026-12-22T17:45:10",
  "updatedAt": "2026-12-22T17:45:10"
}
```

**Tag Search & Owner Lookup Examples:**
- `GET /api/profiles/search?tag=ENVIRONMENT` -> matches `"environment"` case-insensitively and returns each profile once.
- `GET /api/listings/search?tag=CleanUp` -> matches `"cleanup"` case-insensitively and returns each listing once.
- `GET /api/listings/by-owner/1` -> verifies owner `1` exists (`404` if missing), then returns owned listings (`[]` if none).

### Error Handling Rules

- **`400 Bad Request`:** Null/empty request body, blank required fields, blank tag entries, malformed `email`, blank/missing `tag` query parameter, or non-numeric path ID.
- **`404 Not Found`:** Missing profile ID, missing listing ID, unknown `ownerId` on shift create/update, or unknown `ownerId` on `/api/listings/by-owner/{ownerId}`.
- **`409 Conflict`:** Creating or updating a profile with a contact email that already belongs to another profile (checked case-insensitively via `findByEmailIgnoreCase`).

*(Per Lab 02 scope, authentication, pagination, and a global `@RestControllerAdvice` error handler are intentionally omitted; domain exceptions are mapped per controller via `ControllerSupport`.)*

---

## DTO & Persistence Design Decisions

1. **Separate Request/Response DTOs (`edu.sst.volunteershifthub.dto`):**
   - Separate `CreateRequest`, `ReplaceRequest`, `PatchRequest`, and `Response` classes keep JPA entities strictly inside the service and persistence layers and prevent infinite recursion or lazy-loading serialization issues.
   - `VolunteerShiftResponse` exposes flat `ownerId` and `ownerOrganizationName` rather than nesting a full `OrganizerProfile` graph.
2. **PUT vs. PATCH & Explicit `null` Handling:**
   - **`PUT` (`replace`):** Supplies the full editable state. Required fields (`organizationName`, `email`, `mission` for profiles; `title`, `description`, `ownerId` for shifts) must be non-null/non-blank. Omitting or passing `null`/`[]` for `causes` or `causeTags` clears all tags on that record. Generated `id` and `createdAt` are preserved; `updatedAt` is refreshed.
   - **`PATCH` (`patch`):** Changes only supplied non-null fields. **Explicit `null` or omitted fields leave existing values unchanged** (e.g., `{"organizationName": "New Name", "mission": null, "causes": null}` updates only `organizationName` and preserves `mission` and `causes`). Passing an empty array `[]` for `causes` or `causeTags` clears tags, while a non-empty array replaces them. Any supplied non-null string field must be non-blank (`400` otherwise).
3. **Tag Persistence & JPQL Search:**
   - `causes` (`OrganizerProfile`) and `causeTags` (`VolunteerShift`) are modeled with `@ElementCollection` backed by `LinkedHashSet<String>` in collection tables (`organizer_profile_causes` and `volunteer_shift_cause_tags`), keeping `edu.sst.volunteershifthub.entity` strictly focused on the two Lab 02 domain entities.
   - Inputs are trimmed and deduplicated case-insensitively on write, and queried via custom JPQL (`SELECT DISTINCT ... JOIN ... WHERE LOWER(...) = LOWER(:tag)`) with bound `@Param("tag")` parameters.

---

## Postman & Verification Status

- **Postman Collection:** [postman/Volunteer_Shift_Hub.postman_collection.json](./postman/Volunteer_Shift_Hub.postman_collection.json)
- **Request Checklist:** [postman/POSTMAN_CHECKLIST.md](./postman/POSTMAN_CHECKLIST.md)

### Observed Verification Results
- **Full Maven Test Suite (`mvnw.cmd test` against PostgreSQL 18.6 `volunteer_shift_hub`):**
  - `29` tests run, `0` failures, `0` errors, `0` skipped (`BUILD SUCCESS`).
  - Covers `OrganizerProfileControllerTest` (`7`), `VolunteerShiftControllerTest` (`5`), `OrganizerProfileServiceTest` (`8`), `VolunteerShiftServiceTest` (`7`), and `VolunteerShiftHubApplicationTests` (`2` live PostgreSQL + MockMvc integration tests).
- **Live HTTP & Restart Persistence Verification (`java -jar target/volunteershifthub-0.0.1-SNAPSHOT.jar` on `http://127.0.0.1:8080`):**
  - Verified `41/41` live HTTP checks across Boot 1 and Boot 2: empty list/search `200 OK` (`[]`), `201 Created` on creates, `PUT` full replacement, `PATCH` partial updates preserving explicit `null` fields, mixed-case distinct tag searches (`ENVIRONMENT`, `CleanUp`), `by-owner/{ownerId}` for owners with listings and zero listings (`[]`), `400`/`404`/`409` error handling, and post-restart retrieval of persisted `OrganizerProfile` and `VolunteerShift` records after restarting the JVM against PostgreSQL.
