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

Conventions (not checked by the build; keep them in code review):

- Other modules use only a module's public API: `masterdata` exposes
  `MasterDataLookup` and its `domain` entities; `audit` exposes
  `ChangeLogService`. Everything in `shared` may be used by any module.
- Modules must not form dependency cycles, and `shared` depends on no other module.
- Use constructor injection, so dependencies between modules are visible.
- Controllers (`web`) only translate HTTP: read parameters, call one service
  method, wrap the result. Validation, persistence, number generation and
  change logging live in services; a rule failure is a `BusinessRuleException`
  (HTTP 400). `LayeringTests` enforces that `web` code never touches
  repositories, `JdbcTemplate`/`EntityManager` or `ChangeLogService.logChanges`.

Package names matter to two aspects: `SearchValidationAspect` applies to every
`..web` package, and `QueryLoggingAspect` to every `..repository` and
`..service` package.

# Database migrations (Flyway)

`src/main/resources/db/migration` holds the schema. `V1__baseline_schema.sql` is
`postgres/init.sql`. Flyway is off by default (`application.properties`) and on
in the `dev` and `demo` profiles. A database that already has the schema but no
Flyway history is baselined at V1 instead of running it again. Put schema
changes in new `V2__...`, `V3__...` files.

# Demo data (`demo` profile)

`src/main/resources/db/demo/R__demo_data.sql` loads two complete demo businesses
into their own database:

| Business | Contents |
| --- | --- |
| 20001 Tuly Demo Traders Ltd. | 5 stores (1 closed), 12 employees, 11 users, 8 suppliers, 14 customers, 30 products, ~4 months of purchases, sales, returns, payments, collections and adjustments |
| 20002 Jamuna Hardware & Electric | a small second business, for checking tenant isolation |

```bash
createdb -U postgres tulydemo        # once; Flyway builds the schema and the data
./gradlew bootRun -Pprofile=demo     # or "Backend - demo" in VS Code; needs JWT_SECRET
```

Every demo user's password is `Demo@123`. For example, `admin@tulydemo.test`
(ADMIN), `gulshan@tulydemo.test` (USER, one store), `store@tulydemo.test`
(INVENTORY) and `owner@jamunademo.test` (business 20002). The full list is at
the top of the script. Each business's newest documents are left Open so the
confirm flow can be tried.

The script is a repeatable migration. Whenever the file changes, Flyway deletes
everything in businesses 20001 and 20002 and loads it again. Dates are relative
to the day it ran. To reload with today's dates, drop and recreate `tulydemo`.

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
