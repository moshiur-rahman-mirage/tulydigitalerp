# TulyDigital ERP

TulyDigital ERP is a full-stack ERP application with a Spring Boot API, a Next.js frontend, PostgreSQL, and pgAdmin.

## Project layout

- `backend/`: Spring Boot application and Gradle build
- `frontend/`: Next.js application exported as static files
- `postgres/init.sql`: database initialization script
- `config/`: pgAdmin server configuration
- `Dockerfile`: centralized multi-stage Docker build
- `docker-compose.yml`: local development stack
- `docker.env`: local Compose environment values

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

## Runtime profiles

The backend keeps shared settings in `application.properties` and selects environment-specific settings with Spring profiles:

- `local`: local PostgreSQL and disk uploads; the default for `bootRun`
- `docker`: the Compose PostgreSQL service and disk uploads; selected by Compose
- `awscloud`: S3 storage settings; configured by `awscloud.properties` and combined with `prod` for EC2

For AWS deployment, set `SPRING_PROFILES_ACTIVE=prod,awscloud`, `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `CORS_ALLOWED_ORIGINS`, `S3_BUCKET`, and `AWS_REGION`. The AWS SDK uses its default credential chain, so prefer an EC2 instance profile; environment credentials are also supported outside EC2. `S3_PREFIX`, `S3_ENDPOINT`, and `S3_PATH_STYLE_ACCESS` are optional.

Production on EC2 should activate `prod,awscloud`, provide the datasource and `CORS_ALLOWED_ORIGINS` environment variables, and attach an IAM instance profile with least-privilege access to the configured bucket. Do not set static AWS access keys on EC2.

Set `JWT_SECRET` to a Base64-encoded random key of at least 32 bytes in each environment. Local `bootRun` also requires `SPRING_DATASOURCE_PASSWORD`; Docker gets its datasource password from `docker.env`. Set `LICENSE_SIGNING_PRIVATE_KEY` (Base64-encoded PKCS#8 RSA key) only in the environment that generates licenses; keep it in a secret manager or protected environment variable, never in source control. The matching license verification public key must remain available to deployed application instances.

## Local development without Docker

Backend:

```bash
cd backend
./gradlew bootRun
```

`bootRun` defaults to the `local` profile. To run production settings with S3, use `./gradlew bootRun -Pprofile='prod,awscloud'` or set `SPRING_PROFILES_ACTIVE=prod,awscloud`.

Frontend:

```bash
cd frontend
npm install
npm run dev
```

When running the frontend outside Docker, set `NEXT_PUBLIC_API_BASE_URL` to the backend URL, for example `http://localhost:8080`.
