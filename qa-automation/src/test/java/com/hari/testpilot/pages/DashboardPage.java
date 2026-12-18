package com.hari.testpilot.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object for the sidebar navigation and QA Dashboard. */
public class DashboardPage extends BasePage {

    private final By logo = testId("app-logo");
    private final By dashboardPage = testId("dashboard-page");
    private final By modeBanner = testId("mode-banner");
    private final By totalCases = testId("stat-total-cases");
    private final By passRate = testId("stat-pass-rate");
    private final By recentActivity = testId("recent-activity");

    public DashboardPage(WebDriver driver) { super(driver); }

    public boolean isLogoDisplayed() { return isDisplayed(logo); }
    public boolean isDashboardDisplayed() { return isDisplayed(dashboardPage); }
    public String getModeBannerText() { return textOf(modeBanner); }
    public String getTotalTestCases() { return textOf(totalCases); }
    public String getPassRate() { return textOf(passRate); }
    public boolean isRecentActivityDisplayed() { return isDisplayed(recentActivity); }

    public void goToProjects() { click(testId("nav-projects")); }
    public void goToTestCases() { click(testId("nav-testcases")); }
    public void goToDefects() { click(testId("nav-defects")); }
    public void goToChatbot() { click(testId("nav-chatbot")); }
    public void goToSprints() { click(testId("nav-board")); }
    public void goToReports() { click(testId("nav-reports")); }
    public void goToAiInsights() { click(testId("nav-ai")); }
}
