# Bug Report Template and Sample Bug Reports

## Template
```
Bug ID:            BUG-XXX
Title:             [Module] Short summary of the problem
Reported By:       Name
Date:              YYYY-MM-DD
Environment:       Browser + version, OS, build/app version
Module:            Dashboard / Projects / Test Cases / Defects / Auth & Roles /
                   Sprint Board / Reports / AI Insights / AI Chatbot
Severity:          Critical / Major / Minor / Trivial
Priority:          High / Medium / Low
Status:            New (then Assigned > Open > Fixed > Retest > Closed/Reopened)
Linked Test Case:  TC0XX
Preconditions:     Setup needed before reproducing
Steps to Reproduce:
  1. ...
  2. ...
  3. ...
Expected Result:   What should happen as per requirement
Actual Result:     What actually happens
Attachment:        Screenshot / video / console or API log
```

---

## Sample Bug 1
```
Bug ID:            BUG-001
Title:             [Checkout - Food Delivery App] Checkout allowed with empty cart
Reported By:       Hari Gowri Gari
Environment:       Chrome, Windows, Food Delivery App demo build
Module:            Checkout
Severity:          Major
Priority:          High
Status:            Open
Linked Test Case:  Verify checkout with empty cart shows validation (Fail)
Preconditions:     User is logged in; cart is empty
Steps to Reproduce:
  1. Open the cart page with no items added
  2. Click the Checkout button
Expected Result:   Validation message "Your cart is empty" is displayed and
                   checkout does not proceed
Actual Result:     Checkout page opens with total amount 0; no validation
Attachment:        Screenshot of checkout page with empty cart
```

## Sample Bug 2
```
Bug ID:            BUG-002
Title:             [Orders] App crashes on placing order with expired session
Reported By:       Hari Gowri Gari
Environment:       Chrome, Windows, Food Delivery App demo build
Module:            Orders
Severity:          Critical
Priority:          High
Status:            Retest
Linked Test Case:  Verify order placement end to end
Preconditions:     Items in cart; session kept idle until it expires
Steps to Reproduce:
  1. Add an item to the cart and go to checkout
  2. Wait for the session to expire
  3. Click Place Order
Expected Result:   User is redirected to login with a clear session-expired
                   message; cart is preserved
Actual Result:     Page crashes with a blank screen; order state is lost
Attachment:        Screen recording + browser console error
```

## Sample Bug 3
```
Bug ID:            BUG-003
Title:             [Login] Error message is not clear for invalid password
Reported By:       Hari Gowri Gari
Environment:       Chrome, Windows, TechStore demo build
Module:            Login
Severity:          Major
Priority:          Medium
Status:            Assigned
Linked Test Case:  Verify login with invalid password shows error (Blocked)
Preconditions:     Registered user account exists
Steps to Reproduce:
  1. Open the login page
  2. Enter a valid email and a wrong password
  3. Click Login
Expected Result:   Clear error message "Invalid credentials" is displayed
Actual Result:     Generic "Error" popup is shown; user cannot understand
                   whether email or password is wrong
Attachment:        Screenshot of the generic error popup
```

> Note: these three sample defects are also seeded in the application itself
> (Defects module), so they can be moved through the bug life cycle live
> during a demo/interview.

## Sample Bug 4
```
Bug ID:            BUG-004
Title:             [Auth & Roles] TESTER role can delete a project
Reported By:       Hari Gowri Gari
Environment:       Chrome, Windows, TestPilot AI v2 build (backend mode)
Module:            Auth & Roles / Projects
Severity:          Major
Priority:          High
Status:            Open
Linked Test Case:  TC055 / TC077 (Verify TESTER cannot delete a project)
Preconditions:     Logged in as tester@testpilot.local (TESTER);
                   at least one project exists
Steps to Reproduce:
  1. Login as tester@testpilot.local / Tester@123
  2. Open Projects and click Delete on a project
  3. Confirm the deletion
  (API check: DELETE /api/projects/{id} with the TESTER JWT)
Expected Result:   Delete is blocked - button hidden/disabled in UI and
                   API returns 403 Forbidden; project remains in the list
Actual Result:     Project is deleted successfully by the TESTER account;
                   API returns 200/204 instead of 403
Attachment:        Screen recording + Postman request/response log
```

## Sample Bug 5
```
Bug ID:            BUG-005
Title:             [Reports] Export CSV downloads an empty file
Reported By:       Hari Gowri Gari
Environment:       Chrome, Windows, TestPilot AI v2 build (backend mode)
Module:            Reports
Severity:          Major
Priority:          Medium
Status:            Assigned
Linked Test Case:  TC067 (Verify Export CSV downloads report file)
Preconditions:     Logged in as admin@testpilot.local; test cases and
                   defects exist so reports show data on screen
Steps to Reproduce:
  1. Login and open the Reports page
  2. Confirm summary/charts display data
  3. Click Export CSV and open the downloaded file
Expected Result:   CSV file downloads with header row and one data row per
                   report record matching the on-screen values
Actual Result:     Downloaded CSV is empty (0 KB / header only) even though
                   the Reports page shows data
Attachment:        Downloaded CSV file + screenshot of Reports page
```

> Note: BUG-004 and BUG-005 are sample reports for the v2 modules (role
> permissions and report export), written in the same format as BUG-001 to
> BUG-003 and linked to the new manual test cases.
