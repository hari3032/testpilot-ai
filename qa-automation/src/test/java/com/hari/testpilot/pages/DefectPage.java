package com.hari.testpilot.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object for the Defects (bug tracking) module. */
public class DefectPage extends BasePage {

    private final By addButton = testId("add-defects-btn");
    private final By titleField = testId("field-title");
    private final By moduleField = testId("field-module");
    private final By severityField = testId("field-severity");
    private final By priorityField = testId("field-priority");
    private final By statusField = testId("field-status");
    private final By descriptionField = testId("field-description");
    private final By saveButton = testId("save-defects-btn");
    private final By searchBox = testId("defects-search");
    private final By severityFilter = testId("defects-filter-severity");
    private final By rows = testId("defects-row");

    public DefectPage(WebDriver driver) { super(driver); }

    public void raiseDefect(String title, String module, String severity, String priority,
                            String status, String description) {
        click(addButton);
        type(titleField, title);
        type(moduleField, module);
        selectByVisibleText(severityField, severity);
        selectByVisibleText(priorityField, priority);
        selectByVisibleText(statusField, status);
        type(descriptionField, description);
        click(saveButton);
    }

    public void search(String keyword) { type(searchBox, keyword); }
    public void filterBySeverity(String severity) { selectByVisibleText(severityFilter, severity); }
    public int getRowCount() { return all(rows).size(); }
    public boolean isDefectVisible(String title) { return driver.getPageSource().contains(title); }
}
