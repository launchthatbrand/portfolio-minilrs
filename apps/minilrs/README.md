# MiniLRS

MiniLRS is a self-hostable xAPI `1.0.3` Learning Record Store packaged as one application:

- Spring Boot `3` backend (`/xapi/**`, `/api/**`)
- Vite + React dashboard served as static files from the same JAR
- PostgreSQL with Flyway migrations
- One `docker compose up` local deployment

## xAPI Primer

xAPI (Experience API) stores learning experiences as **statements**:

```json
{
  "actor": { "mbox": "mailto:learner@example.com" },
  "verb": { "id": "https://w3id.org/xapi/adl/verbs/completed" },
  "object": { "id": "https://example.com/course/lesson-1" }
}
```

MiniLRS stores statements and related state/profile documents, then exposes analytics and credential management for portfolio demonstration.

## Project Layout

```txt
apps/minilrs/
  frontend/           # Vite + React dashboard source
  backend/            # Spring Boot + Flyway + Security + xAPI APIs
  Dockerfile          # multi-stage frontend + backend image
  docker-compose.yml  # local db + lrs runtime
```

## Quickstart (Local)

### Requirements

- Node `22`
- pnpm `10+`
- Java `21`
- Maven `3.9+`
- Docker (optional for compose flow)

### Run with local tools

```bash
# from repository root
pnpm --dir apps/minilrs/frontend install
pnpm --dir apps/minilrs/frontend build
cd apps/minilrs/backend
mvn spring-boot:run
```

Frontend UI is served from the backend at [http://localhost:8080](http://localhost:8080).

### Run with Docker Compose

```bash
cd apps/minilrs
docker compose up --build
```

Then open:

- Dashboard: [http://localhost:8080](http://localhost:8080)
- Statements endpoint: [http://localhost:8080/xapi/statements](http://localhost:8080/xapi/statements)

## Credential Setup

On first boot, MiniLRS creates a bootstrap credential from environment variables:

- `LRS_ADMIN_NAME` (default `admin`)
- `LRS_ADMIN_SECRET` (default `changeme`)

Use these credentials as HTTP Basic auth:

```txt
username: admin
password: changeme
```

In the dashboard:

1. Open `Credentials`.
2. Create a new credential with scopes.
3. Copy the generated secret immediately (it is shown once).
4. Use that credential in the app header auth form or in xAPI client requests.

## Scope Model

- `statements:read`, `statements:write`
- `state:read`, `state:write`
- `profile:read`, `profile:write`
- `dashboard:read`
- `credentials:read`, `credentials:write`

## Endpoint Coverage Matrix

| Area | Endpoints |
|---|---|
| Statements | `POST`, `PUT`, `GET /xapi/statements` |
| Activity resources | `GET/PUT/POST/DELETE /xapi/activities/state`, `GET/PUT/POST/DELETE /xapi/activities/profile`, `GET /xapi/activities` |
| Agent resources | `GET /xapi/agents`, `GET/PUT/POST/DELETE /xapi/agents/profile` |
| About | `GET /xapi/about` returns `{"version":["1.0.3"]}` |
| Dashboard | `GET /api/dashboard/summary`, `GET /api/dashboard/top-verbs`, `GET /api/dashboard/statements` |
| Credentials | `GET/POST/DELETE /api/credentials` |

All responses include `X-Experience-API-Version: 1.0.3`.

## Conformance Testing

For formal interoperability testing, run a public xAPI test suite against your local endpoint:

- [ADL xAPI LRS Conformance Requirements](https://adl.gitbooks.io/xapi-lrs-conformance-requirements/content/)

Use `http://localhost:8080/xapi` as the target base URL and a credential with both read/write statement scopes.
