package com.hari.testpilot.tests;

import com.hari.testpilot.pages.DashboardPage;
import com.hari.testpilot.pages.TestCasePage;
import com.hari.testpilot.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class TestCaseTest extends BaseTest {

    /** Data-driven testing: same test logic, multiple data sets via DataProvider. */
    @DataProvider(name = "testCaseData")
    public Object[][] testCaseData() {
        return new Object[][]{
                {"Verify login with valid credentials", "Login", "Smoke", "High", "Pass"},
                {"Verify payment with expired card", "Payment", "Functional", "High", "Fail"},
                {"Verify profile update regression", "Profile", "Regression", "Medium", "Not Run"}
        };
    }

    @Test(dataProvider = "testCaseData",
            description = "Data-driven: create test cases of different types and statuses")
    public void verifyCreateTestCase(String title, String module, String type,
                                     String priority, String status) {
        new DashboardPage(driver).goToTestCases();
        TestCasePage testCases = new TestCasePage(driver);
        String uniqueTitle = title + " " + System.currentTimeMillis();
        testCases.createTestCase(uniqueTitle, module, type, priority, status,
                "1. Open the feature\n2. Perform the action\n3. Verify the result",
                "Feature works as per requirement");
        testCases.search(uniqueTitle);
        Assert.assertTrue(testCases.isTestCaseVisible(uniqueTitle),
                "Created test case should be visible: " + uniqueTitle);
    }
}
