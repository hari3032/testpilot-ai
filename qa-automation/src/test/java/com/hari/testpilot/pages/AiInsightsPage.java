package com.hari.testpilot.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for the AI Insights page (test-case generation, duplicate
 * check, severity suggestion, risky modules and sprint risk).
 * data-testid values (see README): nav-ai, ai-insights-page,
 * ai-requirement-input, ai-generate-btn, ai-generated-list,
 * ai-duplicate-title, ai-duplicate-btn, ai-duplicate-result,
 * ai-severity-title, ai-severity-btn, ai-severity-result,
 * risky-modules, sprint-risk, ai-mode.
 */
public class AiInsightsPage extends BasePage {

    private final By insightsPage = testId("ai-insights-page");
    private final By requirementInput = testId("ai-requirement-input");
    private final By generateButton = testId("ai-generate-btn");
    private final By generatedResults = testId("ai-generated-list");
    private final By duplicateTitle = testId("ai-duplicate-title");
    private final By duplicateButton = testId("ai-duplicate-btn");
    private final By duplicateResult = testId("ai-duplicate-results");
    private final By severityTitle = testId("ai-severity-title");
    private final By severityButton = testId("ai-severity-btn");
    private final By severityResult = testId("ai-severity-result");
    private final By riskyModules = testId("ai-risky-list");
    private final By sprintRisk = testId("ai-sprint-risk-result");
    private final By aiMode = testId("ai-mode-label");

    public AiInsightsPage(WebDriver driver) { super(driver); }

    public boolean isInsightsPageDisplayed() { return isDisplayed(insightsPage); }

    public void generateTestCases(String requirement) {
        type(requirementInput, requirement);
        click(generateButton);
    }

    /** Waits for generated results and returns their text. */
    public String getGeneratedResults() { return textOf(generatedResults); }

    public boolean areGeneratedResultsDisplayed() {
        return isDisplayed(generatedResults);
    }

    public void checkDuplicate(String title) {
        type(duplicateTitle, title);
        click(duplicateButton);
    }

    public String getDuplicateResult() { return textOf(duplicateResult); }

    public void suggestSeverity(String title) {
        type(severityTitle, title);
        click(severityButton);
    }

    public String getSeverityResult() { return textOf(severityResult); }

    public boolean isRiskyModulesDisplayed() { return isDisplayed(riskyModules); }
    public boolean isSprintRiskDisplayed() { return isDisplayed(sprintRisk); }

    /** AI mode label, e.g. live AI vs built-in fallback mode. */
    public String getAiModeText() { return textOf(aiMode); }
}
