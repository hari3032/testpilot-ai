package com.hari.testpilot.tests;

import com.hari.testpilot.pages.DashboardPage;
import com.hari.testpilot.pages.DefectPage;
import com.hari.testpilot.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

public class DefectTest extends BaseTest {

    @Test(description = "Verify a defect can be raised with severity and life-cycle status")
    public void verifyRaiseDefect() {
        new DashboardPage(driver).goToDefects();
        DefectPage defects = new DefectPage(driver);
        String title = "Automation defect " + System.currentTimeMillis();
        defects.raiseDefect(title, "Checkout", "Critical", "High", "New",
                "Raised by Selenium automation to verify defect creation.");
        defects.search(title);
        Assert.assertTrue(defects.isDefectVisible(title),
                "Raised defect should appear in the defects list");
        Assert.assertEquals(defects.getRowCount(), 1);
    }
}
