package com.hari.testpilot.tests;

import com.hari.testpilot.pages.DashboardPage;
import com.hari.testpilot.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Smoke tests: application loads and dashboard metrics are visible. */
public class DashboardTest extends BaseTest {

    @Test(description = "Verify dashboard loads with logo and metrics")
    public void verifyDashboardLoads() {
        DashboardPage dashboard = new DashboardPage(driver);
        Assert.assertTrue(dashboard.isLogoDisplayed(), "TestPilot AI logo should be visible");
        Assert.assertTrue(dashboard.isDashboardDisplayed(), "Dashboard page should be visible");
        Assert.assertFalse(dashboard.getTotalTestCases().isEmpty(),
                "Total test cases metric should be shown");
        Assert.assertTrue(dashboard.getPassRate().contains("%"),
                "Pass rate should be shown as a percentage");
        Assert.assertTrue(dashboard.isRecentActivityDisplayed(),
                "Recent activity section should be visible");
    }

    @Test(description = "Verify mode banner tells whether backend is connected or demo mode")
    public void verifyModeBanner() {
        DashboardPage dashboard = new DashboardPage(driver);
        String banner = dashboard.getModeBannerText();
        Assert.assertTrue(banner.contains("Connected") || banner.contains("Demo mode"),
                "Banner should state connected or demo mode, but was: " + banner);
    }
}
