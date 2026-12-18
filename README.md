# TestPilot AI — AI-Powered Test Management & Bug Tracking Platform

![Java](https://img.shields.io/badge/Java-17-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-green) ![Spring AI](https://img.shields.io/badge/Spring%20AI-1.0-brightgreen) ![Hibernate](https://img.shields.io/badge/Hibernate-JPA-blue) ![MySQL](https://img.shields.io/badge/MySQL-8-blue) ![React](https://img.shields.io/badge/React.js-18-skyblue) ![Selenium](https://img.shields.io/badge/Selenium-WebDriver-brightgreen) ![TestNG](https://img.shields.io/badge/TestNG-Automation-red) ![REST Assured](https://img.shields.io/badge/REST%20Assured-API%20Testing-purple) ![Postman](https://img.shields.io/badge/Postman-Collection-orange)

**Version 2.0.0 (Advanced)** — a full-stack Java + QA platform built by a fresher,
for the way Indian IT teams actually work: sprints, Jira-style boards, test
execution, defect life cycles, release reports and AI assistance — developed
*and* tested end-to-end (manual + Selenium UI automation + REST Assured API
automation + Postman).

---

## The problem

Fresher projects in India are usually the same three apps: e-commerce,
food delivery and to-do lists. They show CRUD, but they do not show how
software is delivered in a real company — and for QA roles they show almost
nothing about testing.

TestPilot AI solves a real team problem instead: **one place to plan sprints,
manage test cases, execute them, track defects through their life cycle,
measure release quality, and get AI help writing test cases** — the daily
workflow of developers, QA engineers and QA leads in product and service
companies.

## Why this project stands out in interviews

- **It matches two job families at once.** Java Full Stack interviewers see
  Spring Boot layered architecture, Hibernate, REST APIs, JWT authentication,
  SQL aggregation and a React frontend. QA interviewers see STLC, test design,
  bug life cycle, Selenium + TestNG Page Object Model, REST Assured and
  Postman — in the same repository.
- **It is tested like a real product:** 85 manual test cases, an RTM with
  44 requirements, Selenium UI tests, 36 REST Assured API tests and a
  45-request Postman collection.
- **It uses AI honestly:** Spring AI powers the chatbot and insights when an
  API key is configured; a built-in rule-based assistant keeps every AI
  feature demo-able offline, and the UI/API always label which mode answered.
- **It speaks Agile:** sprints, story points, a Kanban board, audit trail and
  QA metrics (pass rate, defect density, defect leakage, ageing) that hiring
  managers recognise from Jira-based teams.

## Feature list

### Authentication & roles
- Register / login with **JWT (HS256)** issued and validated by the backend;
  passwords hashed with **PBKDF2** (JDK crypto) — never stored in plain text.
- Roles: **Admin, QA Lead, Tester, Developer**, enforced on the backend
  (e.g. only Admin/QA Lead can delete projects/sprints → `403` otherwise)
  and reflected in the UI (role badge, hidden delete actions).
- One-click demo logins (below); frontend demo mode works offline.

### Core QA modules
- **Dashboard** — pass rate, test/defect counts, severity charts, sprint
  progress, recent activity.
- **Projects, Test Cases, Defects** — full CRUD, search, filters, sorting,
  pagination; test types Functional/Smoke/Sanity/Regression; statuses
  Pass/Fail/Blocked/Not Run; complete bug life cycle
  New → Assigned → Open → Fixed → Retest → Closed / Reopened.
- **Sprint Board (Agile/Jira-style)** — sprints, user stories/tasks/bugs with
  story points, assignee and priority across To Do / In Progress / In Review /
  Done columns, drag-and-drop or move buttons, sprint/assignee filters.
- **Reports & analytics** — defect density, defect leakage %, reopened rate,
  module-wise pass rate, severity distribution, defect ageing buckets,
  14-day execution trend, **CSV export**.
- **Audit trail & execution history** — every status/life-cycle change is
  recorded with user + timestamp; activity feed with entity filters.
- **Global search** across projects, test cases, defects and stories.

### AI features (Spring AI + honest fallback)
- **Ask TestPilot AI chatbot** with quick actions (generate scenarios, bug
  life cycle, severity help, sprint risk, smoke vs sanity, draft a bug report).
- **AI Insights:** generate test cases from a requirement (one-click add to
  Test Cases), duplicate-defect detection (similarity scoring), severity/
  priority recommendation, risky-module prediction from execution history,
  sprint-risk summary with recommendations.
- Every AI response is labelled `spring-ai` or `built-in-fallback`.

### Testing built into the repo
- **Manual:** test plan, 85 test cases (CSV + Markdown), RTM, bug reports,
  STLC summary (`manual-testing/`).
- **UI automation:** Selenium WebDriver + Java + TestNG, Page Object Model,
  explicit waits, data-driven tests (`qa-automation/`).
- **API automation:** REST Assured + TestNG suite for auth, CRUD, pagination,
  reports, AI and search (`api-testing/`).
- **Postman:** importable collection (45 requests) + environment, login
  script auto-saves the JWT (`api-testing/postman/`).

## Tech stack (mapped to my resume skills)

| Layer | Technology | Resume skill it demonstrates |
|---|---|---|
| Backend | Java 17, Spring Boot 3.3, Spring Framework | Core/advanced Java, Spring Boot |
| AI | Spring AI `ChatClient` + built-in fallback | Spring AI |
| Persistence | Hibernate / JPA, MySQL 8, SQL | Hibernate, MySQL, SQL queries |
| API | REST APIs, JSON, JWT authentication basics | REST APIs, JWT basics |
| Frontend | React.js, JavaScript, HTML, CSS | React.js, JavaScript, HTML/CSS |
| Manual testing | Test plan, 85 cases, RTM, bug reports | SDLC/STLC, test design, bug life cycle |
| UI automation | Selenium WebDriver + Java, TestNG, POM | Selenium, TestNG, POM, data-driven |
| API testing | REST Assured, Postman collection | REST Assured, Postman |
| Process | Sprint board, story points, audit trail | Agile/Scrum, Jira concepts |
| Build/tools | Maven, Git/GitHub | Maven, Git, GitHub |

## Architecture

```mermaid
flowchart LR
    subgraph Frontend["React.js Frontend (JavaScript, HTML, CSS)"]
        UI[Dashboard / Sprint Board / Reports / AI Insights]
        CHAT[Ask TestPilot AI Chatbot]
    end
    subgraph Backend["Spring Boot Backend (Java 17)"]
        AUTH[JWT Auth + Roles]
        CTRL[REST Controllers]
        SVC[Service Layer]
        AI[Spring AI + Built-in Fallback]
        REPO[Hibernate / JPA Repositories]
    end
    DB[(MySQL)]
    UI -->|REST + Bearer JWT| CTRL
    CHAT -->|REST + Bearer JWT| CTRL
    CTRL --> AUTH
    CTRL --> SVC
    SVC --> AI
    SVC --> REPO
    REPO --> DB
```

Layered backend: `controller -> service -> repository -> entity`, DTOs for API
payloads, bean validation, global exception handling (400/401/403/409/404),
CORS for the React app, and a data seeder so the app is demo-ready on first run.

## Demo accounts

Seeded automatically (passwords stored only as PBKDF2 hashes):

| Role | Email | Password |
|---|---|---|
| Admin | `admin@testpilot.local` | `Admin@123` |
| QA Lead | `lead@testpilot.local` | `Lead@123` |
| Tester | `tester@testpilot.local` | `Tester@123` |
| Developer | `dev@testpilot.local` | `Dev@123` |

> Demo convenience note: registration lets you pick any role so recruiters can
> try every view. In production, role assignment would be admin-controlled.

## How to run

### Prerequisites
- JDK 17+, Maven 3.9+, MySQL 8, Node.js 18+ (frontend only)

### 1. Database
The backend auto-creates the `testpilot_ai` database and tables
(Hibernate `ddl-auto=update`) and seeds demo data on first run.
`database/schema.sql` + `database/seed-data.sql` are provided if you prefer
creating the schema manually with SQL.

### 2. Backend (Spring Boot, port 8080)
```bash
cd backend
# optional environment variables (defaults shown in application.properties)
export DB_USERNAME=root
export DB_PASSWORD=your_mysql_password
export JWT_SECRET=a-long-random-secret-for-your-machine
export OPENAI_API_KEY=your_key   # optional; without it AI uses built-in fallback
mvn spring-boot:run
```

### 3. Frontend (React, port 5173)
```bash
cd frontend
npm install
npm run dev
```
Open http://localhost:5173 and use a demo account above.
If the backend is not running, the UI enters a clearly-labelled **demo mode**
with seed data so every screen can still be explored.

### 4. Selenium UI tests
```bash
cd qa-automation
mvn test -DbaseUrl=http://localhost:5173
```
(Frontend + Chrome required; see `qa-automation/README.md`.)

### 5. REST Assured API tests
```bash
cd api-testing
mvn test -DbaseUrl=http://localhost:8080
```
(Backend + MySQL required; see `api-testing/README.md`.)

### 6. Postman
Import `api-testing/postman/TestPilot-AI.postman_collection.json` and
`TestPilot-AI.postman_environment.json`, select the environment, run
**Auth → Login** first (the JWT is saved automatically), then any request.

## API overview

All endpoints except `/api/auth/**` require `Authorization: Bearer <token>`.
List endpoints accept `page`, `size`, `sortBy`, `direction`, `search` and
filters, returning `{content, page, size, totalElements, totalPages}`.

| Area | Endpoints |
|---|---|
| Auth | `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me` |
| Dashboard | `GET /api/dashboard` |
| Projects | `GET/POST /api/projects`, `GET/PUT/DELETE /api/projects/{id}` |
| Test Cases | `GET/POST /api/test-cases`, `GET/PUT/DELETE /api/test-cases/{id}`, `GET /api/test-cases/{id}/executions` |
| Defects | `GET/POST /api/defects`, `GET/PUT/DELETE /api/defects/{id}` |
| Sprints & Stories | `GET/POST /api/sprints`, `GET/PUT/DELETE /api/sprints/{id}`, `GET/POST /api/stories`, `GET/PUT/DELETE /api/stories/{id}`, `PATCH /api/stories/{id}/move` |
| Reports | `GET /api/reports/summary`, `/module-pass-rate`, `/defect-ageing`, `/execution-trend`, `/severity-distribution` |
| AI | `POST /api/ai/chat`, `POST /api/ai/generate-test-cases`, `POST /api/ai/duplicate-check`, `POST /api/ai/severity`, `GET /api/ai/risky-modules`, `GET /api/ai/sprint-risk` |
| Search & Audit | `GET /api/search?q=`, `GET /api/activity`, `GET /api/audit` |

## Testing strategy

| Level | What is covered | Where |
|---|---|---|
| Manual | 85 cases: auth/roles, CRUD, sprint board, reports/CSV, AI, API scenarios, pagination/search, audit; functional, smoke, sanity, regression, negative | `manual-testing/` |
| UI automation | Selenium + TestNG + POM: login/roles, dashboard, CRUD, board move, reports export, AI generation, chatbot, search/filter; data-driven with `@DataProvider` | `qa-automation/` |
| API automation | REST Assured + TestNG: JWT auth (401/403), CRUD, pagination shape, lifecycle, reports, AI `mode`, search | `api-testing/` |
| API manual | Postman collection, 45 requests, auto-saved JWT | `api-testing/postman/` |
| Traceability | RTM mapping 44 requirements → manual + automation coverage | `manual-testing/rtm.md` |

## Project structure

```
testpilot-ai/
├── backend/          Spring Boot + Hibernate + Spring AI + JWT (Java 17)
├── frontend/         React.js + JavaScript + HTML/CSS
├── database/         MySQL schema.sql + seed-data.sql
├── qa-automation/    Selenium WebDriver + Java + TestNG (POM)
├── api-testing/      REST Assured suite + Postman collection/environment
└── manual-testing/   Test plan, 85 test cases, RTM, bug reports, STLC
```

## Screenshots to capture for GitHub/LinkedIn
1. Login page with demo accounts
2. Dashboard with metrics and charts
3. Sprint Board with story cards
4. Reports page (pass rate, ageing, trend) + CSV export
5. AI Insights generating test cases from a requirement
6. Chatbot answering a QA question (mode label visible)

## Interview questions this project prepares you for

1. **Explain your project.** Use the 2-minute script below: problem → modules → stack → testing → AI.
2. **Why Spring Boot layered architecture?** Controller handles HTTP, service holds business logic, repository handles data — separation of concerns, easier testing and maintenance.
3. **Hibernate vs JDBC?** Hibernate maps objects to tables, generates SQL, manages sessions/transactions; JDBC is manual SQL and boilerplate. I used JPA repositories with JPQL for aggregation reports.
4. **How does JWT authentication work here?** Login verifies the PBKDF2 password hash, backend issues an HS256-signed token with email/role/expiry, frontend sends `Authorization: Bearer`, a filter validates signature + expiry on every protected request; role checks return 403.
5. **Why hash passwords with PBKDF2 and salt?** Plain text is unsafe; salt defeats rainbow tables, iterations slow brute force, constant-time comparison avoids timing leaks.
6. **How did you implement pagination/sorting?** Spring Data `Pageable` with page/size/sort params and a whitelist of sortable fields; response includes total elements/pages for the UI.
7. **Explain the bug life cycle in your app.** New → Assigned → Open → Fixed → Retest → Closed, or Reopened if retest fails; every transition is audit-logged with user and time.
8. **Smoke vs sanity vs regression?** Smoke = broad shallow build check; sanity = narrow deep check after a fix; regression = re-running existing cases to ensure nothing broke. All three are test-case types in the app.
9. **What is defect density / leakage / ageing?** Density = defects per size unit (here per project / per 100 cases); leakage = defects found in UAT/Production vs total; ageing = how long open defects wait — a release-risk signal.
10. **How does the AI chatbot work?** Spring AI `ChatClient` with a QA system prompt when a key is configured; otherwise a rule-based fallback generates scenarios/bug drafts. The mode is always labelled — no fake AI claims.
11. **How does duplicate-defect detection work?** Tokenise titles/descriptions, Jaccard similarity against existing defects, show matches above a threshold with similarity %.
12. **Selenium framework design?** Page Object Model, explicit waits (no `Thread.sleep`), `data-testid` locators, TestNG `@DataProvider` for data-driven tests, demo login in `BaseTest`.
13. **How do you test APIs?** REST Assured with a reusable spec + JWT helper: status codes, JSON-path assertions, pagination shape, 401/403 negative cases; same flows in Postman for manual checks.
14. **Agile/Scrum in this project?** Sprints with goals, story points, Kanban columns, sprint-risk insight from completion % and remaining points — mirroring Jira workflows.
15. **What would you improve next?** Refresh tokens, email notifications, defect attachments/screenshots, test-run cycles, CI pipeline running Selenium + REST Assured on every push.

## 2-minute project explanation (speak this in interviews)

> "My project is TestPilot AI, an AI-powered test management and bug tracking
> platform. I built it because most fresher projects only show CRUD, but I
> wanted to show how software is actually delivered and tested in a company.
> The backend is Java 17 with Spring Boot in a layered architecture —
> controllers, services, Hibernate repositories — with MySQL, REST APIs and
> JWT authentication with four roles: Admin, QA Lead, Tester and Developer.
> The frontend is React.js with JavaScript and CSS. It has a QA dashboard,
> projects, test cases, defects with the full bug life cycle, a Jira-style
> sprint board with story points, reports like pass rate, defect density,
> leakage and ageing with CSV export, and an audit trail for every change.
> For AI, I used Spring AI to build a chatbot and insights that generate test
> cases from a requirement, detect duplicate defects and recommend severity —
> with an honest built-in fallback so it demos without an API key. Finally, I
> tested it like a real product: 85 manual test cases with an RTM, Selenium
> with Java and TestNG using Page Object Model, REST Assured API tests, and a
> Postman collection. So this one project demonstrates my Java Full Stack
> skills and my QA automation skills together."

## Resume project description (ready to paste)

**TestPilot AI — AI-Powered Test Management & Bug Tracking Platform**
*Java, Spring Boot, Spring AI, Hibernate, MySQL, React.js, JavaScript, HTML, CSS, Selenium, TestNG, REST Assured, Postman*

- Developed an advanced full-stack QA platform with JWT authentication and
  role-based access (Admin/QA Lead/Tester/Developer), layered Spring Boot REST
  APIs, Hibernate/JPA and MySQL, covering Projects, Test Cases, Defects with
  complete bug life cycle, and a Jira-style Agile sprint board with story points.
- Built QA analytics reports (pass rate, defect density, defect leakage,
  defect ageing, execution trend) using JPQL aggregation and Java streams,
  with CSV export, global search, pagination/sorting and a full audit trail.
- Integrated Spring AI chatbot and AI insights — test-case generation from
  requirements, duplicate-defect detection, severity recommendation, risky
  module and sprint-risk prediction — with a labelled built-in fallback mode.
- Built a responsive React.js frontend with protected routes, role-based UI,
  drag-and-drop sprint board, charts and a clearly-labelled offline demo mode.
- Tested end-to-end: 85 manual test cases, test plan, RTM and bug reports
  following STLC; Selenium WebDriver + Java + TestNG UI automation with Page
  Object Model and data-driven tests; REST Assured API automation and a
  45-request Postman collection covering auth, CRUD, reports and AI endpoints.

## Future enhancements
Refresh-token rotation, email notifications, defect screenshot attachments,
test-run cycles with environments, and CI execution of the Selenium +
REST Assured suites.

## Author

**Hari Gowri Gari** — B.Tech Artificial Intelligence & Data Science (2026),
Java Full Stack Developer & QA Automation Tester (fresher).

- Portfolio: https://muse.ai/s/hari-gowri-gari-portfolio-xdo6xpnoxdxuvpxx/RtADafvuPTCScb10GLIaJsm4_KRmrc7YSrScKO2Q4-w
- LinkedIn: https://www.linkedin.com/in/gowrigarihari3032/
- GitHub: https://github.com/hari3032
