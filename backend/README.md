# Module structure (modular monolith)

The backend is one Spring Boot application split into business modules. Each
top-level package under `com.moshiur.tulydigital` is a module:

| Module | Contents | May use |
| --- | --- | --- |
| `shared` | Shared kernel: `BaseEntity`, `CommonService`/`BaseController`, transaction DTOs, file storage, exception handling, `CurrentUser` | — |
| `identity` | JWT login, roles and permissions (`access`), user accounts | `shared`, `audit`, `masterdata` |
| `license` | License generation and startup check | — |
| `audit` | Change log (`dblog`) and query log | `shared` |
| `masterdata` | Business, codes, parties, products, employees | `shared`, `audit` |
| `inventory` | Purchase receive (GRN), purchase return, stock check | `shared`, `audit`, `masterdata` |
| `sales` | Sales invoices and sales returns | `shared`, `audit`, `masterdata` |
| `finance` | Payments, collections, adjustments, cash flow | `shared`, `audit` |
| `dashboard` | Dashboard summary | — |
| `demo` | Demo data seeder (`test` profile) | — |

Inside a module, code is grouped as `web` (controllers), `service`,
`repository`, `domain` (entities and IDs), `dto` and `config`.

Rules:

- A module's sub-packages are internal. Another module may only use the
  types in its base package or in a package marked `@NamedInterface`.
  `masterdata` exposes `MasterDataLookup` and its `domain` entities;
  `audit` exposes `ChangeLogService`. `shared` is an open module.
- Modules must not form dependency cycles, and `shared` depends on no other module.
- Use constructor injection, so dependencies between modules are visible.
- Controllers (`web`) only translate HTTP: read parameters, call one service
  method, wrap the result. Validation, persistence, number generation and
  change logging live in services; a rule failure is a `BusinessRuleException`
  (HTTP 400). `LayeringTests` enforces that `web` code never touches
  repositories, `JdbcTemplate`/`EntityManager` or `ChangeLogService.logChanges`.

`ModularityTests` checks these rules with Spring Modulith and fails the build
on a violation. It also writes module diagrams to `build/spring-modulith-docs`:

```bash
./gradlew test --tests com.moshiur.tulydigital.ModularityTests
```

Package names matter to two aspects: `SearchValidationAspect` applies to every
`..web` package, and `QueryLoggingAspect` to every `..repository` and
`..service` package.

# Test/demo environment

Create the separate PostgreSQL database and load the same schema used by the
normal database before starting the backend with the `test` profile:

```bash
createdb -U postgres test
psql -U postgres -d test -f ../postgres/init.sql
Select `Backend - test demo` from VS Code's Run and Debug profile list.
```

The test profile connects to `localhost:5432/test`. On startup it refreshes a
small demo dataset using the current date, including these credentials:

| User | Password |
| --- | --- |
| `admin` | `admin` |
| `user` | `user` |

The runner is active only for the `test` profile and uses business ID `9001`.
It also refuses to start if the resolved datasource is not the `test` database,
so a stale `SPRING_DATASOURCE_URL` cannot modify `tulydb`. It inserts demo
Receive, Sales, Return, and Adjustment records at startup and then every 20
seconds. Select `Backend - dev` or `Backend - prod` for the other profiles.

The shared profile setting is in `application.properties`; the IDE launch
configurations are stored in `.vscode/launch.json`.
"# tulybackend" 
