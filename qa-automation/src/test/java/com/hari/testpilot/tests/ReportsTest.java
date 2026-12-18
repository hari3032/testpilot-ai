package com.hari.testpilot.tests;

import com.hari.testpilot.pages.DashboardPage;
import com.hari.testpilot.pages.ReportsPage;
import com.hari.testpilot.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Reports page tests (user is auto-logged in by BaseTest). */
public class ReportsTest extends BaseTest {

    @Test(description = "Verify reports page loads with summary and charts")
    public void verifyReportsPageLoads() {
        new DashboardPage(driver).goToReports();
        ReportsPage reports = new ReportsPage(driver);
        Assert.assertTrue(reports.isReportsPageDisplayed(),
                "Reports page should be visible");
        Assert.assertTrue(reports.isSummaryDisplayed(),
                "Report summary should be visible");
        Assert.assertTrue(reports.isModulePassRateDisplayed(),
                "Module pass-rate section should be visible");
        Assert.assertTrue(reports.isSeverityDistributionDisplayed(),
                "Severity distribution section should be visible");
        Assert.assertTrue(reports.isExecutionTrendDisplayed(),
                "Execution trend section should be visible");
    }

    @Test(description = "Verify Export CSV button is present and enabled")
    public void verifyExportCsvButton() {
        new DashboardPage(driver).goToReports();
        ReportsPage reports = new ReportsPage(driver);
        Assert.assertTrue(reports.isExportCsvButtonDisplayed(),
                "Export CSV button should be present on reports page");
        Assert.assertTrue(reports.isExportCsvButtonEnabled(),
                "Export CSV button should be enabled");
    }
}
