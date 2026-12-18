# STLC Summary - How Testing Was Done for TestPilot AI

This project follows the **Software Testing Life Cycle (STLC)** end to end.
Use this page to explain your testing process in interviews.

## 1. Requirement Analysis
- Identified the modules: Auth & Roles, Dashboard, Projects, Test Cases, Defects,
  Sprint Board, Reports, AI Insights, AI Chatbot.
- Listed 44 requirements (see `rtm.md`) and clarified behaviour such as
  pass-rate calculation and bug-life-cycle statuses before coding tests.

## 2. Test Planning
- Wrote `test-plan.md`: scope, approach (manual + Selenium automation + API
  testing with Postman + SQL checks), environment, entry/exit criteria,
  defect process and risks.

## 3. Test Case Development
- Wrote **85 manual test cases** (`test-cases.csv` / `test-cases.md`) covering
  functional, smoke, sanity, regression and negative scenarios.
- Prepared seed/demo data so every module has realistic records to test with.
- Traced every requirement to test cases in the RTM.

## 4. Test Environment Setup
- Frontend: React.js on port 5173 (works in demo mode with seed data).
- Backend: Spring Boot on port 8080 with MySQL database `testpilot_ai`.
- Automation: Selenium WebDriver + Java + TestNG with Page Object Model.

## 5. Test Execution
- **Smoke testing** first on every build: dashboard loads, navigation works,
  create flows work (TC001, TC017, TC043).
- **Functional testing** of CRUD, search, filters, validation and chatbot.
- **Sanity testing** after small changes (e.g. login error-message fix).
- **Regression testing** after fixes: re-run regression cases (TC019, TC025,
  TC046) plus the Selenium suite (`mvn test` in `qa-automation/`).
- **API testing** with Postman and REST Assured for status codes, JWT auth
  (401/403), pagination shape and error JSON (TC047, TC048, TC075-TC080).
- **Database testing** with SQL queries to confirm records and counts.
- Defects logged in the Defects module and moved through the bug life cycle:
  New → Assigned → Open → Fixed → Retest → Closed / Reopened.

## 6. Test Cycle Closure
- Dashboard gives closure metrics: total cases, pass rate, open defects by
  severity.
- Exit criteria: smoke pass, no open Critical/Major defects, pass rate ≥ 90%.
- Lessons learnt and sample bug reports are documented in `bug-reports.md`.

## Testing types demonstrated in this project
Manual testing • Functional • Smoke • Sanity • Regression • Negative testing •
Automation testing (Selenium + Java + TestNG + POM + data-driven) •
API testing (Postman / REST Assured) • Database testing (SQL)
