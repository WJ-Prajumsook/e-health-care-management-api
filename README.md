# E-Health Care Management API

A five-service **Quarkus** API for managing patients, doctors, appointments,
laboratory work and medications, with a React admin UI.

The services own their data through PostgreSQL schemas, version their schema
with **Flyway**, and authenticate every request with an **RS256 JWT**.

> **Status:** teaching/demo project. The engineering fundamentals (schema
> ownership, migrations, authentication, environment-driven config) are in
> place, but it is not certified for real patient data. See
> [SECURITY.md](SECURITY.md) for the remaining production checklist.

---

## Architecture

```
                      ┌───────────────────────────────┐
  React SPA  ────────► │  JWT (RS256) — verified by all │
  (e-hearthcare-       │  five services                 │
   management)         └───────────────┬───────────────┘
                                       │
        ┌──────────────┬───────────────┼───────────────┬──────────────┐
        ▼              ▼               ▼               ▼              ▼
  patient-service  doctor-service  appointment-   laboratory-    medication-
  :8080            :8081           service :8082  service :8083  service :8084
  /v1/patients     /v1/doctors     /v1/appoint... /v1/labs       /v1/medications
  /v1/medicshistory /v1/specs                     /v1/labtypes
        │              │               │               │              │
        ▼              ▼               ▼               ▼              ▼
   schema patient  schema doctor  schema appoint.  schema labo.   schema medication
        └──────────────┴─────────── PostgreSQL ─────┴──────────────┘
```

Each service is an independent Quarkus application with its own Flyway
migration set and its own PostgreSQL schema. No service writes another
service's schema.

## Layout

| Path | Contents |
| --- | --- |
| `patient-service/` | Patients and medical history |
| `doctor-service/` | Doctors and specializations |
| `appointment-service/` | Appointments |
| `laboratory-service/` | Laboratory orders and lab types |
| `medication-service/` | Medication orders |
| `e-hearthcare-management/` | React 18 + Syncfusion admin UI |
| `scripts/mint-dev-token.sh` | Mints local development JWTs |
| `docs/tutorial-legacy.md` | The original step-by-step tutorial (historical) |

## Security in one table

| Role | Permissions |
| --- | --- |
| `admin` | Full CRUD everywhere, including reference data (doctors, specializations, lab types). |
| `doctor` | Read all clinical data; write clinical data. No user management. |
| `patient` | Read only their own record, history, appointments, labs and medications. |

Detailed model, token format and the production checklist live in
[SECURITY.md](SECURITY.md).

## Configuration

Every service is configured through environment variables; nothing sensitive
lives in the repository.

| Variable | Required | Description |
| --- | --- | --- |
| `DB_HOST` | dev default `localhost` | PostgreSQL host |
| `DB_PORT` | dev default `5432` | PostgreSQL port |
| `DB_NAME` | dev default `ehealthcare` | Database name |
| `DB_USER` | **yes in prod** | Database user |
| `DB_PASSWORD` | **yes in prod** | Database password |
| `DB_SCHEMA` | no | Schema this service owns (per-service default) |
| `JWT_PUBLIC_KEY_LOCATION` | **yes in prod** | Path/URL of the public key used to verify tokens |
| `JWT_ISSUER` | dev default `ehealthcare-dev` | Required `iss` claim |
| `CORS_ORIGINS` | **yes in prod** | Comma-separated allowed browser origins |

`%prod` blocks deliberately have **no default** for the production-critical
variables: a production deployment that forgets one fails to start instead of
falling back to development values.

## Running locally

### 1. Database

```bash
cp .env.example .env
docker compose up -d          # PostgreSQL 16 on localhost:5432
```

Any PostgreSQL 13+ instance works; the only requirement is that `DB_USER` may
create schemas.

### 2. Services

Each service runs in its own terminal (or background job):

```bash
# port 8080
cd patient-service      && ./mvnw quarkus:dev
cd doctor-service       && ./mvnw quarkus:dev -Dquarkus.http.port=8081
cd appointment-service  && ./mvnw quarkus:dev -Dquarkus.http.port=8082
cd laboratory-service   && ./mvnw quarkus:dev -Dquarkus.http.port=8083
cd medication-service   && ./mvnw quarkus:dev -Dquarkus.http.port=8084
```

On first start Flyway creates the service's schema (for example
`patient.flyway_schema_history`) and runs `db/migration/V1__baseline.sql`.
Hibernate runs with `generation=none` and never touches the schema.

### 3. Token

