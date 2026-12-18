package com.hari.testpilot.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object for the Test Cases module. */
public class TestCasePage extends BasePage {

    private final By addButton = testId("add-testcases-btn");
    private final By titleField = testId("field-title");
    private final By moduleField = testId("field-module");
    private final By typeField = testId("field-type");
    private final By priorityField = testId("field-priority");
    private final By statusField = testId("field-status");
    private final By stepsField = testId("field-steps");
    private final By expectedField = testId("field-expectedResult");
    private final By saveButton = testId("save-testcases-btn");
    private final By searchBox = testId("testcases-search");
    private final By statusFilter = testId("testcases-filter-status");
    private final By rows = testId("testcases-row");

    public TestCasePage(WebDriver driver) { super(driver); }

    public void createTestCase(String title, String module, String type, String priority,
                               String status, String steps, String expected) {
        click(addButton);
        type(titleField, title);
        type(moduleField, module);
        selectByVisibleText(typeField, type);
        selectByVisibleText(priorityField, priority);
        selectByVisibleText(statusField, status);
        type(stepsField, steps);
        type(expectedField, expected);
        click(saveButton);
    }

    public void search(String keyword) { type(searchBox, keyword); }
    public void filterByStatus(String status) { selectByVisibleText(statusFilter, status); }
    public int getRowCount() { return all(rows).size(); }
    public boolean isTestCaseVisible(String title) { return driver.getPageSource().contains(title); }
}
