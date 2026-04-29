---
name: MiniLRS Portfolio Build
overview: Build a self-hostable xAPI 1.0.3 Learning Record Store inside the monorepo at `apps/minilrs` — a Java 21 / Spring Boot 3 backend that also serves a Vite + React analytics dashboard as static files. Single JAR, single container, one `docker compose up`.
todos:
  - id: scaffold-frontend
    content: Scaffold Vite + React app at apps/minilrs/frontend with shadcn/ui, recharts, react-router-dom, and typed api.ts fetch wrappers
    status: pending
  - id: build-dashboard-pages
    content: Build DashboardPage, StatementsPage, and CredentialsPage in the Vite frontend
    status: pending
  - id: scaffold-backend
    content: Scaffold Spring Boot 3 Maven project at apps/minilrs/backend with pom.xml (Java 21, Spring Web, Security, Data JPA, Flyway, Postgres, Springdoc, exec-maven-plugin)
    status: pending
  - id: flyway-schema
    content: Write Flyway migrations V1__init.sql and V2__indexes.sql (statements JSONB, credentials, activity_state tables)
    status: pending
  - id: domain-and-entities
    content: Implement domain classes (Statement, Actor, Verb, XApiObject, Result, Context) and JPA entities
    status: pending
  - id: statement-api
    content: "Implement StatementController: POST, PUT, GET /xapi/statements with full xAPI 1.0.3 filter support and version header"
    status: pending
  - id: auxiliary-apis
    content: Implement ActivityController, AgentController, AboutController (/xapi/activities/*, /xapi/agents/*, /xapi/about)
    status: pending
  - id: security
    content: Implement Spring Security BasicAuth with lrs_credentials table and scope-based endpoint guards
    status: pending
  - id: dashboard-api
    content: Implement DashboardController and CredentialController (/api/dashboard/*, /api/credentials/*)
    status: pending
  - id: maven-vite-integration
    content: Configure exec-maven-plugin and maven-resources-plugin to build Vite and copy dist/ into resources/static/ before JAR packaging
    status: pending
  - id: dockerfile
    content: "Write multi-stage Dockerfile: Node (Vite build) -> Maven (JAR) -> JRE runtime"
    status: pending
  - id: docker-compose
    content: Write docker-compose.yml wiring postgres and the single lrs container
    status: pending
  - id: readme
    content: "Write README.md: project overview, xAPI primer, quickstart, credential setup, conformance test link"
    status: pending
isProject: false
---

# MiniLRS — xAPI Learning Record Store

## Architecture

```mermaid
flowchart TB
    subgraph clients [xAPI Clients]
        SCORM["SCORM / cmi5 Course"]
        LTI["LTI Tool"]
        SIM["Simulation / Game"]
    end

    subgraph minilrs [apps/minilrs — single container :8080]
        subgraph springboot [Spring Boot 3]
            xAPI["xAPI REST API\n/xapi/**"]
            DashAPI["Dashboard API\n/api/dashboard/**"]
            CredAPI["Credentials API\n/api/credentials/**"]
            Static["Static Resource Handler\n/ serves Vite dist/"]
            Security["Spring Security\nBasicAuth + Scopes"]
            Service["StatementService\nActivityService\nCredentialService"]
            JPA["Spring Data JPA\n+ Flyway"]
        end
        DB[("PostgreSQL")]
    end

    subgraph vitebuild [Vite Build — compile time]
        ViteSrc["frontend/src/"]
        ViteDist["dist/ copied into\nresources/static/"]
        ViteSrc --> ViteDist
    end

    clients -->|"POST /xapi/statements"| xAPI
    xAPI --> Security --> Service --> JPA --> DB
    DashAPI --> Service
    Browser["Browser"] -->|"GET /"| Static
    Browser -->|"GET /api/**"| DashAPI
    ViteDist -.->|"Maven resources:copy-resources"| Static
```

## Project Structure

```
apps/minilrs/
  frontend/                         # Vite + React (built first, output copied into backend)
    src/
      App.tsx
      pages/
        DashboardPage.tsx           # Summary stats + top verbs chart
        StatementsPage.tsx          # Paginated live statement feed
        CredentialsPage.tsx         # Create / revoke LRS credentials
      lib/
        api.ts                      # Typed fetch wrappers for /api/**
    vite.config.ts
    package.json
  backend/                          # Spring Boot (Maven, Java 21)
    src/
      main/
        java/com/minilrs/
          config/                   # SecurityConfig, SwaggerConfig, WebMvcConfig
          controller/               # StatementController, ActivityController,
          |                         #   AgentController, AboutController, DashboardController
          domain/                   # Statement, Actor, Verb, XApiObject, Result, Context
          entity/                   # StatementEntity, CredentialEntity, ActivityStateEntity
          repository/               # StatementRepository, CredentialRepository, etc.
          service/                  # StatementService, ActivityService, CredentialService
          security/                 # ScopeAwareBasicAuthFilter
        resources/
          static/                   # Vite dist/ is copied here by Maven before compile
          db/migration/             # V1__init.sql, V2__indexes.sql
          application.yml
    pom.xml                         # exec-maven-plugin runs `pnpm build` in frontend/
    Dockerfile                      # Multi-stage: Node build + Maven build + JRE runtime
  docker-compose.yml
  README.md
```

## Build Pipeline — How the Single JAR Works

Maven orchestrates both builds via `exec-maven-plugin`:

```xml
<!-- pom.xml — generate-resources phase -->
<plugin>
  <groupId>org.codehaus.mojo</groupId>
  <artifactId>exec-maven-plugin</artifactId>
  <executions>
    <execution>
      <phase>generate-resources</phase>
      <goals><goal>exec</goal></goals>
      <configuration>
        <executable>pnpm</executable>
        <arguments><argument>build</argument></arguments>
        <workingDirectory>${project.basedir}/../frontend</workingDirectory>
      </configuration>
    </execution>
  </executions>
</plugin>

<!-- Copy Vite dist into Spring Boot static resources -->
<plugin>
  <artifactId>maven-resources-plugin</artifactId>
  <executions>
    <execution>
      <phase>generate-resources</phase>
      <goals><goal>copy-resources</goal></goals>
      <configuration>
        <outputDirectory>${project.basedir}/src/main/resources/static</outputDirectory>
        <resources>
          <resource><directory>../frontend/dist</directory></resource>
        </resources>
      </configuration>
    </execution>
  </executions>
</plugin>
```

Result: `mvn package` produces a single fat JAR that serves both the API and the React app.

## Dockerfile — Multi-Stage

```dockerfile
# Stage 1: Node — build Vite frontend
FROM node:22-alpine AS frontend
WORKDIR /app/frontend
COPY frontend/package.json frontend/pnpm-lock.yaml ./
RUN npm i -g pnpm && pnpm install --frozen-lockfile
COPY frontend/ .
RUN pnpm build

# Stage 2: Maven — build Spring Boot JAR (Vite dist already present)
FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /app/backend
COPY backend/pom.xml .
RUN mvn dependency:go-offline -q
COPY backend/src ./src
COPY --from=frontend /app/frontend/dist ./src/main/resources/static
RUN mvn package -DskipTests -q

# Stage 3: Runtime — slim JRE
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=backend /app/backend/target/minilrs-*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
```

## Self-Hosting Story

```yaml
# docker-compose.yml
services:
  db:
    image: postgres:16-alpine
    environment: { POSTGRES_DB: lrs, POSTGRES_PASSWORD: changeme }
    volumes: ["pgdata:/var/lib/postgresql/data"]
  lrs:
    build: .
    ports: ["8080:8080"]
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://db:5432/lrs
      LRS_ADMIN_SECRET: changeme
    depends_on: [db]
volumes:
  pgdata:
```

`docker compose up` → dashboard at `http://localhost:8080`, xAPI endpoint at `http://localhost:8080/xapi/statements`.

## Backend — xAPI Endpoints

- `POST /xapi/statements` — store one or more statements, returns array of UUIDs
- `PUT /xapi/statements?statementId={uuid}` — idempotent, conflict-check on duplicate ID
- `GET /xapi/statements` — filtered by `agent`, `verb`, `activity`, `since`, `until`, `limit`, `offset`, `ascending`
- `GET /xapi/activities`, `GET /xapi/activities/state`, `GET /xapi/activities/profile`
- `GET /xapi/agents`, `GET /xapi/agents/profile`
- `GET /xapi/about` — returns `{"version": ["1.0.3"]}`
- All responses carry `X-Experience-API-Version: 1.0.3` header

## Database Schema (`V1__init.sql`)

```sql
CREATE TABLE lrs_statements (
  id UUID PRIMARY KEY,
  actor_mbox TEXT,
  verb_id TEXT NOT NULL,
  object_id TEXT NOT NULL,
  stored TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  registration UUID,
  payload JSONB NOT NULL
);
CREATE INDEX idx_stmt_verb ON lrs_statements(verb_id);
CREATE INDEX idx_stmt_actor ON lrs_statements(actor_mbox);
CREATE INDEX idx_stmt_stored ON lrs_statements(stored);

CREATE TABLE lrs_credentials (
  id UUID PRIMARY KEY,
  name TEXT NOT NULL,
  secret_hash TEXT NOT NULL,
  scopes TEXT NOT NULL,
  created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE lrs_activity_state (
  activity_id TEXT NOT NULL,
  agent_mbox TEXT NOT NULL,
  state_id TEXT NOT NULL,
  registration UUID,
  document JSONB,
  updated TIMESTAMPTZ DEFAULT NOW(),
  PRIMARY KEY (activity_id, agent_mbox, state_id)
);
```

## Frontend Pages

| Page        | Route          | Content                                                                            |
| ----------- | -------------- | ---------------------------------------------------------------------------------- |
| Dashboard   | `/`            | Total statements, unique learners, top verbs bar chart (recharts), completion rate |
| Statements  | `/statements`  | Paginated feed — actor / verb / object columns, click to expand raw JSON           |
| Credentials | `/credentials` | List credentials with scopes, create new (secret shown once), revoke               |

## What This Demonstrates to Academian

- **Spring Boot 3** — REST controllers, service layer, repository pattern, config beans
- **Spring Security** — credential-scoped BasicAuth, per-endpoint scope enforcement
- **Spring Data JPA + Flyway** — migration-first schema, native JSONB queries
- **xAPI 1.0.3 spec implementation** — reading and shipping against a published 1EdTech standard
- **Polyglot build pipeline** — Node/Vite frontend bundled into a Spring Boot JAR via Maven
- **Single-container self-hosting** — one JAR, one `docker compose up`, zero nginx
