# Test Plan - TestPilot AI

| Item | Detail |
|---|---|
| Project | TestPilot AI - AI-Powered Test Management & Bug Tracking Platform |
| Version | 2.0.0 |
| Prepared by | Hari Gowri Gari (QA / Java Full Stack) |
| Application type | Web application - React.js frontend, Spring Boot REST APIs with JWT auth, MySQL database, Spring AI chatbot + AI Insights |

## 1. Objective
Verify that TestPilot AI correctly supports QA activities: authenticated,
role-based access; project management; test-case management
(functional/smoke/sanity/regression); defect tracking with the full bug life
cycle; sprint board planning; dashboard metrics and reports; and the AI
chatbot / AI Insights assistant.

## 2. Scope
### In scope
- Authentication and roles: login, register, demo accounts, invalid-login
  handling, session persistence, logout, role permissions (ADMIN / QA_LEAD /
  TESTER / DEVELOPER)
- Dashboard metrics, charts, recent activity and activity/audit feed
- Projects CRUD, search, status filter, pagination and sorting
- Test Cases CRUD, type/priority/status, project linking, search and filters
- Defects CRUD, severity/priority, bug-life-cycle status flow, test-case linking
- Sprint board: sprints, stories, moving stories between columns
- Reports: summary, module pass rate, defect ageing, execution trend,
  severity distribution, CSV export
- AI Insights: generate test cases, duplicate check, severity suggestion,
  risky modules, sprint risk; AI chatbot answers and quick actions
  (Spring AI mode and built-in assistant/fallback mode - `mode` field)
- Global search across modules
- REST API testing: status codes, JSON body, JWT auth (401/403), pagination
  shape, validation errors
- Responsive UI on desktop and mobile widths

### Out of scope
- Performance/load testing and security penetration testing
- Third-party AI model accuracy beyond response relevance
- Email delivery (password-reset mail, notifications) beyond UI/API behaviour

## 3. Test approach
- **Manual testing:** 85 test cases in `test-cases.csv` / `test-cases.md`
  covering functional, smoke, sanity, regression, negative, auth/roles,
  sprint board, reports, AI insights and API scenarios (STLC: requirement
  analysis, test planning, test case development, environment setup,
  execution, closure - see `stlc-summary.md`).
- **UI automation:** Selenium WebDriver with Java + TestNG, Page Object Model,
  explicit waits, data-driven tests, auto demo-login in `BaseTest` - see
  `../qa-automation/` (10 test classes).
- **API automation:** REST Assured with Java + TestNG - base spec with Bearer
  JWT login helper, status/JSON-path/response-time assertions, data-driven
  demo accounts and report endpoints - see `../api-testing/` (8 test classes).
- **Manual API testing:** Postman collection + environment in
  `../api-testing/postman/` (login request auto-saves the JWT to `{{token}}`).
- **Database testing:** SQL queries to verify records in MySQL
  (`SELECT status, COUNT(*) FROM test_cases GROUP BY status;` etc. - see
  `../database/schema.sql`).
- **Exploratory / retesting:** exploratory charters around board drag-and-drop,
  CSV export and AI outputs; retesting of every fixed defect before regression.

## 4. Test environment
| Component | Detail |
|---|---|
| Frontend | React.js (Vite) on http://localhost:5173 |
| Backend | Spring Boot on http://localhost:8080 (JWT-protected APIs) |
| Database | MySQL 8, database `testpilot_ai` |
| Demo accounts | admin@testpilot.local/Admin@123, lead@testpilot.local/Lead@123, tester@testpilot.local/Tester@123, dev@testpilot.local/Dev@123 |
| Browsers | Google Chrome (latest); UI also checked at mobile width |
| Tools | Selenium + TestNG, REST Assured + TestNG, Postman, MySQL Workbench / SQL client |

## 5. Entry and exit criteria
**Entry:** frontend and backend build successfully; database seeded with demo
users and sample data; test cases reviewed; login works for all demo roles.
**Exit:** all smoke cases pass; no open Critical/Major defects; pass rate of
executed cases is at least 90%; Selenium and REST Assured regression suites
pass after fixes; role-permission (403) and unauthenticated (401) checks pass.

## 6. Defect management
- Log every failure in the Defects module and link the failed test case.
- Severity: Critical / Major / Minor / Trivial. Priority: High / Medium / Low.
- Life cycle: New → Assigned → Open → Fixed → Retest → Closed / Reopened.
- Sample bug reports: `bug-reports.md`.

## 7. Risks
- AI answers vary when a real AI model is configured - verify relevance and the
  `mode` field, not exact wording. The built-in assistant gives deterministic
  demo answers.
- Demo mode data is local only; persistence, auth and role checks must run in
  backend mode with seeded demo users.
- JWT expiry during long test runs can cause 401s - re-login / refresh the
  Postman `{{token}}` variable when that happens.
- Board drag-and-drop is hard to automate reliably - Selenium tries
  drag-and-drop and falls back to the per-card move button.
- CSV export content depends on current data - verify headers and row counts
  against the Reports page rather than fixed values.

## 8. Deliverables
Test plan (this file), test cases (CSV + Markdown), bug report template with
samples, RTM, STLC summary, Selenium automation suite, REST Assured API suite,
Postman collection/environment and test reports.
