package com.hari.testpilot.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Page Object for the Reports page.
 * data-testid values (see README): nav-reports, reports-page,
 * report-summary, module-pass-rate, defect-ageing, execution-trend,
 * severity-distribution, reports-export-btn.
 */
public class ReportsPage extends BasePage {

    private final By reportsPage = testId("reports-page");
    private final By summary = testId("report-summary");
    private final By modulePassRate = testId("report-module-pass-rate");
    private final By defectAgeing = testId("report-defect-ageing");
    private final By executionTrend = testId("report-execution-trend");
    private final By severityDistribution = testId("report-severity-distribution");
    private final By exportCsvButton = testId("reports-export-btn");

    public ReportsPage(WebDriver driver) { super(driver); }

    public boolean isReportsPageDisplayed() { return isDisplayed(reportsPage); }
    public boolean isSummaryDisplayed() { return isDisplayed(summary); }
    public boolean isModulePassRateDisplayed() { return isDisplayed(modulePassRate); }
    public boolean isDefectAgeingDisplayed() { return isDisplayed(defectAgeing); }
    public boolean isExecutionTrendDisplayed() { return isDisplayed(executionTrend); }
    public boolean isSeverityDistributionDisplayed() {
        return isDisplayed(severityDistribution);
    }

    public boolean isExportCsvButtonDisplayed() { return isDisplayed(exportCsvButton); }

    public boolean isExportCsvButtonEnabled() {
        WebElement button = visible(exportCsvButton);
        return button.isEnabled() && button.getAttribute("disabled") == null;
    }

    public void clickExportCsv() { click(exportCsvButton); }
}
