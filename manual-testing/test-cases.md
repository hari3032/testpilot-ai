# TestPilot AI - Manual Test Cases

Total: **85 test cases** (functional, smoke, sanity, regression, negative,
auth/roles, sprint board, reports, AI insights and API testing scenarios).

| Test Case ID | Module | Test Scenario | Type | Priority | Steps | Expected Result | Status |
|---|---|---|---|---|---|---|---|
| TC001 | Dashboard | Verify dashboard loads with all metric cards | Smoke | High | Open the application URL | Dashboard loads; Projects, Total/Passed/Failed/Blocked/Not Run, Open Defects and Pass Rate cards are visible | Not Run |
| TC002 | Dashboard | Verify pass rate calculation | Functional | High | Note Pass/Fail/Blocked counts; calculate Pass/(Pass+Fail+Blocked)*100 | Displayed pass rate matches the calculated value | Not Run |
| TC003 | Dashboard | Verify test case status chart bars | Functional | Medium | Open dashboard and observe status bars | Bars for Pass/Fail/Blocked/Not Run reflect actual counts | Not Run |
| TC004 | Dashboard | Verify open defects by severity chart | Functional | Medium | Compare severity bars with Defects module (excluding Closed) | Counts match open defects per severity | Not Run |
| TC005 | Dashboard | Verify recent activity section | Functional | Low | Open dashboard | Latest test cases and defects are listed with status | Not Run |
| TC006 | Dashboard | Verify mode banner in demo mode | Functional | Medium | Stop backend; refresh frontend | Banner shows Demo mode with seed data; app still works | Not Run |
| TC007 | Dashboard | Verify mode banner when backend is up | Functional | Medium | Start backend; refresh frontend | Banner shows Connected to Spring Boot backend | Not Run |
| TC008 | Projects | Verify create project with valid data | Functional | High | Projects > Add Project > fill name/description/owner/status > Save | Project appears in the list | Not Run |
| TC009 | Projects | Verify project name is mandatory (negative) | Functional | High | Add Project > leave name empty > Save | Validation message 'Project Name is required' is shown | Not Run |
| TC010 | Projects | Verify edit project | Functional | Medium | Edit an existing project name/status > Save | Updated values are displayed | Not Run |
| TC011 | Projects | Verify delete project | Functional | Medium | Delete a project and confirm | Project is removed from the list | Not Run |
| TC012 | Projects | Verify delete cancel keeps project | Functional | Low | Click Delete > Cancel in confirmation | Project remains in the list | Not Run |
| TC013 | Projects | Verify project search by name | Functional | Medium | Search an existing project name keyword | Only matching projects are shown with correct count | Not Run |
| TC014 | Projects | Verify project search with no match | Functional | Low | Search 'zzz-no-match' | No records message is shown | Not Run |
| TC015 | Projects | Verify project status filter | Functional | Medium | Filter by Active / Completed / On Hold | Only projects with selected status are shown | Not Run |
| TC016 | Test Cases | Verify create functional test case | Functional | High | Test Cases > Add > fill title/module/type/priority/status/steps/expected > Save | Test case appears in the list | Not Run |
| TC017 | Test Cases | Verify create smoke test case | Smoke | High | Add test case with Type = Smoke | Case is saved with Smoke badge | Not Run |
| TC018 | Test Cases | Verify create sanity test case | Sanity | Medium | Add test case with Type = Sanity | Case is saved with Sanity badge | Not Run |
| TC019 | Test Cases | Verify create regression test case | Regression | Medium | Add test case with Type = Regression | Case is saved with Regression badge | Not Run |
| TC020 | Test Cases | Verify test case title is mandatory (negative) | Functional | High | Add test case with empty title > Save | Validation message is shown; case not saved | Not Run |
| TC021 | Test Cases | Verify update test case status Pass to Fail | Functional | High | Edit a Pass case, set status Fail > Save; check dashboard | Status updates and dashboard counts/pass rate change | Not Run |
| TC022 | Test Cases | Verify link test case to a project | Functional | Medium | Create case selecting a project | Project name is shown in the list | Not Run |
| TC023 | Test Cases | Verify test case search by module | Functional | Medium | Search 'Cart' | Only cart-related cases are shown | Not Run |
| TC024 | Test Cases | Verify status filter Pass | Functional | Medium | Filter Status = Pass | Only passed cases are shown | Not Run |
| TC025 | Test Cases | Verify type filter Regression | Regression | Medium | Filter Type = Regression | Only regression cases are shown | Not Run |
| TC026 | Test Cases | Verify delete test case | Functional | Medium | Delete a test case and confirm | Case is removed; dashboard total decreases | Not Run |
| TC027 | Defects | Verify raise defect with valid data | Functional | High | Defects > Raise Defect > fill all fields > Save | Defect appears with status New | Not Run |
| TC028 | Defects | Verify defect title is mandatory (negative) | Functional | High | Raise defect with empty title > Save | Validation message is shown | Not Run |
| TC029 | Defects | Verify defect severity values | Functional | Medium | Create defects with Critical/Major/Minor/Trivial | Severity badges display correctly | Not Run |
| TC030 | Defects | Verify bug life cycle transitions | Functional | High | Move a defect New > Assigned > Open > Fixed > Retest > Closed | Each status saves and displays correctly | Not Run |
| TC031 | Defects | Verify reopen a closed defect | Functional | Medium | Edit Closed defect, set Reopened > Save | Status shows Reopened and defect counts as open | Not Run |
| TC032 | Defects | Verify link defect to a test case | Functional | Medium | Raise defect selecting a linked test case | Linked test case title is shown | Not Run |
| TC033 | Defects | Verify defect search | Functional | Medium | Search a defect keyword | Only matching defects are shown | Not Run |
| TC034 | Defects | Verify severity filter Critical | Functional | Medium | Filter Severity = Critical | Only critical defects are shown | Not Run |
| TC035 | Defects | Verify delete defect | Functional | Low | Delete a defect and confirm | Defect is removed from the list | Not Run |
| TC036 | AI Chatbot | Verify chatbot greeting | Functional | Low | Open Ask TestPilot AI | Welcome message from the bot is displayed | Not Run |
| TC037 | AI Chatbot | Verify chatbot generates test scenarios | Functional | High | Ask 'Generate test cases for login page' | Reply includes positive, negative, UI and regression scenarios for login | Not Run |
| TC038 | AI Chatbot | Verify chatbot explains bug life cycle | Functional | High | Ask 'Explain bug life cycle' | Reply lists New to Closed/Reopened steps | Not Run |
| TC039 | AI Chatbot | Verify chatbot drafts a bug report | Functional | Medium | Ask 'Draft a bug report for search not working' | Reply contains title, steps, expected/actual, severity fields | Not Run |
| TC040 | AI Chatbot | Verify chatbot smoke vs sanity answer | Functional | Medium | Ask 'Smoke vs sanity testing' | Reply explains breadth vs depth difference | Not Run |
| TC041 | AI Chatbot | Verify quick prompt chips work | Functional | Low | Click a quick-prompt chip | Question is sent and bot replies | Not Run |
| TC042 | AI Chatbot | Verify empty message is not sent (negative) | Functional | Low | Click Send with empty input | No empty message is added to the chat | Not Run |
| TC043 | General | Verify navigation between all modules | Smoke | High | Click Dashboard/Projects/Test Cases/Defects/Chatbot in sidebar | Each page loads with correct heading | Not Run |
| TC044 | General | Verify responsive layout on mobile width | Functional | Medium | Resize browser to mobile width / open on phone | Sidebar collapses; content remains usable without overlap | Not Run |
| TC045 | General | Verify long text handling (negative/boundary) | Functional | Low | Create project/test case with very long title and description | Text is accepted or validated gracefully; layout does not break | Not Run |
| TC046 | General | Verify data persists after refresh (backend mode) | Regression | High | With backend up, create a project and refresh the page | Project still exists (saved in MySQL) | Not Run |
| TC047 | General | Verify API validation error response | Functional | Medium | POST /api/projects with empty name using Postman | 400 response with clear validation message JSON | Not Run |
| TC048 | General | Verify API not-found response | Functional | Low | GET /api/projects/99999 using Postman | 404 response with 'Project not found' message | Not Run |
| TC049 | Auth & Roles | Verify login with valid admin credentials | Smoke | High | Open app; enter admin@testpilot.local / Admin@123; click Login | Login succeeds; dashboard loads with user and role shown | Not Run |
| TC050 | Auth & Roles | Verify one-click demo login for each role | Functional | High | On login screen click demo login for Admin, Lead, Tester and Developer (logout between) | Each demo login succeeds and shows the correct role | Not Run |
| TC051 | Auth & Roles | Verify login with invalid password (negative) | Functional | High | Enter valid email with wrong password; click Login | Clear invalid-credentials error; user stays on login screen | Not Run |
| TC052 | Auth & Roles | Verify register new user | Functional | High | Register with name, unique email, password and role TESTER; submit | Account is created; user is logged in / redirected to dashboard | Not Run |
| TC053 | Auth & Roles | Verify register with duplicate email (negative) | Functional | Medium | Register again with an already registered email | Validation error that email already exists; no duplicate account | Not Run |
| TC054 | Auth & Roles | Verify register with weak/short password (negative) | Functional | Medium | Register with a very short password | Password validation message is shown; account not created | Not Run |
| TC055 | Auth & Roles | Verify TESTER cannot delete a project (role permission) | Functional | High | Login as tester@testpilot.local; try to delete a project | Delete is blocked/hidden or 403 error is shown; project remains | Not Run |
| TC056 | Auth & Roles | Verify session persists after page refresh | Regression | High | Login; refresh the browser page | User remains logged in; dashboard data reloads | Not Run |
| TC057 | Auth & Roles | Verify logout and protected page access | Functional | High | Login; logout; try to open dashboard/projects directly | Login screen is shown; protected pages are not accessible | Not Run |
| TC058 | Sprint Board | Verify sprint board loads with all columns | Smoke | High | Login; open Sprint Board | Board shows TODO, In Progress, Review and Done columns with story cards | Not Run |
| TC059 | Sprint Board | Verify create sprint | Functional | Medium | Create sprint with name, goal and status Active; save | New sprint appears and can be selected on the board | Not Run |
| TC060 | Sprint Board | Verify create story in a sprint | Functional | High | Add story with title, priority and story points to a sprint | Story card appears in the TODO column | Not Run |
| TC061 | Sprint Board | Verify move story between columns | Functional | High | Drag/move a story TODO to In Progress to Review to Done | Card moves each time and status updates after refresh | Not Run |
| TC062 | Sprint Board | Verify story count per column | Functional | Medium | Count cards in each column and compare with column headers | Header counts match actual cards per column | Not Run |
| TC063 | Sprint Board | Verify empty sprint board state | Functional | Low | Open a sprint with no stories | Empty-state message is shown; board layout does not break | Not Run |
| TC064 | Reports | Verify reports page loads with summary | Smoke | High | Login; open Reports | Summary, module pass rate, defect ageing, execution trend and severity distribution sections are visible | Not Run |
| TC065 | Reports | Verify module pass rate values | Functional | Medium | Compare module pass rate with Test Cases module counts per module | Pass rate per module matches Pass/(Pass+Fail+Blocked) calculation | Not Run |
| TC066 | Reports | Verify severity distribution matches open defects | Functional | Medium | Compare severity chart with open defects in Defects module | Counts per severity match (Closed defects excluded) | Not Run |
| TC067 | Reports | Verify Export CSV downloads report file | Functional | High | On Reports click Export CSV; open downloaded file | CSV downloads and opens with correct headers and data rows | Not Run |
| TC068 | Reports | Verify defect ageing and execution trend data | Functional | Low | Open Reports with aged open defects and recent executions | Ageing buckets and trend points reflect actual defect/execution data | Not Run |
| TC069 | AI Insights | Verify generate test cases from requirement | Functional | High | AI Insights; enter 'User can log in with email and password'; click Generate | Generated test cases (positive/negative/UI/regression) are displayed with AI mode indicated | Not Run |
| TC070 | AI Insights | Verify generate with empty requirement (negative) | Functional | Medium | Click Generate with empty requirement input | Validation message is shown; no blank result is generated | Not Run |
| TC071 | AI Insights | Verify duplicate check for existing test case | Functional | Medium | Enter an existing test case title; run duplicate check | Result warns about possible duplicate or confirms no duplicate, with mode shown | Not Run |
| TC072 | AI Insights | Verify severity suggestion for a defect | Functional | Medium | Enter defect title 'Checkout crashes on placing order'; request severity | A severity (e.g. Critical/Major) with reasoning/mode is suggested | Not Run |
| TC073 | AI Insights | Verify risky modules and sprint risk insights | Functional | Medium | Open AI Insights and view risky modules and sprint risk | Risky modules and sprint risk level are displayed based on current data | Not Run |
| TC074 | AI Chatbot | Verify chatbot quick actions | Functional | Medium | Use chatbot quick-action buttons/chips (generate cases, explain concept, draft bug) | Each quick action sends the prompt and bot replies with relevant content | Not Run |
| TC075 | API Testing | Verify login API returns JWT token | Functional | High | POST /api/auth/login with admin credentials in Postman | 200 response with token and user object (email, role ADMIN) | Not Run |
| TC076 | API Testing | Verify protected API without token returns 401 | Functional | High | GET /api/projects without Authorization header | 401 Unauthorized response | Not Run |
| TC077 | API Testing | Verify role permission API returns 403 for TESTER delete | Functional | High | Login as tester; DELETE /api/projects/{id} with tester token | 403 Forbidden; project is not deleted | Not Run |
| TC078 | API Testing | Verify list API pagination response shape | Functional | Medium | GET /api/test-cases?page=0&size=5&sortBy=id&direction=desc with token | 200 with content, page, size, totalElements and totalPages fields | Not Run |
| TC079 | API Testing | Verify reports and AI APIs return mode/data | Functional | Medium | GET /api/reports/summary and POST /api/ai/chat with token | Reports return 200 with data; AI response includes mode field | Not Run |
| TC080 | API Testing | Verify story move API | Functional | Medium | PATCH /api/stories/{id}/move with status IN_PROGRESS | 200 response; story status is updated to IN_PROGRESS | Not Run |
| TC081 | General | Verify pagination controls on list pages | Functional | Medium | Open Projects/Test Cases with more records than page size; go to next/previous page | Correct records per page; page indicator updates; no duplicates across pages | Not Run |
| TC082 | General | Verify sorting by column/field | Functional | Medium | Sort a list by name/date ascending then descending | Order reverses correctly and matches selected sort | Not Run |
| TC083 | General | Verify global search across modules | Functional | High | Use global search for a keyword present in a project, test case and defect | Results from all modules are grouped/shown and open the correct record | Not Run |
| TC084 | General | Verify activity/audit feed records actions | Functional | Medium | Create/edit a project or defect; open activity feed/dashboard recent activity | Latest action is listed with user/module and time | Not Run |
| TC085 | General | Verify activity feed updates after defect status change | Regression | Medium | Move a defect to Fixed; check activity feed | Status-change entry appears at the top of the feed | Not Run |

## How to use
- Execute each case, update **Status** to Pass / Fail / Blocked, and log a defect in the Defects module for every failure, linking the failed test case.
- Smoke cases (TC001, TC008-flow, TC017, TC043, TC049, TC058, TC064) should be run on every new build first.
- Regression cases should be re-run after every bug fix or feature change.
- API Testing cases (TC075-TC080) are executed with Postman (`../api-testing/postman/`) or the REST Assured suite (`../api-testing/`).
- Demo accounts for Auth & Roles cases: admin@testpilot.local / Admin@123 (ADMIN), lead@testpilot.local / Lead@123 (QA_LEAD), tester@testpilot.local / Tester@123 (TESTER), dev@testpilot.local / Dev@123 (DEVELOPER).
