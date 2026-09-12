# TulyDigital ERP

TulyDigital ERP is a full-stack ERP application with a Spring Boot API, a Next.js frontend, PostgreSQL, and pgAdmin.

## Project layout

- `backend/`: Spring Boot application and Gradle build
- `frontend/`: Next.js application exported as static files
- `postgres/init.sql`: database initialization script
- `config/`: runtime application and pgAdmin configuration
- `Dockerfile`: centralized multi-stage Docker build
- `docker-compose.yml`: local development stack
- `docker.env`: local Compose environment values

## Database migrations

Flyway is enabled in the backend. The existing `postgres/init.sql` is a legacy
PostgreSQL dump used only to create a new local database; it contains psql-only
`COPY ... FROM stdin` sections and is not a JDBC Flyway migration. Flyway uses
`baseline-on-migrate` at version `0` to adopt that existing schema.

Add all future schema changes as files under
`backend/src/main/resources/db/migration`, using names such as
`V1__add_example_column.sql`. Do not edit old migrations after they have run.

For a production database, provision the schema once, allow Flyway to create
`flyway_schema_history`, and deploy only versioned migrations from that point
forward. The Docker `postgres` volume must be recreated when changing the
initial dump:

```bash
docker compose --env-file docker.env down -v
docker compose --env-file docker.env up --build -d
```

## Requirements

- Docker Engine 24 or newer
- Docker Compose v2 or newer

The frontend and backend do not need Node.js or Java installed on the host when using Docker.

## Start the stack

Run these commands from the repository root:

```bash
docker compose --env-file docker.env up --build -d
```

The first build compiles the backend JAR and exports the frontend before starting the runtime containers.

## Services

| Service | URL | Purpose |
| --- | --- | --- |
| Frontend | http://localhost:3000 | Next.js static frontend served by Nginx |
| Backend | http://localhost:8080 | Spring Boot API |
| PostgreSQL | localhost:5432 | Application database |
| pgAdmin | http://localhost:5050 | Database administration |

The frontend uses `/api` for API requests. Nginx forwards those requests to the backend container, so the browser does not need a separate API hostname.

Log in to pgAdmin with `PGADMIN_EMAIL` and `PGADMIN_PASSWORD` from `docker.env`. The database server is preconfigured as `tulydb`.

## Useful commands

```bash
# Follow all service logs
docker compose --env-file docker.env logs -f

# Follow one service
docker compose --env-file docker.env logs -f backend

# Rebuild one service
docker compose --env-file docker.env up --build -d backend

# Stop the stack while keeping database data
docker compose --env-file docker.env down

# Stop the stack and delete database and pgAdmin data
docker compose --env-file docker.env down -v
```

## Configuration

Copy `docker.env.example` to `docker.env`, or create a local variant with the same variables, before starting the stack. At minimum, configure:

```env
POSTGRES_DB=tulydb
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres
POSTGRES_PORT=5432
BACKEND_PORT=8080
FRONTEND_PORT=3000
NEXT_PUBLIC_API_BASE_URL=/
PGADMIN_PORT=5050
PGADMIN_EMAIL=admin@pgadmin.com
PGADMIN_PASSWORD=pgadmin123
```

Do not commit production passwords or private keys. The values in `docker.env` are development defaults only.

## Data initialization

`postgres/init.sql` runs only when the PostgreSQL volume is created for the first time. To re-run it against a clean local database, remove the volumes with:

```bash
docker compose --env-file docker.env down -v
docker compose --env-file docker.env up --build -d
```

## Local development without Docker

Backend:

```bash
cd backend
./gradlew bootRun
```

Frontend:

```bash
cd frontend
npm install
npm run dev
```

When running the frontend outside Docker, set `NEXT_PUBLIC_API_BASE_URL` to the backend URL, for example `http://localhost:8080`.
