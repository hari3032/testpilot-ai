package com.hari.testpilot.tests;

import com.hari.testpilot.pages.DashboardPage;
import com.hari.testpilot.pages.DefectPage;
import com.hari.testpilot.pages.TestCasePage;
import com.hari.testpilot.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SearchFilterTest extends BaseTest {

    @Test(description = "Verify search filters test cases by keyword")
    public void verifyTestCaseSearch() {
        new DashboardPage(driver).goToTestCases();
        TestCasePage testCases = new TestCasePage(driver);
        testCases.search("cart");
        Assert.assertTrue(testCases.getRowCount() >= 1,
                "Searching 'cart' should return matching seed test cases");
        testCases.search("zzz-no-such-test-case");
        Assert.assertEquals(testCases.getRowCount(), 0,
                "Searching a non-existent keyword should return no rows");
    }

    @Test(description = "Verify status filter shows only matching test cases")
    public void verifyStatusFilter() {
        new DashboardPage(driver).goToTestCases();
        TestCasePage testCases = new TestCasePage(driver);
        testCases.filterByStatus("Pass");
        Assert.assertTrue(testCases.getRowCount() >= 1,
                "Pass filter should return the passed seed test cases");
    }

    @Test(description = "Verify severity filter on defects")
    public void verifySeverityFilter() {
        new DashboardPage(driver).goToDefects();
        DefectPage defects = new DefectPage(driver);
        defects.filterBySeverity("Critical");
        Assert.assertTrue(defects.getRowCount() >= 1,
                "Critical filter should return the critical seed defect");
    }
}