```bash
TOKEN=$(./scripts/mint-dev-token.sh admin)

curl -H "Authorization: Bearer $TOKEN" \
     http://localhost:8080/ehealthcare/v1/patients
```

Without a token the same request returns `401`; a `patient` token for a
different patient id returns `403`.

### 4. Admin UI

```bash
cd e-hearthcare-management
npm ci
cp .env.example .env.local     # set the five service URLs
npm start                      # http://localhost:3000
```

Save a token in the browser before using the UI:

```js
localStorage.setItem('ehealthcare.authToken', '<paste-token-here>');
```

## API

All application routes are mounted under `/ehealthcare`. Every endpoint
requires a bearer token.

| Service | Base path | Endpoints |
| --- | --- | --- |
| Patient | `/ehealthcare/v1/patients` | `GET`, `GET /{id}`, `POST`, `PUT`, `DELETE /{id}` |
| Medical history | `/ehealthcare/v1/medicshistory` | `GET`, `GET /{id}`, `GET /patient/{id}`, `POST`, `PUT`, `DELETE /{id}` |
| Doctor | `/ehealthcare/v1/doctors` | `GET`, `GET /{id}`, `POST`, `PUT`, `DELETE /{id}` |
| Specialization | `/ehealthcare/v1/specs` | `GET`, `GET /{id}`, `GET /doctor/{id}`, `POST`, `PUT`, `DELETE /{id}` |
| Appointment | `/ehealthcare/v1/appointments` | `GET`, `GET /{id}`, `GET /doctor/{id}`, `GET /patient/{id}`, `POST`, `PUT`, `DELETE /{id}` |
| Laboratory | `/ehealthcare/v1/labs` | `GET`, `GET /{id}`, `GET /doctor/{id}`, `GET /patient/{id}`, `POST`, `PUT`, `DELETE /{id}` |
| Lab types | `/ehealthcare/v1/labtypes` | `GET`, `GET /{id}`, `POST`, `PUT`, `DELETE /{id}` |
| Medication | `/ehealthcare/v1/medications` | `GET`, `GET /{id}`, `GET /doctor/{id}`, `GET /patient/{id}`, `POST`, `PUT`, `DELETE /{id}` |

OpenAPI is available in dev mode at
`http://localhost:8080/q/openapi`.

## Database migrations

* Tool: **Flyway**, `quarkus.flyway.migrate-at-start=true`.
* One schema per service (`patient`, `doctor`, `appointment`, `laboratory`,
  `medication`), created automatically (`create-schemas=true`).
* Migrations live in `<service>/src/main/resources/db/migration/`.
* To change the schema, add a new migration (`V2__...sql`). Never edit an
  applied migration; never re-enable `hibernate-orm.database.generation` in any
  environment (that is how the original code silently wiped data).

### Why a `hibernate_sequence`?

`PanacheEntity` uses `GenerationType.AUTO`, which Hibernate maps to a
sequence. The baseline migration creates `hibernate_sequence` inside the
service's schema so Hibernate can allocate ids without owning the DDL.

## Tests

```bash
cd patient-service && ./mvnw test
```

Tests use **Testcontainers**, so a working Docker daemon is required. They
start a disposable PostgreSQL, run the same Flyway migrations and exercise the
API as an authenticated `admin`; `AuthorizationTest` additionally covers
`401`, `403` and patient-scoped access.

`./mvnw verify -Dnative` additionally runs the `*IT` integration tests against
the packaged application.

## Hardening history

This branch fixes the four blockers found during review:

1. **Data loss / shared schema** — `drop-and-create` replaced by Flyway
   migrations and per-service schemas; Hibernate no longer owns the DDL.
2. **No authentication or authorisation** — RS256 JWT verification,
   `@RolesAllowed` on every resource and row-level patient scoping.
3. **Committed credentials and infrastructure addresses** — all configuration
   moved to environment variables; `%prod` requires explicit values; the SPA
   reads its API URLs from `REACT_APP_*` variables.
4. **Path/API documentation drift** — the `/ehealthcare` prefix is now
   documented, and the one stale `/api/v1` reference in the UI was removed.

## Known gaps

Deliberately left for follow-up work (see the review notes):

* no pagination on collection endpoints;
* N+1 queries in patient (`medicalhistory`) and doctor (`specialization`) lookups;
* timestamps stored as `String` instead of `Instant`;
* no bean validation (`@Valid`, `@NotNull`);
* no health probes, metrics or audit logging;
* five copies of the shared plumbing (poms, base entity, error mapper,
  `AccessGuard`) — a `common` module is the obvious next refactor.
