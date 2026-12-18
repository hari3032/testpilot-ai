package com.hari.testpilot.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object for the Projects module. */
public class ProjectPage extends BasePage {

    private final By addButton = testId("add-projects-btn");
    private final By nameField = testId("field-name");
    private final By descriptionField = testId("field-description");
    private final By ownerField = testId("field-owner");
    private final By statusField = testId("field-status");
    private final By saveButton = testId("save-projects-btn");
    private final By searchBox = testId("projects-search");
    private final By rows = testId("projects-row");
    private final By formError = testId("form-error");

    public ProjectPage(WebDriver driver) { super(driver); }

    public void createProject(String name, String description, String owner, String status) {
        click(addButton);
        type(nameField, name);
        type(descriptionField, description);
        type(ownerField, owner);
        selectByVisibleText(statusField, status);
        click(saveButton);
    }

    public void search(String keyword) { type(searchBox, keyword); }

    public int getRowCount() { return all(rows).size(); }

    public boolean isProjectVisible(String name) {
        return driver.getPageSource().contains(name);
    }

    public String getFormError() { return textOf(formError); }

    public void clickAdd() { click(addButton); }
    public void clickSave() { click(saveButton); }
}
