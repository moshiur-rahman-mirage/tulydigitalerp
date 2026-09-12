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
