# TaskFlow - Employee Task Tracker

Spring Boot 3.5 / Java 25 / Thymeleaf / Bootstrap 5 / Chart.js / MySQL.

## Run locally
1. Install JDK 25 + Maven + MySQL (or MariaDB).
2. `mvn spring-boot:run`  (DB defaults: localhost:3306, db `task_tracker`, user `root`/`root`; override with env vars below)
3. Open http://localhost:8080

On first start, the app creates the eight employee accounts below if the users table is empty. No projects or tasks are seeded. Existing database records are not deleted or changed.

| Role | Username | Password |
|---|---|---|
| Employee | Vijay, Ashwin, Aparna, Prerna, Shivansh, Manish, Bhavesh, Bhavika | emp123 |

Set `INITIAL_USER_PASSWORD` to change the password used for newly seeded accounts.

## Railway deploy
1. Push this folder to GitHub.
2. Railway -> New Project -> **Provision MySQL**.
3. Railway -> New -> **GitHub Repo** (this repo). It detects the `Dockerfile`.
4. In the app service -> Variables, add (use Railway's reference variables):
   - `MYSQLHOST` = `${{MySQL.MYSQLHOST}}`
   - `MYSQLPORT` = `${{MySQL.MYSQLPORT}}`
   - `MYSQLDATABASE` = `${{MySQL.MYSQLDATABASE}}`
   - `MYSQLUSER` = `${{MySQL.MYSQLUSER}}`
   - `MYSQLPASSWORD` = `${{MySQL.MYSQLPASSWORD}}`
   - `INITIAL_USER_PASSWORD` = a strong initial password
5. Settings -> Networking -> **Generate Domain**. Railway sets `PORT` itself.

## Flow
`ASSIGNED -> IN_PROGRESS -> TASK_DONE -> TESTING_DONE -> COMMIT_DONE`, `ON_HOLD` (reason required) from any open stage.
Aging = assigned date to commit-done (or now if open), minus hold time.
