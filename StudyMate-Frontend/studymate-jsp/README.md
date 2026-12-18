# StudyMate

StudyMate is a full-stack study planner and focus tracker built with Spring Boot 3.3.5, Java 17, JSP, MySQL 8, Flyway, and Spring Security.

## Requirements
- JDK 17+
- Maven 3.8+
- MySQL 8.0+

## Database Setup
Create the `studymate` database in MySQL 8:
```sql
CREATE DATABASE IF NOT EXISTS studymate CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Flyway runs `V1__schema.sql` and `V2__seed_techniques.sql` automatically on startup to create all tables and seed the 5 study techniques and their steps.

## Environment Variables
The datasource reads `DB_URL`, `DB_USER`, and `DB_PASSWORD` (with local defaults for `localhost:3306/studymate` and `root`):

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/studymate?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata"
$env:DB_USER="root"
$env:DB_PASSWORD="your_mysql_password"
```

## Run & Test
From `StudyMate-Frontend/studymate-jsp`:

```powershell
# Run unit and MockMvc tests
mvn test

# Start the application
mvn clean spring-boot:run
```

Open `http://localhost:8080/signin.jsp` (or `http://localhost:8080/index.jsp`, which redirects to `signin.jsp` when logged out).

## Pages
- `index.jsp` — Dashboard (goal progress, stats, due tasks, next 5 upcoming tasks)
- `signin.jsp` / `signup.jsp` — Session-based authentication (BCrypt + CSRF)
- `onboarding.jsp` — Study purpose, daily time, and learning style preferences
- `plan.jsp` — Goal creation, technique recommendation, and study plan generation
- `techniques.jsp` — Pomodoro, Feynman, Active Recall, Spaced Repetition, and Cornell overview
- `session.jsp?id=...` — Guided steps, Pomodoro focus timer, notes, and 1–5 rating
- `progress.jsp` — Completed sessions, streak, 7-day chart, technique ratings, and recent sessions

## Reusable Fragments
Shared layout in `src/main/webapp/WEB-INF/fragments/`:
- `head.jspf`
- `logo.jspf`
- `sidebar.jspf`
- `footer.jspf`
- `auth.jspf`
- `icons.jspf`

CSS and JavaScript: `src/main/webapp/css/index.css`, `src/main/webapp/css/style.css`, `src/main/webapp/js/api.js`, `src/main/webapp/js/app.js`.
