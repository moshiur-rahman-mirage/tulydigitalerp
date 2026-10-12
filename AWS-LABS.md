# TulyDigital ERP — AWS Hands-On Labs

A step-by-step lab book for learning AWS by running **this** ERP on it. Each lab builds on the previous one, so do them in order. Every lab has a **Goal**, the **Services** you touch, **Steps**, a **Verify** check, and a **Clean up** step.

> Before Lab 1, finish **"Preparing the project for the AWS labs"** in [readme.md](readme.md). The labs assume you already did it.

`docs/Plan.md` is the long-term roadmap (CI/CD → AWS → Kubernetes → observability). This file is the hands-on AWS part of it, at a much finer level of detail.

---

## Contents

- [0. AWS readiness check of this project](#0-aws-readiness-check-of-this-project)
- [How to use this lab book](#how-to-use-this-lab-book)
- **Stage 1: Foundations**
  - [Lab 1: Secure account, budget alarm, CLI](#lab-1--secure-account-budget-alarm-cli)
  - [Lab 2: IAM users, groups, roles and policies](#lab-2--iam-users-groups-roles-and-policies)
- **Stage 2: Storage and static hosting**
  - [Lab 3: S3 for ERP uploads (run the backend locally against S3)](#lab-3--s3-for-erp-uploads)
  - [Lab 4: Host the frontend on S3 + CloudFront](#lab-4--host-the-frontend-on-s3--cloudfront)
- **Stage 3: Networking, compute and database**
  - [Lab 5: Build a VPC by hand](#lab-5--build-a-vpc-by-hand)
  - [Lab 6: EC2 + Docker Compose + Session Manager](#lab-6--ec2--docker-compose--session-manager)
  - [Lab 7: RDS for PostgreSQL](#lab-7--rds-for-postgresql)
  - [Lab 8: Secrets Manager and Parameter Store](#lab-8--secrets-manager-and-parameter-store)
- **Stage 4: Containers and load balancing**
  - [Lab 9: ECR, the container registry](#lab-9--ecr-the-container-registry)
  - [Lab 10: ALB + Auto Scaling Group on EC2](#lab-10--alb--auto-scaling-group-on-ec2)
  - [Lab 11: ECS on Fargate](#lab-11--ecs-on-fargate)
  - [Lab 12: CloudFront in front of everything (`/api/*` → ALB)](#lab-12--one-domain-cloudfront--s3--alb)
  - [Lab 13: Route 53 + ACM (custom domain and HTTPS)](#lab-13--route-53--acm)
- **Stage 5: Observability and governance**
  - [Lab 14: CloudWatch logs, metrics, alarms, dashboard + SNS](#lab-14--cloudwatch--sns)
  - [Lab 15: CloudTrail, AWS Config, GuardDuty, Security Hub](#lab-15--audit-and-threat-detection)
  - [Lab 16: Systems Manager in depth](#lab-16--systems-manager-in-depth)
- **Stage 6: Security hardening**
  - [Lab 17: WAF (rate-limit the login endpoint)](#lab-17--waf)
  - [Lab 18: KMS customer-managed keys](#lab-18--kms)
  - [Lab 19: VPC endpoints and private subnets (remove public IPs)](#lab-19--private-networking-with-vpc-endpoints)
- **Stage 7: Serverless and event-driven**
  - [Lab 20: Lambda + S3 events + DynamoDB (upload audit trail)](#lab-20--lambda--s3-events--dynamodb)
  - [Lab 21: SNS + SQS + SES (invoice-confirmed notifications)](#lab-21--sns--sqs--ses)
  - [Lab 22: EventBridge Scheduler (stop dev resources at night)](#lab-22--eventbridge-scheduler)
  - [Lab 23: API Gateway + Lambda (public stock-check API)](#lab-23--api-gateway--lambda)
  - [Lab 24: Step Functions (month-end report workflow)](#lab-24--step-functions)
- **Stage 8: Scaling and data**
  - [Lab 25: ElastiCache (Valkey/Redis) for a shared cache](#lab-25--elasticache)
  - [Lab 26: Backups, snapshots and disaster recovery](#lab-26--backup-and-disaster-recovery)
  - [Lab 27: Athena over ALB and CloudTrail logs](#lab-27--athena)
- **Stage 9: DevOps and IaC**
  - [Lab 28: GitHub Actions → AWS with OIDC (no access keys)](#lab-28--github-actions-with-oidc)
  - [Lab 29: CodeBuild + CodePipeline (AWS-native CI/CD)](#lab-29--codebuild--codepipeline)
  - [Lab 30: CloudFormation, then CDK or Terraform](#lab-30--infrastructure-as-code)
  - [Lab 31: EKS (optional and costly)](#lab-31--eks-optional)
- **Stage 10: Cost**
  - [Lab 32: Cost Explorer, tags, and full teardown](#lab-32--cost-management-and-teardown)
- [Appendix: target architecture](#appendix--target-architecture)
- [Progress tracker](#progress-tracker)

---

## 0. AWS readiness check of this project

**Short answer: partly ready.** The project is set up well for AWS, but **five issues will stop or weaken a cloud deploy**. Fix them during readme prep.

### What is already ready

| Area | Evidence | Why it matters on AWS |
|---|---|---|
| Config from environment variables | `application-prod.properties` reads `SPRING_DATASOURCE_*`, `CORS_ALLOWED_ORIGINS`, `JWT_SECRET` from env | ECS task definitions, EC2 user-data and Secrets Manager all inject env vars |
| Spring profiles | `local`, `docker`, `prod`, `awscloud` | `prod,awscloud` is the cloud profile combination |
| S3 storage abstraction | `storage/StorageProvider.java`, `storage/s3/S3FileStorage.java`, `file.storage.provider=s3` | Uploads survive container restarts and scale across many instances |
| AWS SDK default credential chain | `S3FileStorage.create(...)` sets no static keys | Works with EC2 instance profiles and ECS task roles; no keys in code |
| Multi-stage Dockerfile | `Dockerfile` targets `backend` (JRE 17 alpine) and `frontend` (nginx) | Small images, ready for ECR/ECS |
| Static frontend | `next.config.mjs` → `output: "export"` | Can be hosted on S3 + CloudFront with no servers |
| Relative API base URL | `axiosInstance.js` uses `NEXT_PUBLIC_API_BASE_URL \|\| "/"` | One domain via CloudFront path routing and no CORS issues |
| Stateless JWT auth | `SessionCreationPolicy.STATELESS` | Any backend instance can serve any request behind a load balancer |
| UTC everywhere | `spring.jackson.time-zone=UTC` | RDS and containers run in UTC |
| Secrets ignored by git | `.gitignore` covers `docker.env`, `.env.*`, `*.pem`, `*private_key*` | Covers new files (see blocker 1 for already-tracked files) |

### Blockers and gaps

| # | Severity | Problem | Where | Fix (readme prep step) |
|---|---|---|---|---|
| 1 | **Critical** | `private_key.pem` (a real RSA private key) **is committed to git** even though `.gitignore` excludes `*.pem`. The ignore rule does not apply to files that are already tracked. | `backend/src/main/resources/private_key.pem` | Untrack it, rotate the key pair, and store the new private key in Secrets Manager (Lab 8) |
| 2 | **Blocker** | With `prod` profile, `license.profile` defaults to `prod`. If there is no `License.key`, the app **writes a hardware fingerprint and calls `System.exit(0)`**. On ECS/Fargate the hardware changes every time a task starts, so a hardware-locked license cannot work. | `TulyDigitalBackend.run()` → `LicenseManager.handleProductionLicense` | For the labs, set `LICENSE_PROFILE=dev` (the dev path continues when no key file exists). Long term, move to a license that is not tied to hardware, such as an account-bound signed token. |
| 3 | **Blocker for ALB/ECS** | There is no health-check endpoint. ALB target groups, ECS and ASG all need one. `/health/**` in `SecurityConfig` maps to no controller. | `build.gradle`, `SecurityConfig.java` | Add Spring Boot Actuator and allow `/actuator/health` without auth |
| 4 | **Blocker for ECS** | nginx hard-codes `proxy_pass http://backend:8080`. nginx resolves this name **at startup** and exits with "host not found" if the name does not resolve, which is what happens on ECS without Service Connect. | `frontend/nginx/default.conf` | Use an nginx template driven by an env var such as `BACKEND_URL` |
| 5 | High | `docker-compose.yml` hard-codes `SPRING_PROFILES_ACTIVE: docker`, and the `docker` profile sets **`security.enabled=false`**. If you run compose on EC2 as-is, the API is public with no authentication. | `docker-compose.yml`, `application-docker.properties` | Make the profile overridable and use `prod,awscloud` on AWS |
| 6 | Medium | `prod` profile requires `CORS_ALLOWED_ORIGINS` and `JWT_SECRET`; startup fails without them. | `application-prod.properties` | Always set them (Lab 8 stores them in Secrets Manager or Parameter Store) |
| 7 | Medium | In-memory state: the Caffeine cache (`@Cacheable`) and SSE emitters (`NotificationController`) live in each JVM. With 2+ backend tasks, caches go stale on other instances and notifications only reach users connected to the same instance. | `CacheConfig`, `ssenotification/*` | Run 1 task until Lab 25 (ElastiCache). For SSE, use sticky sessions or Redis pub/sub. |
| 8 | Medium | The DB schema is a `pg_dump` (`postgres/init.sql`, 10 stored procedures, `hstore`, `OWNER TO postgres`). There are no versioned migrations. | `postgres/init.sql` | Name the RDS master user `postgres` so ownership lines work. Adding Flyway later is a good exercise. |
| 9 | Low | There is no CI pipeline (`.github/` is missing) and no automated tests beyond `FileStorageTest`. | — | Labs 28–29 |
| 10 | Low | nginx sends `Cache-Control: no-store` for every asset, including hashed `_next/static/*` files. | `frontend/nginx/default.conf` | When serving from CloudFront (Lab 4), cache `_next/static/*` for a long time |
| 11 | Low | `pgadmin` uses the `latest` tag and is published on a port. | `docker-compose.yml` | Never open port 5050 to the internet; use SSM port forwarding (Lab 16) |
| 12 | Info | The backend runs as root in the container and has no JVM memory flags. | `Dockerfile` | Add `-XX:MaxRAMPercentage=75` and a non-root user when you tune ECS task sizes |

**Verdict:** after readme prep steps 3–7 (about one evening of work), the app can run on EC2, ECS Fargate and RDS, with S3 uploads and the frontend on CloudFront.

---

## How to use this lab book

**Shell.** Commands are written for **Git Bash** on Windows (or any bash). In Git Bash, prefix commands that pass a parameter starting with `/` with `MSYS_NO_PATHCONV=1`, for example `MSYS_NO_PATHCONV=1 aws ssm get-parameter --name /tulydigital/...`. Otherwise Git Bash rewrites the name into a Windows path.

**Console first, then CLI.** For each lab, do it once in the AWS Console to see the moving parts. Then repeat it with the CLI commands shown. You learn the most from doing both.

**Common variables.** Load these at the start of every session. They live in a file created in readme prep:

```bash
source .env.aws
# contains: AWS_PROFILE, AWS_REGION, ACCOUNT_ID, APP, BUCKET, ...
```

**Tag everything** with `Project=tulydigital` and `Lab=<n>`. Lab 32 uses these tags to find leftover resources.

**Cost legend:**
- 🟢 Free or a few cents
- 🟡 Small (< $1/day)
- 🔴 Noticeable; tear down the same day

Watch out for:
- NAT Gateway (~$1.1/day + data)
- ALB (~$0.6/day)
- Public IPv4 addresses ($0.005/hr each)
- RDS beyond free tier
- EKS ($2.4/day control plane)

AWS free-tier rules changed for accounts created after 15 July 2025: those accounts get credits on a "free plan" instead of the old 12-month tier. Check what your account has under **Billing → Free Tier**.

**Clean up.** Do each lab's **Clean up** step unless the next lab reuses the resource. Reuse is noted with ♻️.

---

# Stage 1: Foundations

## Lab 1 — Secure account, budget alarm, CLI
🟢 **Services:** AWS account root, IAM Identity Center (or IAM), AWS Budgets, Billing, AWS CLI

**Goal:** Set up an account you can safely practise in without surprise bills.

**Steps**
1. Sign in as root. **Enable MFA on root** (Security credentials → Assign MFA). Do not create root access keys.
2. Set up **IAM Identity Center**:
   - Enable it in your home region.
   - Create a user for yourself.
   - Assign the `AdministratorAccess` permission set to your account.
   - Bookmark the access portal URL.
   - *Alternative:* create an IAM user `admin` in an `Admins` group with MFA.
3. **Billing → Budgets → Create budget:**
   - Monthly cost budget of $10.
   - Alerts at 50%, 80% and 100% (actual) and 100% (forecasted) to your email.
4. **Billing preferences:** enable *Receive Free Tier usage alerts*.
5. Install **AWS CLI v2** and configure SSO:
   ```bash
   aws configure sso          # session name: tuly, profile name: tulydigital-dev
   aws sso login --profile tulydigital-dev
   export AWS_PROFILE=tulydigital-dev
   aws sts get-caller-identity
   ```
6. Choose your region (for example `ap-south-1` Mumbai or `ap-southeast-1` Singapore) and use it for every lab.

**Verify:** `aws sts get-caller-identity` prints your account ID and an `AWSReservedSSO_AdministratorAccess…` role ARN.

**Learn:** root vs IAM principals, SSO short-lived credentials vs long-lived access keys, the shared responsibility model.

**Clean up:** none. Keep everything.

---

## Lab 2 — IAM users, groups, roles and policies
🟢 **Services:** IAM, IAM Policy Simulator, IAM Access Analyzer

**Goal:** Write the least-privilege policy the backend will use for S3, and learn the difference between users and roles.

**Steps**
1. Create the policy file `iam/s3-uploads-policy.json` (the bucket is created in Lab 3; the name is fixed in `.env.aws`). The backend only calls `PutObject`, `GetObject` and `DeleteObject` (see `S3FileStorage`), so grant only those:
   ```json
   {
     "Version": "2012-10-17",
     "Statement": [{
       "Sid": "ErpUploads",
       "Effect": "Allow",
       "Action": ["s3:PutObject", "s3:GetObject", "s3:DeleteObject"],
       "Resource": "arn:aws:s3:::REPLACE_BUCKET/*"
     }]
   }
   ```
   ```bash
   sed -i "s/REPLACE_BUCKET/$BUCKET/" iam/s3-uploads-policy.json
   aws iam create-policy --policy-name ${APP}-s3-uploads \
     --policy-document file://iam/s3-uploads-policy.json
   ```
2. Create the role **`tulydigital-ec2-role`** with trusted entity *EC2* and attach:
   - `tulydigital-s3-uploads`
   - `AmazonSSMManagedInstanceCore`

   The console creates the matching *instance profile* automatically.
3. Open the **Policy Simulator**:
   - Select the role.
   - Test `s3:GetObject` on `arn:aws:s3:::$BUCKET/x.png` → *allowed*.
   - Test `s3:ListBucket` → *denied*.

   Understand why each result is what it is.
4. Open **IAM Access Analyzer** and create an account analyzer. You'll come back to its findings later.

**Verify:** The role shows two attached policies, and the simulator results match step 3.

**Learn:** identity-based vs resource-based policies, trust policies, instance profiles, implicit deny.

**Clean up:** ♻️ keep (used in Labs 6, 10).

---

# Stage 2: Storage and static hosting

## Lab 3 — S3 for ERP uploads
🟢 **Services:** S3 (bucket, Block Public Access, encryption, versioning, lifecycle)

**Goal:** Store ERP images in S3 instead of on local disk, using the existing `awscloud` profile, with no code changes.

**Steps**
1. Create a private, versioned bucket:
   ```bash
   # us-east-1: omit --create-bucket-configuration
   aws s3api create-bucket --bucket $BUCKET --region $AWS_REGION \
     --create-bucket-configuration LocationConstraint=$AWS_REGION
   aws s3api put-public-access-block --bucket $BUCKET --public-access-block-configuration \
     BlockPublicAcls=true,IgnorePublicAcls=true,BlockPublicPolicy=true,RestrictPublicBuckets=true
   aws s3api put-bucket-versioning --bucket $BUCKET --versioning-configuration Status=Enabled
   aws s3api put-bucket-tagging --bucket $BUCKET --tagging 'TagSet=[{Key=Project,Value=tulydigital},{Key=Lab,Value=3}]'
   ```
2. Add a lifecycle rule that deletes non-current versions after 30 days (console: *Management → Lifecycle rules*).
3. Run the backend **on your PC** against S3. Your SSO credentials are picked up by the SDK's default credential chain:
   ```bash
   cd backend
   SPRING_PROFILES_ACTIVE=local,awscloud S3_BUCKET=$BUCKET AWS_REGION=$AWS_REGION \
   SPRING_DATASOURCE_PASSWORD=postgres ./gradlew bootRun
   ```
   `awscloud.properties` is activated by the `awscloud` profile and switches `file.storage.provider` to `s3`.
4. In the frontend (`npm run dev`, `NEXT_PUBLIC_API_BASE_URL=http://localhost:8080`), upload an item or business image.

**Verify**
- `aws s3 ls s3://$BUCKET/ --recursive` shows the file.
- `GET http://localhost:8080/api/images/<key>` returns the image.
- Overwrite the image, then run `aws s3api list-object-versions --bucket $BUCKET` and confirm there are 2 versions.

**Learn:** bucket vs object, key prefixes (`S3_PREFIX`), SSE-S3 default encryption, versioning, why buckets stay private and the app streams files through `/api/images`.

**Stretch:** change `ImageController` to return a **presigned URL** (`S3Presigner`) instead of streaming the bytes.

**Clean up:** ♻️ keep.

---

## Lab 4 — Host the frontend on S3 + CloudFront
🟢 **Services:** S3, CloudFront (OAC, CloudFront Functions, cache policies, invalidations)

**Goal:** Serve the Next.js static export globally with no servers.

**Steps**
1. Build the export:
   ```bash
   cd frontend
   NEXT_PUBLIC_API_BASE_URL=/ npm run build    # writes frontend/out/
   ```
2. Create a second private bucket, `$APP-web-$ACCOUNT_ID`, with Block Public Access on.
3. Upload. Hashed assets get a long cache; HTML gets no cache:
   ```bash
   aws s3 sync out/ s3://$APP-web-$ACCOUNT_ID/ --delete \
     --exclude "*.html" --cache-control "public,max-age=31536000,immutable"
   aws s3 sync out/ s3://$APP-web-$ACCOUNT_ID/ --delete \
     --exclude "*" --include "*.html" --cache-control "no-cache"
   ```
4. **CloudFront → Create distribution:**
   - Origin = the web bucket, with **Origin access control (OAC)**. Let CloudFront update the bucket policy.
   - Viewer protocol: *Redirect HTTP to HTTPS*.
   - Default root object: `index.html`.
5. Next exports `/home/master/item` as `home/master/item.html`. nginx handles this with `try_files $uri.html`; CloudFront needs a **CloudFront Function** (viewer request) to do the same:
   ```js
   function handler(event) {
     var req = event.request;
     var uri = req.uri;
     if (uri.endsWith('/')) { req.uri = uri + 'index.html'; }
     else if (!uri.split('/').pop().includes('.')) { req.uri = uri + '.html'; }
     return req;
   }
   ```
   Publish the function and associate it with the default behavior.
6. Add a custom error response: 403/404 → `/404.html`, response code 404.

**Verify:** Open `https://dxxxx.cloudfront.net/home` and the login page loads. API calls fail for now; Lab 12 adds `/api/*`.

**Learn:** OAC vs public buckets, edge caching, cache policies, `aws cloudfront create-invalidation --paths "/*"` after each deploy.

**Clean up:** ♻️ keep (used in Lab 12). Disabled distributions cost nothing.

---

# Stage 3: Networking, compute and database

## Lab 5 — Build a VPC by hand
🟢 (🔴 if you add a NAT Gateway) **Services:** VPC, subnets, route tables, Internet Gateway, NAT Gateway, Security Groups, NACLs, VPC Flow Logs

**Goal:** Build the network every later lab runs in. Build it by hand once; use the wizard after that.

**Steps**
1. Create VPC `tuly-vpc`, CIDR `10.20.0.0/16`, with DNS hostnames enabled.
2. Create 4 subnets across 2 AZs:

   | Name | CIDR | AZ | Type |
   |---|---|---|---|
   | public-a | 10.20.1.0/24 | a | public |
   | public-b | 10.20.2.0/24 | b | public |
   | private-a | 10.20.11.0/24 | a | private (DB, later app) |
   | private-b | 10.20.12.0/24 | b | private |
3. Create an Internet Gateway and attach it.
4. Public route table: `0.0.0.0/0 → IGW`, associated with the public subnets. Private route table: local routes only.
5. Create the security groups. Reference SGs instead of CIDRs wherever you can:
   - `sg-alb`: inbound 80/443 from `0.0.0.0/0`
   - `sg-app`: inbound 8080 from `sg-alb`, and 80 from `sg-alb` (frontend container)
   - `sg-db`: inbound 5432 from `sg-app`
6. *(Optional, 🔴)* Create a NAT Gateway in public-a and route the private table's `0.0.0.0/0` to it. Note the hourly cost and delete it the same day. Lab 19 replaces it with VPC endpoints.
7. Enable **VPC Flow Logs** to CloudWatch Logs (log group `/vpc/tuly-flow`).

**Verify:** Use the *Resource map* tab of the VPC to confirm subnets → route tables → IGW are connected as designed.

**Learn:** CIDR planning, AZs, stateful SGs vs stateless NACLs, what "public subnet" really means (it has a route to an IGW).

**Clean up:** ♻️ keep the VPC (it is free). Delete any NAT Gateway and release its Elastic IP.

---

## Lab 6 — EC2 + Docker Compose + Session Manager
🟡 **Services:** EC2, AMIs, user data, instance profiles, EBS, Elastic IP (optional), SSM Session Manager

**Goal:** Run the whole compose stack on one VM. This is the "lift and shift" step.

**Steps**
1. Launch an instance:
   - Name `tuly-ec2`, AMI **Amazon Linux 2023**, type `t3.small` (2 GB RAM is the practical minimum for the Gradle build; or build images locally and pull from ECR after Lab 9).
   - Subnet public-a, auto-assign public IP, SG `sg-app`.
   - Temporarily add inbound 3000 from **My IP** only.
   - IAM instance profile `tulydigital-ec2-role`.
   - **No key pair.** You'll use Session Manager.
   - User data:
   ```bash
   #!/bin/bash
   dnf install -y docker git
   systemctl enable --now docker
   mkdir -p /usr/local/lib/docker/cli-plugins
   curl -SL https://github.com/docker/compose/releases/download/v2.29.7/docker-compose-linux-x86_64 \
     -o /usr/local/lib/docker/cli-plugins/docker-compose
   chmod +x /usr/local/lib/docker/cli-plugins/docker-compose
   usermod -aG docker ssm-user || true
   ```
2. Connect via **EC2 → Connect → Session Manager**. No SSH port is open.
3. Clone the repo, create `docker.env`, and use the AWS overrides from readme prep step 6:
   ```bash
   SPRING_PROFILES_ACTIVE=prod,awscloud
   LICENSE_PROFILE=dev
   CORS_ALLOWED_ORIGINS=http://<public-ip>:3000
   S3_BUCKET=<bucket>
   AWS_REGION=<region>
   JWT_SECRET=<openssl rand -base64 32>
   ```
   Then run `docker compose --env-file docker.env up --build -d postgres backend frontend`. Do **not** start pgAdmin on a public instance.

**Verify**
- `http://<public-ip>:3000` loads, you can log in, and image uploads land in S3. The instance profile provides the credentials; no keys are involved.
- `curl localhost:8080/actuator/health` → `{"status":"UP"}`.

**Learn:** user data, instance metadata (IMDSv2), how the SDK gets role credentials from IMDS, EBS volumes, why "one VM with everything" is fragile.

**Clean up:** ♻️ keep it stopped for Lab 7, where you migrate its database out to RDS.

---

## Lab 7 — RDS for PostgreSQL
🟡 **Services:** RDS (subnet groups, parameter groups, automated backups, snapshots, RDS-managed secrets)

**Goal:** Move the database out of a container into a managed service.

**Steps**
1. Create a DB subnet group with private-a and private-b.
2. Create the instance. The master user **must be `postgres`** because `init.sql` contains `OWNER TO postgres` 52 times:
   ```bash
   aws rds create-db-instance --db-instance-identifier tulydb \
     --engine postgres --engine-version 16 --db-instance-class db.t4g.micro \
     --allocated-storage 20 --storage-type gp3 --db-name tulydb \
     --master-username postgres --manage-master-user-password \
     --db-subnet-group-name tuly-db-subnets --vpc-security-group-ids <sg-db> \
     --no-publicly-accessible --backup-retention-period 1 \
     --tags Key=Project,Value=tulydigital Key=Lab,Value=7
   ```
   `--manage-master-user-password` stores the password in **Secrets Manager** for you.
3. Load the schema from the EC2 instance. It is in `sg-app`, which `sg-db` trusts:
   ```bash
   sudo dnf install -y postgresql16
   PGPASSWORD='<from Secrets Manager>' psql "host=<rds-endpoint> user=postgres dbname=tulydb sslmode=require" \
     -f postgres/init.sql
   ```
   `hstore` and the stored procedures work on RDS because the master user has `rds_superuser`.
4. Point the backend at RDS: in `docker.env` set
   `SPRING_DATASOURCE_URL=jdbc:postgresql://<rds-endpoint>:5432/tulydb?sslmode=require`, set the password, then start only `backend` and `frontend`.
5. Take a manual snapshot. Look at the default parameter group and note `rds.force_ssl=1`.

**Verify:** The app works with the `postgres` container stopped. In *RDS → Performance Insights / Monitoring*, you can see connections.

**Learn:** Multi-AZ vs read replica (read about them; don't enable them, because of cost), automated backups vs snapshots, why the DB lives in private subnets, IAM DB authentication (optional stretch).

**Clean up:** ♻️ keep it running if you continue within a few days. Otherwise **stop** it (it auto-starts after 7 days) or snapshot and delete it.

---

## Lab 8 — Secrets Manager and Parameter Store
🟢 **Services:** Secrets Manager, SSM Parameter Store (String / SecureString)

**Goal:** Remove every secret from `docker.env`.

**Steps**
1. Store the secrets and config:
   ```bash
   aws secretsmanager create-secret --name $APP/prod/jwt-secret \
     --secret-string "$(openssl rand -base64 32)"
   aws secretsmanager create-secret --name $APP/prod/license-private-key \
     --secret-string "$(base64 -w0 new_private_key_pkcs8.der)"   # from readme prep step 3
   MSYS_NO_PATHCONV=1 aws ssm put-parameter --name /$APP/prod/cors-allowed-origins \
     --type String --value "https://<your-cloudfront-or-domain>"
   MSYS_NO_PATHCONV=1 aws ssm put-parameter --name /$APP/prod/s3-bucket --type String --value $BUCKET
   ```
2. Grant `tulydigital-ec2-role` read access to only those ARNs (`secretsmanager:GetSecretValue`, `ssm:GetParameters`).
3. On EC2, write a small `load-env.sh` that pulls the values into `docker.env` at boot:
   ```bash
   JWT_SECRET=$(aws secretsmanager get-secret-value --secret-id tulydigital/prod/jwt-secret \
     --query SecretString --output text)
   ```
   Lab 11 does the same thing natively with ECS `secrets`.
4. Turn on **rotation** for the RDS-managed secret and observe what changes.

**Verify:** `docker.env` on the instance contains no hand-typed secret, and the app still logs in.

**Learn:** Secrets Manager (rotation, cost per secret) vs Parameter Store (free standard tier), resource policies, KMS encryption under the hood.

**Clean up:** ♻️ keep. Secrets cost ~$0.40/month each.

---

# Stage 4: Containers and load balancing

## Lab 9 — ECR, the container registry
🟢 **Services:** ECR (repositories, image scanning, lifecycle policies)

**Steps**
1. Create the repositories:
   ```bash
   for r in backend frontend; do
     aws ecr create-repository --repository-name $APP/$r \
       --image-scanning-configuration scanOnPush=true --image-tag-mutability IMMUTABLE
   done
   aws ecr get-login-password | docker login --username AWS --password-stdin $ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com
   ```
2. Build, tag with the git SHA, and push:
   ```bash
   TAG=$(git rev-parse --short HEAD)
   REG=$ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com
   docker build --target backend  -t $REG/$APP/backend:$TAG .
   docker build --target frontend -t $REG/$APP/frontend:$TAG .
   docker push $REG/$APP/backend:$TAG && docker push $REG/$APP/frontend:$TAG
   ```
3. Add a lifecycle policy that keeps the last 10 images.
4. Read the **scan findings** for both images.

**Verify:** `aws ecr describe-images --repository-name $APP/backend` lists your tag and `imageScanStatus: COMPLETE`.

**Learn:** immutable tags, why you tag with the SHA instead of `latest`, basic vs enhanced (Inspector) scanning.

**Clean up:** ♻️ keep.

---

## Lab 10 — ALB + Auto Scaling Group on EC2
🔴 **Services:** Launch Templates, Auto Scaling Groups, Application Load Balancer, Target Groups

**Goal:** Learn classic horizontally scaled EC2 before containers abstract it away.

**Steps**
1. Create a **launch template** for the backend only:
   - AL2023, `t3.micro`, `sg-app`, `tulydigital-ec2-role`.
   - User data that installs docker, logs in to ECR, pulls the `backend:$TAG` image, and runs it with `-p 8080:8080` and env from Lab 8.
2. Create **target group** `tg-backend`:
   - HTTP 8080.
   - Health check path `/actuator/health` (readme prep step 4), healthy threshold 2.
3. Create **ALB** `tuly-alb` in public-a and public-b with `sg-alb`. Listener 80 forwards to `tg-backend`.
4. Create **ASG**:
   - min 1, desired 2, max 3 across public-a/b, attached to `tg-backend`, ELB health checks on.
   - Target tracking policy: CPU 50%.
5. Terminate one instance manually and watch the ASG replace it.

**Verify:** `curl http://<alb-dns>/actuator/health` returns `UP`, and both targets show *healthy*.

**Learn:** launch template versions, ELB vs EC2 health checks, cross-zone balancing, deregistration delay, and why gap #7 (in-memory cache/SSE) now matters with 2 instances.

**Clean up:** **Delete the ASG, ALB and target group the same day.** ECS replaces them in Lab 11.

---

## Lab 11 — ECS on Fargate
🔴 **Services:** ECS (clusters, task definitions, services), Fargate, ALB, CloudWatch Logs, task role vs execution role

**Goal:** Run the containers serverlessly. This is the core lab.

**Steps**
1. Create the **roles**:
   - `ecsTaskExecutionRole`: attach `AmazonECSTaskExecutionRolePolicy`, plus read access to the Lab 8 secrets.
   - `tulydigital-task-role`: attach `tulydigital-s3-uploads`. This is what the **app** uses.
2. Create the cluster: `aws ecs create-cluster --cluster-name tuly`.
3. Create the backend task definition `ecs/backend-task.json`:
   ```json
   {
     "family": "tuly-backend",
     "requiresCompatibilities": ["FARGATE"],
     "networkMode": "awsvpc",
     "cpu": "512", "memory": "1024",
     "runtimePlatform": { "cpuArchitecture": "X86_64", "operatingSystemFamily": "LINUX" },
     "executionRoleArn": "arn:aws:iam::ACCOUNT_ID:role/ecsTaskExecutionRole",
     "taskRoleArn": "arn:aws:iam::ACCOUNT_ID:role/tulydigital-task-role",
     "containerDefinitions": [{
       "name": "backend",
       "image": "ACCOUNT_ID.dkr.ecr.REGION.amazonaws.com/tulydigital/backend:TAG",
       "portMappings": [{ "containerPort": 8080 }],
       "environment": [
         { "name": "SPRING_PROFILES_ACTIVE", "value": "prod,awscloud" },
         { "name": "LICENSE_PROFILE", "value": "dev" },
         { "name": "SPRING_DATASOURCE_URL", "value": "jdbc:postgresql://RDS_ENDPOINT:5432/tulydb?sslmode=require" },
         { "name": "SPRING_DATASOURCE_USERNAME", "value": "postgres" },
         { "name": "AWS_REGION", "value": "REGION" },
         { "name": "JAVA_TOOL_OPTIONS", "value": "-XX:MaxRAMPercentage=75" }
       ],
       "secrets": [
         { "name": "SPRING_DATASOURCE_PASSWORD", "valueFrom": "RDS_SECRET_ARN:password::" },
         { "name": "JWT_SECRET", "valueFrom": "arn:aws:secretsmanager:REGION:ACCOUNT_ID:secret:tulydigital/prod/jwt-secret-XXXXXX" },
         { "name": "CORS_ALLOWED_ORIGINS", "valueFrom": "arn:aws:ssm:REGION:ACCOUNT_ID:parameter/tulydigital/prod/cors-allowed-origins" },
         { "name": "S3_BUCKET", "valueFrom": "arn:aws:ssm:REGION:ACCOUNT_ID:parameter/tulydigital/prod/s3-bucket" }
       ],
       "logConfiguration": {
         "logDriver": "awslogs",
         "options": {
           "awslogs-group": "/ecs/tuly-backend", "awslogs-region": "REGION",
           "awslogs-stream-prefix": "backend", "awslogs-create-group": "true"
         }
       }
     }]
   }
   ```
   ```bash
   aws ecs register-task-definition --cli-input-json file://ecs/backend-task.json
   ```
   The execution role also needs `logs:CreateLogGroup` for `awslogs-create-group`.
4. Create the ALB and target group again:
   - Target group type **IP** (required for `awsvpc`).
   - Health check `/actuator/health`.
   - Listener rule `/api/*` → `tg-backend`.
5. Create the service:
   - 1 task (see gap #7), subnets public-a/b, `assignPublicIp=ENABLED` (lets the task pull from ECR without a NAT; Lab 19 removes this).
   - SG `sg-app`, attached to `tg-backend`.
   - Enable the **deployment circuit breaker with rollback**.
6. *(Optional)* Run the frontend as a second service with `BACKEND_URL=http://<alb-dns>` (readme prep step 5). If you keep the frontend on CloudFront from Lab 4, you can skip this.

**Verify**
- `curl http://<alb-dns>/actuator/health` → `UP`.
- Logs appear in CloudWatch `/ecs/tuly-backend`.
- Push a new image tag, register a new task definition revision, then `aws ecs update-service --cluster tuly --service tuly-backend --task-definition tuly-backend`, and watch a rolling deployment.

**Learn:** task role vs execution role (a classic interview question), `awsvpc` networking, service vs task, rolling deployment and circuit breaker, ECS Exec (`aws ecs execute-command`) for shelling into a task.

**Clean up:** ♻️ keep it running through Lab 14 if you can in one session. Otherwise set desired count to 0 and delete the ALB.

---

## Lab 12 — One domain: CloudFront → S3 + ALB
🟡 **Services:** CloudFront (multiple origins, behaviors, origin request policies)

**Goal:** Serve the browser one origin. `/` comes from S3 (Lab 4) and `/api/*` from the ALB (Lab 11), so CORS goes away and `NEXT_PUBLIC_API_BASE_URL=/` just works.

**Steps**
1. In the Lab 4 distribution, add an origin: the ALB DNS name, protocol HTTP only (HTTPS after Lab 13).
2. Add a behavior for `/api/*` → ALB origin:
   - Allowed methods: *GET, HEAD, OPTIONS, PUT, POST, PATCH, DELETE*.
   - Cache policy **CachingDisabled**.
   - Origin request policy **AllViewerExceptHostHeader**. This forwards the `Authorization` header.
   - Do not attach the URL-rewrite function to this behavior.
3. Set `/tulydigital/prod/cors-allowed-origins` to `https://dxxxx.cloudfront.net` and force a new ECS deployment.
4. Lock down the ALB: in `sg-alb`, allow inbound only from the **CloudFront managed prefix list** (`com.amazonaws.global.cloudfront.origin-facing`).

**Verify:** Logging in at `https://dxxxx.cloudfront.net` works end to end: images, reports and SSE notifications.

**Learn:** origins vs behaviors, path-pattern precedence, managed policies, protecting the origin.

**Clean up:** ♻️ keep.

---

## Lab 13 — Route 53 + ACM
🟡 **Services:** Route 53 (hosted zones, alias records), ACM (DNS-validated certificates)

If you don't want to buy a domain (~$3–15/year), skip this lab and read through it.

**Steps**
1. Register a domain or delegate one to a Route 53 hosted zone ($0.50/month).
2. Request ACM certificates:
   - In **us-east-1** (CloudFront requires it) for `erp.example.com`.
   - In your region for `api-origin.example.com` (ALB).
   - Validate both via DNS; the "Create records in Route 53" button does this.
3. ALB: add an HTTPS 443 listener with the regional cert, and redirect 80 → 443.
4. CloudFront:
   - Alternate domain `erp.example.com`, with the us-east-1 cert.
   - Change the ALB origin to HTTPS against `api-origin.example.com`.
5. Route 53: **alias A/AAAA** records for `erp` → CloudFront and `api-origin` → ALB.

**Verify:** `https://erp.example.com` serves the app with a valid certificate.

**Learn:** alias vs CNAME, DNS validation, why CloudFront certificates live in us-east-1.

---

# Stage 5: Observability and governance

## Lab 14 — CloudWatch + SNS
🟢 **Services:** CloudWatch Logs, Logs Insights, Metrics, Alarms, Dashboards, Container Insights, SNS

**Steps**
1. Create SNS topic `tuly-alerts` with an email subscription, and confirm the subscription email.
2. Create the alarms, each notifying `tuly-alerts`:
   - ALB `HTTPCode_Target_5XX_Count` > 5 in 5 minutes.
   - Target group `UnHealthyHostCount` ≥ 1.
   - ECS service `CPUUtilization` > 80%.
   - RDS `FreeStorageSpace` < 2 GB.
   - RDS `DatabaseConnections` > 50.
3. **Metric filter** on `/ecs/tuly-backend` for the pattern `ERROR` → custom metric `Tuly/BackendErrors`, plus an alarm on it.
4. Logs Insights query, saved as "slowest endpoints". `RequestLoggingFilter` already logs requests, so adapt the fields to its log format:
   ```
   fields @timestamp, @message | filter @message like /ERROR/ | sort @timestamp desc | limit 50
   ```
5. Enable **Container Insights** on cluster `tuly`.
6. Build dashboard `tuly-prod` with ALB requests/latency, ECS CPU/memory, RDS CPU/connections, and the errors metric.
7. Set log group retention to 7 days.

**Verify:** Stop the RDS instance briefly (or scale ECS to 0) and receive an alarm email.

---

## Lab 15 — Audit and threat detection
🟢/🟡 **Services:** CloudTrail, AWS Config, GuardDuty, Security Hub, IAM Access Analyzer

**Steps**
1. **CloudTrail:**
   - Create a trail `tuly-trail` for all regions, delivering to an S3 bucket (needed for Lab 27).
   - In *Event history*, find who called `RunInstances` in Lab 6.
2. **AWS Config:**
   - Record the resource types you use.
   - Add managed rules: `s3-bucket-public-read-prohibited`, `rds-storage-encrypted`, `restricted-ssh`, `iam-user-mfa-enabled`.
   - Read the compliance results.
3. **GuardDuty:** enable it (30-day trial) and generate *sample findings*.
4. **Security Hub:** enable *AWS Foundational Security Best Practices* and fix 3 findings that relate to this project.
5. **Access Analyzer:** review external-access findings, such as bucket policies that grant CloudFront access.

**Learn:** control plane auditing, detective vs preventive controls, how to answer "who changed this?"

**Clean up:** Disable GuardDuty, Security Hub and the Config recorder after the trial period. Config charges per configuration item recorded.

---

## Lab 16 — Systems Manager in depth
🟢 **Services:** SSM Session Manager (port forwarding), Run Command, Patch Manager, Parameter Store, Inventory

**Steps**
1. **Port forwarding to private RDS** through the EC2 instance, so you can use pgAdmin or DBeaver on your PC with no public DB and no SSH:
   ```bash
   aws ssm start-session --target <instance-id> \
     --document-name AWS-StartPortForwardingSessionToRemoteHost \
     --parameters host="<rds-endpoint>",portNumber="5432",localPortNumber="15432"
   ```
   Then connect your local pgAdmin to `localhost:15432`.
2. **Run Command:** run `AWS-RunShellScript` → `docker ps` on all instances tagged `Project=tulydigital`.
3. **Patch Manager:** create a patch baseline and maintenance window for the EC2 instance.
4. Enable *Session logging* to CloudWatch Logs and read back your own session.

---

# Stage 6: Security hardening

## Lab 17 — WAF
🟡 **Services:** AWS WAF (web ACLs, managed rule groups, rate-based rules)

**Steps**
1. Create a web ACL in **CloudFront scope** (managed from us-east-1) and attach it to the distribution.
2. Add managed rule groups: `AWSManagedRulesCommonRuleSet`, `AWSManagedRulesKnownBadInputsRuleSet`, `AWSManagedRulesSQLiRuleSet`.
3. Add a **rate-based rule**: 100 requests per 5 minutes per IP, scope-down to URI starting with `/api/auth/`, action Block. This protects login from brute force.
4. Set the common rule set to *Count* first, check sampled requests for false positives, then switch it to *Block*. The 10 MB image uploads can trip the body-size rule; add a scoped exception if they do.

**Verify:** Hammer `/api/auth/login` with a loop and receive `403` responses.

---

## Lab 18 — KMS
🟢 **Services:** KMS (customer-managed keys, key policies, grants, rotation)

**Steps**
1. Create a symmetric CMK, alias `alias/tulydigital`, with automatic rotation on.
2. Set the uploads bucket's default encryption to **SSE-KMS** with that key and **S3 Bucket Keys** on. Add `kms:Decrypt` and `kms:GenerateDataKey` on the key to `tulydigital-task-role`.
3. Re-create a Secrets Manager secret using the CMK.
4. Read about RDS encryption with a CMK. Encryption can only be set at creation: snapshot → copy the snapshot with the CMK → restore.
5. Remove the task role's KMS permission and watch uploads fail with `AccessDenied`. That shows how KMS acts as a second authorization layer.

---

## Lab 19 — Private networking with VPC endpoints
🟡 **Services:** VPC endpoints (Gateway: S3; Interface: ECR API, ECR DKR, Logs, Secrets Manager, SSM), PrivateLink

**Goal:** Move ECS tasks to private subnets with **no public IP and no NAT Gateway**.

**Steps**
1. Create a **Gateway endpoint** for S3 (free) on the private route table.
2. Create **Interface endpoints** in private-a/b with private DNS on: `ecr.api`, `ecr.dkr`, `logs`, `secretsmanager`, `ssm`. Give them an SG that allows 443 from `sg-app`. Each costs ~$0.24/day.
3. Update the ECS service: subnets private-a/b, `assignPublicIp=DISABLED`.
4. Add an S3 bucket policy condition `aws:SourceVpce` so the uploads bucket only accepts traffic through your endpoint. Keep an exception for your admin role.

**Verify:** Tasks start, pull images, read secrets and upload to S3 with no internet route.

**Learn:** gateway vs interface endpoints, the cost tradeoff against NAT, data-exfiltration controls.

**Clean up:** Delete the interface endpoints when you're done for the day.

---

# Stage 7: Serverless and event-driven

## Lab 20 — Lambda + S3 events + DynamoDB
🟢 **Services:** Lambda, S3 event notifications, DynamoDB, IAM execution roles, CloudWatch Logs

**Goal:** Record every uploaded ERP image in an audit table with no backend changes.

**Steps**
1. Create the DynamoDB table `tuly-upload-audit`: partition key `objectKey` (String), on-demand capacity.
2. Create the Lambda `tuly-upload-audit` (Python 3.12). Its role needs `dynamodb:PutItem` on the table plus basic logging:
   ```python
   import boto3, os, urllib.parse
   table = boto3.resource("dynamodb").Table(os.environ["TABLE"])

   def handler(event, context):
       for rec in event["Records"]:
           key = urllib.parse.unquote_plus(rec["s3"]["object"]["key"])
           table.put_item(Item={
               "objectKey": key,
               "size": rec["s3"]["object"].get("size", 0),
               "event": rec["eventName"],
               "at": rec["eventTime"],
           })
   ```
3. Add an S3 event notification on the uploads bucket: `ObjectCreated:*` → Lambda.
4. Upload an image through the ERP UI.

**Verify:** The item appears in DynamoDB *Explore items*, and the Lambda logs show the invocation.

**Stretch:** generate a thumbnail with Pillow from a Lambda layer, writing to a `thumbs/` prefix. Exclude that prefix from the trigger to avoid an infinite loop.

---

## Lab 21 — SNS + SQS + SES
🟢 **Services:** SNS (fan-out), SQS (queues, DLQ, visibility timeout), SES (sandbox, verified identities), Lambda

**Goal:** When an invoice is confirmed (`SalesService` → `sales_confirm` procedure), publish an event and email the customer asynchronously.

**Steps**
1. Create the queues and topic:
   - SQS `tuly-invoice-events`, with a DLQ `tuly-invoice-events-dlq` and `maxReceiveCount` 3.
   - SNS topic `tuly-invoice-confirmed`, with the queue subscribed. Enable raw message delivery.
2. **Code exercise:**
   - Add `software.amazon.awssdk:sns` to `build.gradle`.
   - After a successful confirm in `SalesService`, publish `{zid, invnum, customer, total}` to the topic.
   - Guard it with a property such as `events.sns.topic-arn` so local/docker profiles skip it.
   - Grant `sns:Publish` to the task role.
3. In **SES**, verify your sender email and a test recipient (sandbox mode).
4. Create a Lambda with an SQS trigger that formats the message and calls `ses.send_email`.
5. Make the Lambda throw once and watch the message retry, then land in the DLQ.

**Learn:** pub/sub vs queue, fan-out (add a second queue for "analytics" later), at-least-once delivery and idempotency, DLQs.

---

## Lab 22 — EventBridge Scheduler
🟢 **Services:** EventBridge Scheduler, EventBridge rules

**Goal:** Save money automatically. Stop dev resources at night.

**Steps**
1. Create a schedule `cron(0 22 * * ? *)` in your time zone, target **universal target** `arn:aws:scheduler:::aws-sdk:ecs:updateService`, with input:
   ```json
   {"Cluster":"tuly","Service":"tuly-backend","DesiredCount":0}
   ```
   Give the scheduler role `ecs:UpdateService`.
2. Create a second schedule that calls `aws-sdk:rds:stopDBInstance` with `{"DbInstanceIdentifier":"tulydb"}`.
3. Add morning schedules to start them again, or start them manually.
4. Create an **EventBridge rule** on the `ECS Task State Change` event with `lastStatus=STOPPED` → SNS `tuly-alerts`.

---

## Lab 23 — API Gateway + Lambda
🟢 **Services:** API Gateway (HTTP API), Lambda, usage plans/throttling (REST API), API keys

**Goal:** Expose a small, read-only, rate-limited **public stock-check API** for partners, separate from the ERP backend.

**Steps**
1. Create a Lambda `tuly-stock-check` in the VPC (private subnets, `sg-app`). It queries the stock table in RDS read-only, using `psycopg` from a layer and DB credentials from Secrets Manager. The simpler variant: call the ECS backend's `StockCheckController` through the internal ALB.
2. Create an **HTTP API** with route `GET /stock/{itemCode}` → Lambda.
3. Add throttling: 10 rps, burst 20.
4. *Compare:* build the same route as a **REST API** with an API key and a usage plan. Note the differences in features and price.

**Learn:** HTTP vs REST APIs, Lambda in a VPC (ENIs, cold starts), RDS Proxy (read about it: why Lambda + RDS needs connection pooling).

---

## Lab 24 — Step Functions
🟢 **Services:** Step Functions (Standard workflows), Lambda, S3, SNS

**Goal:** Build a month-end workflow:
**query sales totals** → **render a CSV** → **put it in S3 under `reports/`** → **email a presigned link**.

**Steps**
1. Write 2 small Lambdas: `build-sales-csv` (queries RDS and writes to S3) and `presign-and-notify`.
2. Create a state machine: Task → Task, with a `Retry` on the DB step and a `Catch` → SNS `tuly-alerts`.
3. Trigger it with EventBridge Scheduler on the 1st of each month.

**Learn:** orchestration vs choreography (compare with Lab 21), visual debugging of executions.

---

# Stage 8: Scaling and data

## Lab 25 — ElastiCache
🟡 **Services:** ElastiCache Serverless (Valkey or Redis OSS)

**Goal:** Fix gap #7 so the backend can run with **2+ tasks**.

**Steps**
1. Create a serverless Valkey cache in private-a/b, with an SG allowing 6379 from `sg-app`.
2. **Code exercise:**
   - Add `spring-boot-starter-data-redis`.
   - Switch `CacheConfig` from Caffeine to `RedisCacheManager` with a TTL, under a `redis` profile. The `codes`, `party` and `items` caches then become shared.
   - Optional: move SSE fan-out to Redis pub/sub.
3. Scale the ECS service to 2 tasks. Edit an item through one task and confirm the change is visible from the other.
4. Add ECS **Service Auto Scaling**: target tracking on `ALBRequestCountPerTarget`, min 2, max 4. Load-test with `hey` or `k6`.

**Clean up:** Delete the cache when you're done. Serverless ElastiCache has a minimum charge.

---

## Lab 26 — Backup and disaster recovery
🟢/🟡 **Services:** AWS Backup, RDS snapshots and PITR, S3 replication

**Steps**
1. Create an **AWS Backup** plan: daily, 7-day retention, assigned by tag `Project=tulydigital`. It covers RDS and EBS.
2. **Point-in-time restore** RDS to a new instance at "5 minutes ago". Point a test task at it.
3. Enable **S3 Cross-Region Replication** of the uploads bucket to a second region. Versioning is already on from Lab 3.
4. Write a one-page **runbook** in `docs/`: RTO/RPO, and the steps to restore the DB and switch the app over.

---

## Lab 27 — Athena
🟢 **Services:** Athena, Glue Data Catalog, S3

**Steps**
1. Enable **ALB access logs** to an S3 bucket.
2. In Athena, create the `alb_logs` table using AWS's documented DDL for ALB logs.
3. Query the top 10 slowest `/api/*` paths and the 4xx/5xx breakdown by path.
4. Do the same for the CloudTrail bucket from Lab 15: who did what yesterday.

**Learn:** schema-on-read, partitioning, pay-per-TB-scanned (always add a `LIMIT` and filter by date).

---

# Stage 9: DevOps and IaC

## Lab 28 — GitHub Actions with OIDC
🟢 **Services:** IAM OIDC identity provider, IAM roles, ECR, ECS (plus GitHub Actions)

**Goal:** Every push to `main` builds, pushes to ECR, and deploys to ECS, with **no AWS keys stored in GitHub**.

**Steps**
1. IAM → Identity providers → add **OpenID Connect**: URL `https://token.actions.githubusercontent.com`, audience `sts.amazonaws.com`.
2. Create the role `github-deploy`:
   - Its trust policy is conditioned on `token.actions.githubusercontent.com:sub` = `repo:<owner>/tulydigitalerp:ref:refs/heads/main`.
   - Permissions: ECR push to the 2 repos, `ecs:RegisterTaskDefinition`, `ecs:UpdateService`, `ecs:DescribeServices`, and `iam:PassRole` on the 2 ECS roles.
3. Create the workflow `.github/workflows/deploy.yml`:
   ```yaml
   name: deploy
   on: { push: { branches: [main] } }
   permissions: { id-token: write, contents: read }
   jobs:
     deploy:
       runs-on: ubuntu-latest
       steps:
         - uses: actions/checkout@v4
         - uses: aws-actions/configure-aws-credentials@v4
           with:
             role-to-assume: arn:aws:iam::<ACCOUNT_ID>:role/github-deploy
             aws-region: <REGION>
         - uses: aws-actions/amazon-ecr-login@v2
           id: ecr
         - name: Build and push backend
           run: |
             IMG=${{ steps.ecr.outputs.registry }}/tulydigital/backend:${GITHUB_SHA::7}
             docker build --target backend -t $IMG .
             docker push $IMG
             echo "IMG=$IMG" >> $GITHUB_ENV
         - uses: aws-actions/amazon-ecs-render-task-definition@v1
           id: td
           with: { task-definition: ecs/backend-task.json, container-name: backend, image: "${{ env.IMG }}" }
         - uses: aws-actions/amazon-ecs-deploy-task-definition@v2
           with:
             task-definition: ${{ steps.td.outputs.task-definition }}
             cluster: tuly
             service: tuly-backend
             wait-for-service-stability: true
   ```
4. Add a frontend job: `npm ci && npm run build` → `aws s3 sync` → `aws cloudfront create-invalidation`.
5. Add a PR workflow that runs `./gradlew test` and `npm run lint` (Plan.md Phase 1).

**Verify:** Merge a trivial change and watch it reach production without touching the console.

---

## Lab 29 — CodeBuild + CodePipeline
🟡 **Services:** CodeConnections (GitHub), CodeBuild, CodePipeline, ECS deploy action

Rebuild Lab 28 the AWS-native way, to compare the two approaches:
1. Write `buildspec.yml` that logs in to ECR, runs `docker build --target backend`, pushes, and writes `imagedefinitions.json`:
   ```json
   [{"name":"backend","imageUri":"..."}]
   ```
2. Create a pipeline: Source (GitHub via CodeConnections) → Build (CodeBuild, privileged mode for Docker) → Deploy (Amazon ECS action).
3. Add a **manual approval** stage before deploy.

**Learn:** where each tool fits, and the costs (CodePipeline V2 bills per action-minute).

---

## Lab 30 — Infrastructure as Code
🟢 **Services:** CloudFormation (stacks, change sets, drift detection), then AWS CDK *or* Terraform

**Steps**
1. **CloudFormation:** write `infra/cfn/storage.yaml` for the uploads bucket, the ECR repos and the S3 policy.
   - Deploy it with `aws cloudformation deploy --stack-name tuly-storage --template-file ...`.
   - Change a property by hand in the console, then run **drift detection**.
2. Pick one tool and rebuild the **whole** stack (VPC, RDS, ECS service, ALB, CloudFront, alarms) from code:
   - **CDK (Java or TypeScript):** `ApplicationLoadBalancedFargateService` does Lab 11 in about 30 lines.
   - **Terraform:** the `terraform-aws-modules/vpc`, `rds` and `ecs` modules. Keep state in S3 with a lock.
3. Tear everything down and recreate it with one command. That proves the setup is reproducible.

---

## Lab 31 — EKS (optional)
🔴🔴 **Services:** EKS, eksctl, AWS Load Balancer Controller, IRSA / EKS Pod Identity

Only do this after Plan.md Phase 4.1 (local Kind/Minikube). Budget ~$4–6 for one day.
1. `eksctl create cluster --name tuly --region $AWS_REGION --nodes 2 --node-type t3.medium`
2. Install the **AWS Load Balancer Controller**. Deploy the backend `Deployment` + `Service` + `Ingress`, with probes on `/actuator/health/liveness` and `/actuator/health/readiness`.
3. Give the pod S3 access with **EKS Pod Identity**, which is the Kubernetes equivalent of the ECS task role.
4. **Delete the cluster the same day:** `eksctl delete cluster --name tuly`.

---

# Stage 10: Cost

## Lab 32 — Cost management and teardown
🟢 **Services:** Cost Explorer, cost allocation tags, Budgets, Compute Optimizer, Trusted Advisor, Resource Groups and Tag Editor

**Steps**
1. **Billing → Cost allocation tags:** activate `Project` and `Lab`. They show up in Cost Explorer within about 24h.
2. In Cost Explorer, group by service and then by tag `Lab`. Find which lab cost the most.
3. In **Tag Editor**, search all regions for `Project=tulydigital` to get the full inventory.
4. Teardown checklist, in order:
   - [ ] EKS cluster
   - [ ] ECS services (desired 0) → services → cluster
   - [ ] ALB, target groups
   - [ ] NAT Gateway, Elastic IPs, interface VPC endpoints
   - [ ] ElastiCache
   - [ ] RDS: final snapshot, then delete; also delete old manual snapshots
   - [ ] EC2 instances, unattached EBS volumes, AMIs and their snapshots
   - [ ] CloudFront: disable, then delete; WAF web ACL
   - [ ] Lambda, API Gateway, Step Functions, schedules, SQS, SNS, DynamoDB
   - [ ] Empty and delete S3 buckets (including all versions)
   - [ ] ECR repositories, Secrets Manager secrets (7-day recovery window), KMS keys (scheduled deletion)
   - [ ] GuardDuty, Security Hub, Config recorder, CloudTrail trail
   - [ ] CloudWatch log groups, dashboards, alarms
   - [ ] Route 53 hosted zone (if no longer needed)
   - [ ] VPC (last)

---

## Appendix — Target architecture

What you have built by the end of Lab 28:

```
                  Route 53 (erp.example.com)
                           │
                     ┌─────▼──────┐   WAF (rate limit /api/auth/*)
  Browser ──HTTPS──► │ CloudFront │
                     └──┬──────┬──┘
              /*        │      │   /api/*
         ┌──────────────▼┐    ┌▼────────────────────┐
         │ S3 (frontend  │    │ ALB (public subnets)│
         │ static export)│    └─────────┬───────────┘
         └───────────────┘              │ :8080, /actuator/health
                              ┌─────────▼──────────────────────┐
                              │ ECS Fargate: tuly-backend (2+) │ private subnets
                              │ task role → S3, SNS, KMS       │
                              └──┬──────────┬──────────┬───────┘
                                 │          │          │
                   ┌─────────────▼┐   ┌─────▼─────┐  ┌─▼──────────────┐
                   │ RDS Postgres │   │ElastiCache│  │ S3 uploads     │──► Lambda ──► DynamoDB
                   │ (private)    │   │  Valkey   │  │ (SSE-KMS)      │
                   └──────────────┘   └───────────┘  └────────────────┘
   Secrets Manager / Parameter Store ─► injected into tasks at start
   SNS ─► SQS ─► Lambda ─► SES          EventBridge Scheduler / Step Functions
   CloudWatch (logs, alarms, dashboard) · CloudTrail · Config · GuardDuty · Backup
   GitHub Actions ──OIDC──► ECR + ECS deploy
```

---

## Progress tracker

| Lab | Topic | Done | Date | Notes / cost |
|---|---|---|---|---|
| 1 | Account, budget, CLI | [ ] | | |
| 2 | IAM | [ ] | | |
| 3 | S3 uploads | [ ] | | |
| 4 | S3 + CloudFront frontend | [ ] | | |
| 5 | VPC | [ ] | | |
| 6 | EC2 + Compose + SSM | [ ] | | |
| 7 | RDS | [ ] | | |
| 8 | Secrets Manager / Parameter Store | [ ] | | |
| 9 | ECR | [ ] | | |
| 10 | ALB + ASG | [ ] | | |
| 11 | ECS Fargate | [ ] | | |
| 12 | CloudFront + ALB one domain | [ ] | | |
| 13 | Route 53 + ACM | [ ] | | |
| 14 | CloudWatch + SNS | [ ] | | |
| 15 | CloudTrail, Config, GuardDuty, Security Hub | [ ] | | |
| 16 | Systems Manager | [ ] | | |
| 17 | WAF | [ ] | | |
| 18 | KMS | [ ] | | |
| 19 | VPC endpoints | [ ] | | |
| 20 | Lambda + S3 + DynamoDB | [ ] | | |
| 21 | SNS + SQS + SES | [ ] | | |
| 22 | EventBridge Scheduler | [ ] | | |
| 23 | API Gateway + Lambda | [ ] | | |
| 24 | Step Functions | [ ] | | |
| 25 | ElastiCache | [ ] | | |
| 26 | Backup / DR | [ ] | | |
| 27 | Athena | [ ] | | |
| 28 | GitHub Actions OIDC | [ ] | | |
| 29 | CodeBuild + CodePipeline | [ ] | | |
| 30 | CloudFormation + CDK/Terraform | [ ] | | |
| 31 | EKS (optional) | [ ] | | |
| 32 | Cost + teardown | [ ] | | |

**Services covered (40+):** IAM, IAM Identity Center, Budgets, Billing, S3, CloudFront, VPC, EC2, EBS, Auto Scaling, ELB/ALB, RDS, Secrets Manager, Systems Manager, ECR, ECS, Fargate, Route 53, ACM, CloudWatch, SNS, CloudTrail, Config, GuardDuty, Security Hub, Access Analyzer, WAF, KMS, PrivateLink, Lambda, DynamoDB, SQS, SES, EventBridge, API Gateway, Step Functions, ElastiCache, AWS Backup, Athena, Glue, CodeBuild, CodePipeline, CloudFormation, CDK, EKS, Cost Explorer, Inspector.
