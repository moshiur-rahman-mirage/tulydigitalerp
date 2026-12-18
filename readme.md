# TulyDigital ERP

TulyDigital ERP is a full-stack ERP application with a Spring Boot API, a Next.js frontend, PostgreSQL, and pgAdmin.

## Project layout

- `backend/`: Spring Boot application (modular monolith, see `backend/README.md`) and Gradle build
- `frontend/`: Next.js application exported as static files
- `postgres/init.sql`: database initialization script
- `config/`: pgAdmin server configuration
- `Dockerfile`: centralized multi-stage Docker build
- `docker-compose.yml`: local development stack
- `docker.env`: local Compose environment values

## Quick start (single command)

```bash
cp docker.env.example docker.env   # first time only, then edit the values
docker compose --env-file docker.env up --build -d
```

This builds the backend and frontend images and starts PostgreSQL, the backend, the frontend, and pgAdmin together. Open http://localhost:3000.

## Architecture

```
                         Host machine
 ┌──────────────────────────────────────────────────────────────────────┐
 │  Browser                                                             │
 │     │ http://localhost:${FRONTEND_PORT}                              │
 │     ▼                                                                │
 │ ┌──────────────────────┐  /api/*   ┌──────────────────────┐          │
 │ │ frontend             │ ────────▶ │ backend              │          │
 │ │ nginx:1.27-alpine    │  proxy    │ Spring Boot 3 (JRE17)│          │
 │ │ static Next.js export│           │ :8080                │          │
 │ │ :80                  │           │ volume: uploads      │          │
 │ └──────────────────────┘           └──────────┬───────────┘          │
 │                                               │ JDBC                 │
 │ ┌──────────────────────┐           ┌──────────▼───────────┐          │
 │ │ pgadmin              │ ────────▶ │ postgres             │          │
 │ │ dpage/pgadmin4       │           │ postgres:16-alpine   │          │
 │ │ :80                  │           │ :5432                │          │
 │ │ volume: pgadmin-data │           │ volume: pgdata       │          │
 │ └──────────────────────┘           │ init: init.sql       │          │
 │                                    └──────────────────────┘          │
 │            all containers share the default Compose network          │
 └──────────────────────────────────────────────────────────────────────┘
```

### Containers

| Service | Image / build target | Role | Depends on |
| --- | --- | --- | --- |
| `postgres` | `postgres:16-alpine` | Application database. Runs `postgres/init.sql` on first start of an empty volume. Has a `pg_isready` health check. | — |
| `backend` | `Dockerfile`, target `backend` | Spring Boot REST API under `/api/*`, with JWT auth, JPA, and file uploads stored on disk. Runs with the `docker` Spring profile. | `postgres` (healthy) |
| `frontend` | `Dockerfile`, target `frontend` | Nginx serves the statically exported Next.js app and reverse-proxies `/api/` to `http://backend:8080`. | `backend` |
| `pgadmin` | `dpage/pgadmin4` | Database admin UI. Server `tulydb` is preconfigured from `config/servers.json`. | `postgres` (healthy) |

### Build (multi-stage `Dockerfile`)

One root `Dockerfile` holds four stages. Compose builds the two runtime targets:

1. `backend-build` (`gradle:8.13-jdk17-alpine`): resolves dependencies, then runs `gradle bootJar` (tests skipped) to produce `TuliDigital.jar`.
2. `backend` (`eclipse-temurin:17-jre-alpine`): copies only the JAR and runs `java -jar app.jar`.
3. `frontend-build` (`node:22-alpine`): runs `npm ci` and `npm run build`. `next.config.mjs` uses `output: "export"`, so the result is static files in `out/`. `NEXT_PUBLIC_API_BASE_URL` (default `/`) is baked in at build time.
4. `frontend` (`nginx:1.27-alpine`): copies `out/` and `frontend/nginx/default.conf`.

No Node.js or Java runtime is needed on the host.

### Request flow

1. The browser loads the UI from the `frontend` container (`localhost:${FRONTEND_PORT}`).
2. The UI calls the API on the same origin (`/api/...`), so no CORS setup or separate API hostname is needed.
3. Nginx forwards `/api/` to `backend:8080` over the Compose network. The Docker DNS name `backend` resolves to the backend container.
4. The backend reads and writes PostgreSQL at `jdbc:postgresql://postgres:5432/${POSTGRES_DB}`, and stores uploaded files in the `uploads` volume (`/app/uploads`).

The backend port (`${BACKEND_PORT}`) and database port (`${POSTGRES_PORT}`) are also published to the host for direct API testing and database clients. The UI does not need them.

### Persistent data

| Volume | Mounted at | Contents |
| --- | --- | --- |
| `pgdata` | `/var/lib/postgresql/data` | Database files |
| `uploads` | `/app/uploads` (backend) | Uploaded images and files |
| `pgadmin-data` | `/var/lib/pgadmin` | pgAdmin settings |

`docker compose down` keeps these volumes. `docker compose down -v` deletes them, so the next start re-runs `init.sql` against a fresh database.

### Configuration

All values come from `docker.env` through `--env-file`: database credentials, host ports, `JWT_SECRET`, pgAdmin login, and `NEXT_PUBLIC_API_BASE_URL`. Compose passes the datasource settings to the backend as `SPRING_DATASOURCE_*` environment variables, which override the Spring properties files.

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

## Preparing the project for the AWS labs

[AWS-LABS.md](AWS-LABS.md) is a 32-lab guide to learning AWS with this project. Section 0 of that file lists what is AWS-ready and what is not. Complete the steps below **once** before starting Lab 1. Steps 3–7 fix the blockers the readiness check found.

### 1. Install tools

