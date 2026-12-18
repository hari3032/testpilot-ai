package com.hari.testpilot.tests;

import com.hari.testpilot.pages.AiInsightsPage;
import com.hari.testpilot.pages.DashboardPage;
import com.hari.testpilot.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** AI Insights tests (user is auto-logged in by BaseTest). */
public class AiInsightsTest extends BaseTest {

    /** Data-driven requirements for AI test-case generation. */
    @DataProvider(name = "requirements")
    public Object[][] requirements() {
        return new Object[][]{
                {"User can log in with email and password"},
                {"User can reset a forgotten password via email link"}
        };
    }

    @Test(dataProvider = "requirements",
            description = "Data-driven: generate test cases from a requirement")
    public void verifyGenerateTestCases(String requirement) {
        new DashboardPage(driver).goToAiInsights();
        AiInsightsPage ai = new AiInsightsPage(driver);
        Assert.assertTrue(ai.isInsightsPageDisplayed(),
                "AI Insights page should be visible");
        ai.generateTestCases(requirement);
        Assert.assertTrue(ai.areGeneratedResultsDisplayed(),
                "Generated test cases should be visible for: " + requirement);
        Assert.assertFalse(ai.getGeneratedResults().isEmpty(),
                "Generated results should not be empty");
    }

    @Test(description = "Verify risky-modules and sprint-risk insights are shown")
    public void verifyRiskInsights() {
        new DashboardPage(driver).goToAiInsights();
        AiInsightsPage ai = new AiInsightsPage(driver);
        Assert.assertTrue(ai.isRiskyModulesDisplayed(),
                "Risky modules insight should be visible");
        Assert.assertTrue(ai.isSprintRiskDisplayed(),
                "Sprint risk insight should be visible");
    }

    @Test(description = "Verify duplicate check and severity suggestion respond")
    public void verifyDuplicateAndSeverity() {
        new DashboardPage(driver).goToAiInsights();
        AiInsightsPage ai = new AiInsightsPage(driver);
        ai.checkDuplicate("Verify login with valid credentials");
        Assert.assertFalse(ai.getDuplicateResult().isEmpty(),
                "Duplicate-check result should be shown");
        ai.suggestSeverity("Checkout crashes on placing order");
        Assert.assertFalse(ai.getSeverityResult().isEmpty(),
                "Severity suggestion should be shown");
    }
}
