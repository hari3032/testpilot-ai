package com.hari.testpilot.service;

import java.util.Locale;

/**
 * Rule-based QA assistant used when no AI API key is configured.
 * It understands common QA intents and generates useful, structured answers:
 * test scenarios for a feature, severity suggestions, bug-report drafts and
 * explanations of STLC / bug life cycle / testing types.
 */
public final class BuiltInQaAssistant {

    private BuiltInQaAssistant() {}

    public static String answer(String rawMessage) {
        String msg = rawMessage == null ? "" : rawMessage.trim();
        String lower = msg.toLowerCase(Locale.ROOT);

        if (lower.contains("bug life") || lower.contains("defect life")) {
            return """
                    Bug Life Cycle (defect life cycle):
                    1. New - tester logs the defect.
                    2. Assigned - lead assigns it to a developer.
                    3. Open - developer starts analysing/fixing.
                    4. Fixed - developer fixes and sends for retest.
                    5. Retest - tester verifies the fix on the new build.
                    6. Closed - fix works, defect is closed.
                    7. Reopened - fix fails retest, defect goes back to Open.
                    Tip: in TestPilot AI you can move a defect through exactly these statuses in the Defects module.""";
        }
        if (lower.contains("stlc")) {
            return """
                    STLC - Software Testing Life Cycle:
                    1. Requirement Analysis - understand what to test.
                    2. Test Planning - scope, effort, tools, schedule.
                    3. Test Case Development - write test cases and test data.
                    4. Test Environment Setup - build, database, test data ready.
                    5. Test Execution - run cases, log defects.
                    6. Test Cycle Closure - reports, metrics, lessons learnt.
                    Each phase has entry criteria, activities and exit criteria.""";
        }
        if (lower.contains("smoke") && lower.contains("sanity")) {
            return """
                    Smoke vs Sanity testing:
                    - Smoke testing: a quick, wide check that the build is stable enough for detailed testing (e.g. app opens, login works, main pages load). Done on every new build.
                    - Sanity testing: a narrow, deep check that a specific fix/feature works after a change, without running the full regression suite.
                    Memory trick: smoke = breadth, sanity = depth.""";
        }
        if (lower.contains("regression")) {
            return """
                    Regression testing means re-running existing test cases after a code change to make sure old features still work.
                    Good practice:
                    - Keep a regression suite of high-priority, frequently-used cases.
                    - Automate stable regression cases with Selenium + TestNG (like the qa-automation module of this project).
                    - Run smoke first, then regression, before every release.""";
        }
        if (lower.contains("severity")) {
            return """
                    How to choose defect severity:
                    - Critical: app crashes, data loss, payment/login completely broken, no workaround.
                    - Major: important feature broken but a workaround exists.
                    - Minor: small functional issue, does not block the user.
                    - Trivial: cosmetic issue - spelling, alignment, colour.
                    Remember: severity = impact on the system; priority = urgency to fix. A typo on the home page can be low severity but high priority.""";
        }
        if (lower.contains("bug report") || lower.contains("draft") && lower.contains("defect")) {
            String topic = extractTopic(msg);
            return "Here is a ready-to-use bug report draft"
                    + (topic.isEmpty() ? "" : " for: " + topic) + "\n"
                    + """
                    Title: [Module] Short summary of the problem
                    Environment: Browser/OS, build version
                    Preconditions: User is logged in / test data is ready
                    Steps to Reproduce:
                      1. Go to the feature page
                      2. Perform the action with the given input
                      3. Observe the result
                    Expected Result: What should happen as per requirement
                    Actual Result: What actually happens
                    Severity: Major | Priority: High
                    Attachment: Screenshot / video / console log
                    Tip: raise it in the Defects module and link the failed test case.""";
        }
        if (lower.contains("test case") || lower.contains("test scenario")
                || lower.contains("generate") || lower.contains("write test")) {
            String feature = extractTopic(msg);
            if (feature.isEmpty()) feature = "the feature";
            return "Test scenarios for " + feature + ":\n"
                    + """
                    Positive scenarios:
                    1. Verify %s works with valid input and shows a success message.
                    2. Verify saved data is displayed correctly after the action.
                    3. Verify the feature works for different valid data sets (data-driven testing).
                    Negative scenarios:
                    4. Verify proper validation message for empty mandatory fields.
                    5. Verify invalid input (special characters, very long text) is rejected gracefully.
                    6. Verify duplicate submission is handled without creating duplicate records.
                    UI / usability scenarios:
                    7. Verify all labels, buttons and messages are clear and correctly aligned.
                    8. Verify the page is responsive on mobile and desktop sizes.
                    Regression scenarios:
                    9. Verify existing related features still work after this change.
                    10. Verify search/filter still returns correct results.
                    You can add these in the Test Cases module and mark type as Functional / Smoke / Regression.""".formatted(feature);
        }
        if (lower.contains("selenium") || lower.contains("automation")) {
            return """
                    Selenium automation tips used in this project:
                    - Page Object Model: one Java class per page, locators kept separate from tests.
                    - Explicit waits (WebDriverWait) instead of Thread.sleep.
                    - TestNG annotations (@Test, @BeforeMethod) and DataProvider for data-driven tests.
                    - Assert with TestNG Assert, and take screenshots on failure.
                    See the qa-automation folder for working examples against this very app.""";
        }
        if (lower.equals("hi") || lower.startsWith("hello") || lower.startsWith("hi ")) {
            return """
                    Hello! I am TestPilot AI, your QA assistant.
                    Try asking me:
                    - "Generate test cases for login page"
                    - "Explain bug life cycle"
                    - "What severity should I give a payment failure?"
                    - "Draft a bug report for search not working"
                    - "Difference between smoke and sanity testing\"""";
        }
        return """
                I can help with QA topics. Try one of these:
                - "Generate test scenarios for <feature>" - I will create positive, negative, UI and regression scenarios.
                - "Draft a bug report for <issue>" - I will give a ready template.
                - "Explain STLC" or "Explain bug life cycle".
                - "How to choose severity?" or "Smoke vs sanity testing".
                - "Selenium automation tips".
                (Demo mode: I am the built-in assistant. Configure OPENAI_API_KEY to answer with a real AI model via Spring AI.)""";
    }

    /** Pulls the feature/topic out of phrases like "test cases for login page". */
    private static String extractTopic(String msg) {
        String lower = msg.toLowerCase(Locale.ROOT);
        int idx = lower.lastIndexOf(" for ");
        if (idx >= 0 && idx + 5 < msg.length()) {
            return msg.substring(idx + 5).replaceAll("[?.!]+$", "").trim();
        }
        return "";
    }
}
