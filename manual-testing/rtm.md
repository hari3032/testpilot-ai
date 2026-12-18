# Requirement Traceability Matrix (RTM) - TestPilot AI

| Req ID | Requirement | Test Cases | Automation | Status |
|---|---|---|---|---|
| R1 | Dashboard shows QA metrics (totals, pass/fail/blocked/not run, pass rate, open defects) | TC001, TC002 | DashboardTest | Covered |
| R2 | Dashboard charts: test-case status and open defects by severity | TC003, TC004 | DashboardTest (metrics visible) | Covered |
| R3 | Recent activity is shown on dashboard | TC005 | DashboardTest | Covered |
| R4 | App clearly indicates backend-connected vs demo mode | TC006, TC007 | DashboardTest.verifyModeBanner | Covered |
| R5 | Create, edit and delete projects with validation | TC008-TC012 | ProjectTest | Covered |
| R6 | Search and filter projects | TC013-TC015 | ProjectTest (search) | Covered |
| R7 | Create test cases of type Functional/Smoke/Sanity/Regression with priority and status | TC016-TC020 | TestCaseTest (data-driven) | Covered |
| R8 | Update test-case status and reflect it on dashboard | TC021 | Manual | Covered |
| R9 | Link a test case to a project | TC022 | Manual | Covered |
| R10 | Search and filter test cases | TC023-TC025 | SearchFilterTest | Covered |
| R11 | Delete a test case | TC026 | Manual | Covered |
| R12 | Raise defects with severity, priority and validation | TC027-TC029 | DefectTest | Covered |
| R13 | Move defects through the bug life cycle incl. Reopened | TC030, TC031 | Manual | Covered |
| R14 | Link a defect to a test case | TC032 | Manual | Covered |
| R15 | Search and filter defects | TC033, TC034 | SearchFilterTest | Covered |
| R16 | Delete a defect | TC035 | Manual | Covered |
| R17 | AI chatbot generates test scenarios for a feature | TC037 | ChatbotTest | Covered |
| R18 | AI chatbot explains QA concepts (bug life cycle, smoke vs sanity) | TC038, TC040 | ChatbotTest | Covered |
| R19 | AI chatbot drafts a bug report | TC039 | Manual | Covered |
| R20 | Chatbot quick prompts and empty-message handling | TC036, TC041, TC042 | Manual | Covered |
| R21 | Navigation across all modules | TC043 | All test classes | Covered |
| R22 | Responsive UI on mobile width | TC044 | Manual | Covered |
| R23 | Graceful handling of very long input | TC045 | Manual | Covered |
| R24 | Data persists in MySQL in backend mode | TC046 | Manual + SQL checks | Covered |
| R25 | REST API validation and not-found error responses | TC047, TC048 | Postman + REST Assured | Covered |
| R26 | Login with credentials and one-click demo login for all roles | TC049, TC050 | LoginTest (data-driven) | Covered |
| R27 | Invalid login shows a clear error | TC051 | LoginTest (negative, data-driven) | Covered |
| R28 | Register new user with duplicate-email and password validation | TC052-TC054 | AuthApiTest (register) + Manual | Covered |
| R29 | Role permissions: TESTER cannot delete a project | TC055, TC077 | AuthApiTest (403) + Manual | Covered |
| R30 | Session persists on refresh; logout blocks protected pages | TC056, TC057 | LoginTest (logout) + Manual | Covered |
| R31 | Sprint board with TODO/In Progress/Review/Done columns | TC058, TC062, TC063 | SprintBoardTest | Covered |
| R32 | Create sprints and stories | TC059, TC060 | SprintStoryApiTest + Manual | Covered |
| R33 | Move stories between board columns (UI and PATCH API) | TC061, TC080 | SprintBoardTest, SprintStoryApiTest | Covered |
| R34 | Reports: summary, module pass rate, ageing, trend, severity distribution | TC064, TC065, TC066, TC068 | ReportsTest, ReportsApiTest | Covered |
| R35 | Export reports to CSV | TC067 | ReportsTest (button present/enabled) + Manual | Covered |
| R36 | AI Insights: generate test cases from a requirement | TC069, TC070 | AiInsightsTest (data-driven), AiApiTest | Covered |
| R37 | AI duplicate check and severity suggestion | TC071, TC072 | AiInsightsTest, AiApiTest | Covered |
| R38 | AI risky-modules and sprint-risk insights | TC073 | AiInsightsTest, AiApiTest | Covered |
| R39 | Chatbot quick actions | TC074 | ChatbotTest + Manual | Covered |
| R40 | JWT auth APIs: login token, 401 without token | TC075, TC076 | AuthApiTest, SearchApiTest | Covered |
| R41 | List APIs support pagination, sorting and search | TC078, TC081, TC082 | ProjectApiTest, TestCaseApiTest, DefectApiTest | Covered |
| R42 | Reports/AI APIs respond with data and AI mode field | TC079 | ReportsApiTest, AiApiTest | Covered |
| R43 | Global search across modules | TC083 | SearchApiTest + Manual | Covered |
| R44 | Activity/audit feed records user actions | TC084, TC085 | ReportsApiTest (activity) + Manual | Covered |

**Coverage summary:** 44 requirements, 85 manual test cases, 10 Selenium/TestNG
test classes and 8 REST Assured API test classes (plus a Postman collection).
Every requirement is traced to at least one test case.
