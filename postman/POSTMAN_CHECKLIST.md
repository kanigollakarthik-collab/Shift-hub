# Postman Verification Checklist — Volunteer Shift Hub (Lab 02)

Use [Volunteer_Shift_Hub.postman_collection.json](./Volunteer_Shift_Hub.postman_collection.json) against a running instance backed by PostgreSQL (`volunteer_shift_hub`).

## 1. Prerequisites
- [ ] PostgreSQL database `volunteer_shift_hub` created locally and configured via `DB_URL`/`DB_USERNAME`/`DB_PASSWORD` or `src/main/resources/application-local.properties`.
- [ ] Application started via `./mvnw spring-boot:run` (`mvnw.cmd spring-boot:run` on Windows) on `http://localhost:8080`.
- [ ] Imported `postman/Volunteer_Shift_Hub.postman_collection.json` with `baseUrl` = `http://localhost:8080`.

## 2. OrganizerProfile Module (`01 - Organizer Profiles`)
- [ ] `GET /api/profiles` initially returns `200 OK` with an array (`[]` on an empty table).
- [ ] `POST /api/profiles` creates `River Cleanup Collective` (`river-team@example.test`) and returns `201 Created` with `id`, `organizationName`, `email`, `mission`, `causes`, `createdAt`, and `updatedAt`.
- [ ] `POST /api/profiles` creates a second profile (`Harbor Watch Volunteers`) with `201 Created`.
- [ ] `GET /api/profiles/{id}` returns `200 OK` with DTO fields.
- [ ] `PUT /api/profiles/{id}` returns `200 OK`, replaces all editable fields (`organizationName`, `email`, `mission`, `causes`), preserves `id` and `createdAt`, and updates `updatedAt`.
- [ ] `PATCH /api/profiles/{id}` with explicit `null` values (`"mission": null`, `"causes": null`) returns `200 OK`, updates only non-null supplied fields, and leaves explicit-null/omitted fields untouched (`"causes": []` clears tags).
- [ ] `GET /api/profiles/search?tag=ENVIRONMENT` returns `200 OK` with distinct matching profiles case-insensitively.
- [ ] `GET /api/profiles/search?tag=nonexistent-tag` returns `200 OK` with `[]`.

## 3. VolunteerShift Module (`02 - Volunteer Shifts`)
- [ ] `POST /api/listings` creates `Riverside sorting shift` linked to `profile1Id` and returns `201 Created` with `id`, `title`, `description`, `causeTags`, `ownerId`, `ownerOrganizationName`, `createdAt`, and `updatedAt`.
- [ ] `GET /api/listings` and `GET /api/listings/{id}` return `200 OK` with DTO fields.
- [ ] `PUT /api/listings/{id}` returns `200 OK` and replaces full editable state while preserving `id` and `createdAt`.
- [ ] `PATCH /api/listings/{id}` with explicit `null` values updates only supplied non-null fields and preserves the rest.
- [ ] `GET /api/listings/search?tag=CleanUp` returns `200 OK` matching case-insensitively without duplicates.
- [ ] `GET /api/listings/search?tag=nonexistent-tag` returns `200 OK` with `[]`.
- [ ] `GET /api/listings/by-owner/{ownerId}` returns `200 OK` with listings for `profile1Id` and `200 OK` with `[]` for `profile2Id` (existing owner with zero shifts).

## 4. Error Handling & Restart Persistence (`03 - Error Cases & Persistence`)
- [ ] Duplicate `email` on `POST` or `PUT` (`RIVER-TEAM@example.test`) returns `409 Conflict`.
- [ ] Blank required fields, invalid email, blank `tag` query parameter, or non-numeric path ID returns `400 Bad Request`.
- [ ] Missing profile ID, missing listing ID, unknown `ownerId` on shift create/update, and unknown `ownerId` on `GET /api/listings/by-owner/999999` return `404 Not Found`.
- [ ] Stop and restart the Spring Boot application, then rerun the post-restart `GET` checks to confirm `River Cleanup Collective` and `Riverside sorting shift` persist in PostgreSQL.