| Tool | Why | Check |
|---|---|---|
| AWS CLI v2 | Every lab | `aws --version` |
| Docker Desktop | Build and push images | `docker version` |
| Git Bash | Lab commands are bash | `bash --version` |
| OpenSSL | Generate secrets | `openssl version` |
| PostgreSQL client (`psql`) | Load `init.sql` into RDS | `psql --version` |
| JDK 17 + Node 22 (optional) | Run the backend or frontend outside Docker (Labs 3–4) | `java -version`, `node -v` |
| Later: Terraform or AWS CDK, `eksctl`, `kubectl`, Session Manager plugin | Labs 16, 30, 31 | — |

In Git Bash, prefix AWS commands that take a parameter starting with `/` (SSM parameter names) with `MSYS_NO_PATHCONV=1`. Otherwise Git Bash rewrites the name into a Windows path.

### 2. Confirm the local stack works

```bash
cp docker.env.example docker.env      # then set JWT_SECRET=$(openssl rand -base64 32)
docker compose --env-file docker.env up --build -d
```

Log in at http://localhost:3000 and upload an item image before touching AWS. Debugging locally is free.

### 3. Remove the committed private key (critical)

`backend/src/main/resources/private_key.pem` is tracked by git, so `.gitignore` does not apply to it. Untrack it and rotate the key pair:

```bash
git rm --cached backend/src/main/resources/private_key.pem
git commit -m "Stop tracking license private key"

# New RSA key pair (PKCS#8) for license signing
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out private_key.pem
openssl rsa -in private_key.pem -pubout -out backend/src/main/resources/public_key.pem
openssl pkcs8 -topk8 -nocrypt -in private_key.pem -outform DER -out new_private_key_pkcs8.der
```

- Keep `private_key.pem` and the `.der` file **outside the repo**. Lab 8 moves the key into Secrets Manager as `LICENSE_SIGNING_PRIVATE_KEY`.
- Check how `LicenseValidator` loads the public key (`public_key.pem` / `public_key.txt`) and update both if needed.
- If the repository was ever public, the old key is still in git history. Treat it as leaked.

### 4. Add a health endpoint (ALB, ECS and ASG need one)

`backend/build.gradle`:

```groovy
implementation 'org.springframework.boot:spring-boot-starter-actuator'
```

`backend/src/main/resources/application.properties`:

```properties
management.endpoints.web.exposure.include=health,info
management.endpoint.health.probes.enabled=true
server.shutdown=graceful
server.forward-headers-strategy=framework
```

`SecurityConfig.java`: add `"/actuator/health", "/actuator/health/**"` to the first `permitAll()` list.

Check it: `curl http://localhost:8080/actuator/health` → `{"status":"UP"}`.

### 5. Make the nginx backend address configurable

nginx exits at startup if `backend` does not resolve, which is the case on ECS. Switch to the official image's template mechanism:

- In `frontend/nginx/default.conf`, change `proxy_pass http://backend:8080;` to `proxy_pass ${BACKEND_URL};`
- In the `frontend` stage of `Dockerfile`, replace the `COPY .../default.conf` line with:

  ```dockerfile
  ENV BACKEND_URL=http://backend:8080
  COPY frontend/nginx/default.conf /etc/nginx/templates/default.conf.template
  ```

The image substitutes only defined environment variables, so nginx's own variables such as `$uri` are left alone. Compose keeps working with the default value; on ECS, set `BACKEND_URL` to the ALB address.

### 6. Let Compose run the secure profile on AWS

The `docker` profile disables security. In `docker-compose.yml`, make the backend profile overridable and pass the AWS variables through:

```yaml
      SPRING_PROFILES_ACTIVE: ${SPRING_PROFILES_ACTIVE:-docker}
      CORS_ALLOWED_ORIGINS: ${CORS_ALLOWED_ORIGINS:-}
      LICENSE_PROFILE: ${LICENSE_PROFILE:-dev}
      S3_BUCKET: ${S3_BUCKET:-}
      AWS_REGION: ${AWS_REGION:-}
```

Locally nothing changes. On EC2 (Lab 6), set `SPRING_PROFILES_ACTIVE=prod,awscloud` in `docker.env`.

### 7. Keep the hardware license from shutting the app down

With `license.profile=prod` and no `License.key`, the backend writes a hardware fingerprint and exits. Container hardware changes on every start, so for all cloud labs set:

```env
LICENSE_PROFILE=dev
```

Leave `LicenseKey.txt` absent so the dev path skips license generation. Redesigning licensing for the cloud, for example as an account-bound signed token, is a good follow-up project.

### 8. Create the lab variables file

Create `.env.aws` in the repo root. It is git-ignored by the `.env.*` rule.

```bash
export AWS_PROFILE=tulydigital-dev
export AWS_REGION=ap-south-1
export APP=tulydigital
export ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)
export BUCKET=$APP-uploads-$ACCOUNT_ID
```

Run `source .env.aws` at the start of every lab session (after `aws sso login`, which Lab 1 sets up).

### 9. Prepare the repo layout for lab files

```bash
mkdir -p iam ecs infra .github/workflows
git checkout -b aws-labs
```

Commit lab artifacts such as IAM policies, task definitions, workflows and IaC as you go. Never commit account IDs together with secrets, and never commit `.env.aws` or `docker.env`.

### Prep checklist

- [ ] Tools installed, local stack runs
- [ ] Private key untracked and rotated
- [ ] `/actuator/health` returns `UP` without a token
- [ ] nginx uses `${BACKEND_URL}`
- [ ] Compose profile overridable; `LICENSE_PROFILE=dev` for cloud
- [ ] `.env.aws` created
- [ ] Ready for [Lab 1](AWS-LABS.md#lab-1--secure-account-budget-alarm-cli)
