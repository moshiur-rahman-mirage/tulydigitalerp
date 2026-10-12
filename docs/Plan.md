# ERP Enhancement & Learning Roadmap
### Payables/Receivables ERP — Spring Boot + React + PostgreSQL

This roadmap turns your existing project into a structured learning vehicle for **CI/CD, containerization depth, AWS, and Kubernetes**, while also making the ERP itself more production-grade. Each phase has: what to build, why it teaches you that concept, and a "definition of done" you can check off.

Your project already has: Spring Boot backend, React frontend, Spring Security, PostgreSQL, Docker. Domains: Purchase → Payables, Sales → Receivables, Reporting, CSV export, License management.

> Note: the technology list below (Java/Spring Boot, React/Angular, PostgreSQL, Redis, Docker, Kubernetes, OAuth2/JWT/Keycloak, GitLab CI/GitHub Actions/Jenkins, ELK/Prometheus/Grafana, AWS/GCP/Azure) mirrors a real full-stack job ToR — this plan is deliberately structured so that finishing it gives you defensible, demoable experience against exactly that stack.
 
---

## Phase 0 — Baseline Hardening (1 week)

Before adding infra complexity, make the app itself CI/CD-and-cloud-ready.

- [ ] **Externalize all config** — move DB creds, JWT secret, license keys to environment variables (Spring `application.yml` with `${ENV_VAR}` placeholders). Nothing hardcoded.
- [ ] **Add a `/actuator/health` endpoint** (Spring Boot Actuator) — every orchestrator (Docker, K8s, ALB) needs a health check to know if your app is alive.
- [ ] **Add Flyway or Liquibase** for DB migrations if you don't have it — CI/CD pipelines need repeatable, versioned schema changes, not manual SQL.
- [ ] **Split `application.yml` into `application-dev.yml` / `application-prod.yml`** using Spring Profiles.
- [ ] **Write a multi-stage Dockerfile** for the backend (build stage with Maven/Gradle → slim JRE runtime stage) and one for the frontend (Node build → Nginx serve). This alone cuts image size 60-80% and is a common interview topic.
  **Why:** Every later phase assumes the app is "12-factor"-ish. Skipping this makes CI/CD and K8s painful later.

---

## Phase 1 — CI (Continuous Integration) with GitHub Actions (1-2 weeks)

**Goal:** Every push/PR automatically builds, tests, lints, and produces a Docker image.

### Step-by-step build order
1. **Basic build pipeline** (`.github/workflows/ci.yml`):
    - Trigger on `push` and `pull_request`
    - Job: checkout → setup JDK → `mvn test` / `./gradlew test`
    - Job: checkout → setup Node → `npm ci` → `npm run build` → `npm run lint`
2. **Add test reporting** — publish JUnit test results as a PR check.
3. **Add code quality gates** — integrate SonarQube (Community/Cloud) or at least `spotbugs`/`checkstyle` for Java, ESLint for React. Fail the build on critical issues.
4. **Add a security scan step** — `trivy` (container scanning) or `npm audit` / `OWASP Dependency-Check` for Java. This is a real ToR requirement (API security) and a strong interview talking point.
5. **Build & push Docker images** on merge to `main`:
    - Log in to a registry (start with **GitHub Container Registry `ghcr.io`** — free, zero AWS setup needed)
    - Tag images with git SHA + `latest`
    - Push both backend and frontend images
6. **Add caching** — cache Maven `.m2` / Gradle cache and `node_modules` between runs to cut build time.
### Learning checkpoints
- Understand **jobs vs steps vs workflows**, `needs:` for job dependencies, and matrix builds (test on multiple Java versions).
- Understand **secrets management in GitHub Actions** (`secrets.*`) vs plain env vars — this is your first taste of secret handling, a direct precursor to AWS Secrets Manager / K8s Secrets later.
  **Definition of done:** A PR that breaks a test cannot be merged; every merge to `main` produces a versioned, scanned Docker image sitting in a registry.

---

## Phase 2 — CD (Continuous Deployment) to a Single Server (1 week)

Before jumping to K8s, deploy the CI-built images to a plain VM (even a $5 DigitalOcean droplet or free-tier EC2) using Docker Compose. This isolates "how do I deploy" from "how do I orchestrate at scale."

- [ ] Write a production `docker-compose.yml`: backend, frontend (Nginx), PostgreSQL, Redis (add Redis now if you don't have it — you'll want it for session/cache and it's in the ToR stack).
- [ ] Add a GitHub Actions **deploy job**: SSH into the server (using `appleboy/ssh-action` or similar), `docker compose pull && docker compose up -d`.
- [ ] Add a **rollback strategy**: tag images with git SHA so you can redeploy a previous SHA if `latest` breaks.
- [ ] Put Nginx (or Traefik) in front as a reverse proxy with a free **Let's Encrypt** TLS cert.
  **Why this step matters:** This is the moment you actually understand what Kubernetes automates *for* you — manual SSH deploys, no self-healing, no rolling updates. You'll appreciate K8s far more once you've felt this pain.

---

## Phase 3 — AWS Fundamentals (2-3 weeks)

Use the **AWS Free Tier**. Recreate the same app on AWS before touching Kubernetes — this teaches core AWS services in isolation.

### 3.1 Compute & Networking
- [ ] Launch an **EC2** instance, redo the Phase 2 Docker Compose deploy there manually once (feel the pain of manual provisioning).
- [ ] Set up a **VPC** with public/private subnets — put the app server in a public subnet, DB in a private subnet. Learn security groups, NACLs, route tables.
### 3.2 Managed Database
- [ ] Migrate PostgreSQL from your own container to **Amazon RDS for PostgreSQL**. Point your Spring Boot app at it via env vars.
- [ ] Learn RDS backups, snapshots, and parameter groups.
### 3.3 Object Storage — tie to your actual ERP features
- [ ] Move **CSV exports** and generated **reports (PDF/Excel)** to **S3** instead of local disk. This is a direct, demoable feature upgrade: "generate report → upload to S3 → return a presigned download URL."
- [ ] Learn S3 bucket policies, presigned URLs, and lifecycle rules (auto-archive old reports to Glacier).
### 3.4 Secrets & Config
- [ ] Move DB password, JWT signing key, and license keys into **AWS Secrets Manager** or **Parameter Store**. Have the app fetch them at startup (Spring Cloud AWS or a simple SDK call).
### 3.5 Container Registry & Basic Orchestration
- [ ] Push your Docker images to **Amazon ECR** instead of `ghcr.io`.
- [ ] Deploy the containers using **ECS Fargate** (serverless containers — no EC2 to manage). This is the natural stepping stone before EKS/Kubernetes, and many companies use ECS instead of K8s, so it's valuable on its own.
- [ ] Put an **Application Load Balancer (ALB)** in front, with health checks hitting your `/actuator/health` endpoint from Phase 0.
### 3.6 IAM
- [ ] Create least-privilege **IAM roles** for the ECS task (S3 read/write on only the reports bucket, Secrets Manager read on only your secrets) rather than using root/admin keys. This is one of the most commonly tested interview topics.
  **Definition of done:** The ERP runs fully on AWS — RDS for data, S3 for files, ECS/Fargate for compute, ALB for traffic, Secrets Manager for config — all deployed via your GitHub Actions pipeline (extend Phase 2's deploy job to call `aws ecs update-service` instead of SSH).

---

## Phase 4 — Kubernetes (3-4 weeks)

Now that you understand *what* an orchestrator needs to do (because you did it by hand in Phase 2/3), learn K8s to automate it properly.

### 4.1 Local first
- [ ] Use **Kind** or **Minikube** locally — don't pay for EKS while learning syntax.
- [ ] Write raw manifests (learn the primitives before Helm abstracts them):
    - `Deployment` for backend and frontend (replicas: 2+)
    - `Service` (ClusterIP internally, backend exposed via Ingress)
    - `ConfigMap` for non-secret config (log level, feature flags)
    - `Secret` for DB creds/JWT key (start with plain K8s Secrets, later graduate to **External Secrets Operator** pulling from AWS Secrets Manager)
    - `Ingress` (nginx-ingress controller) routing `/api/*` to backend, `/` to frontend
    - `PersistentVolumeClaim` if you keep anything stateful locally (Redis, if not using ElastiCache)
- [ ] Add **readiness vs liveness probes** wired to `/actuator/health` — understand the difference (liveness = restart me if I'm dead, readiness = don't send me traffic yet).
- [ ] Add a **HorizontalPodAutoscaler** on CPU, load-test with `k6` or `hey` to watch it scale.
### 4.2 Package with Helm
- [ ] Convert your raw manifests into a **Helm chart** with `values.yaml` for dev/staging/prod differences (replica count, resource limits, image tag).
- [ ] This is what real teams use instead of copy-pasting YAML per environment.
### 4.3 Move to EKS
- [ ] Provision an **EKS cluster** (use `eksctl` for the first one — it's the fastest path; learn raw Terraform/CloudFormation later).
- [ ] Deploy your Helm chart there.
- [ ] Connect it to RDS (from Phase 3) via security groups, and to ECR for images.
- [ ] Add the **CD step**: GitHub Actions job runs `helm upgrade --install` against EKS after CI passes. This gives you a full **GitOps-adjacent pipeline** (bonus: try **ArgoCD** afterward for true GitOps — push to git, cluster auto-syncs).
  **Definition of done:** `git push` → GitHub Actions builds, tests, scans, pushes image to ECR → Helm deploys the new version to EKS with a rolling update and zero downtime → you can kill a pod and watch K8s reschedule it automatically.

---

## Phase 5 — Observability (1-2 weeks, can run parallel to Phase 4)

Directly matches the "Observability & Logging" responsibility in real full-stack roles.

- [ ] **Metrics:** Add **Micrometer** to Spring Boot → expose `/actuator/prometheus` → scrape with **Prometheus** → visualize in **Grafana** (build a dashboard: request latency, error rate, JVM memory, active DB connections).
- [ ] **Logging:** Ship structured JSON logs (Logback JSON encoder) to an **ELK stack** (Elasticsearch, Logstash/Fluentd, Kibana) or a lightweight alternative (Loki + Grafana if you want something less resource-hungry).
- [ ] **Alerting:** Set up a basic Grafana/Prometheus alert (e.g., error rate > 5% for 5 minutes → notify a webhook/Slack).
- [ ] Tie this back to your ERP: instrument the **report generation** and **CSV export** endpoints specifically — these are your heaviest, most latency-prone operations, so they make for a genuinely useful (not toy) dashboard.
---

## Phase 6 — Feature Enhancements That Double as Learning (ongoing)

Pick features that force you to use the infra you just learned, rather than adding infra with no real use case.

| Feature | Infra concept it exercises |
|---|---|
| Async invoice/report generation via a job queue (Spring's `@Async` + Redis-backed queue, or SQS if on AWS) | Message queues, async processing, worker scaling |
| Bulk CSV import validation running as a background job with progress tracking | Spring Batch, idempotency, job status polling |
| License key validation calling out to a separate microservice | Service-to-service auth (mTLS or signed JWT), K8s internal DNS/Service discovery |
| Multi-tenant PO (partner-organization-style) data isolation | Row-level security in PostgreSQL, or schema-per-tenant |
| Rate limiting on public API endpoints | Redis-backed rate limiter, API Gateway concepts |
| Blue/green or canary deploy of a new "reporting v2" module | K8s `Service` traffic splitting, Argo Rollouts |
 
---

## Suggested Timeline (part-time, alongside a job)

| Weeks | Focus |
|---|---|
| 1 | Phase 0 — Baseline hardening |
| 2-3 | Phase 1 — CI with GitHub Actions |
| 4 | Phase 2 — Manual CD to a VM |
| 5-7 | Phase 3 — AWS (RDS, S3, ECS/Fargate, IAM, Secrets Manager) |
| 8-11 | Phase 4 — Kubernetes (local → Helm → EKS) |
| 12-13 | Phase 5 — Observability |
| Ongoing | Phase 6 — Feature work layered onto the new infra |
 
---

## How to Document This for Your Portfolio/CV

As you go, keep:
1. A **README per phase** in the repo (`docs/ci-cd.md`, `docs/aws-architecture.md`, `docs/k8s-setup.md`) with an architecture diagram (even a simple draw.io/Excalidraw one).
2. A **short Loom/screen-recording** of the pipeline running end-to-end and a pod self-healing — this is far more convincing to an interviewer than a bullet point.
3. Cost notes for the AWS portion (what you used, what tier, how you kept it in Free Tier) — shows real-world awareness, not just "I followed a tutorial."
---

## Key Resources
- **CI/CD:** GitHub Actions official docs; "Continuous Delivery" by Jez Humble (concepts, not tool-specific)
- **AWS:** AWS Free Tier docs; "AWS Certified Solutions Architect – Associate" study guide (even if you don't sit the exam, the syllabus is a great checklist)
- **Kubernetes:** kubernetes.io official docs + interactive tutorials (Kubernetes.io "Learn Kubernetes Basics"); "Kubernetes Up & Running" (O'Reilly)
- **Observability:** Prometheus + Grafana official "Getting Started" guides; Micrometer docs for Spring Boot integration