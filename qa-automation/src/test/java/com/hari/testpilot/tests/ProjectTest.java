package com.hari.testpilot.tests;

import com.hari.testpilot.pages.DashboardPage;
import com.hari.testpilot.pages.ProjectPage;
import com.hari.testpilot.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ProjectTest extends BaseTest {

    @Test(description = "Verify a new project can be created")
    public void verifyCreateProject() {
        new DashboardPage(driver).goToProjects();
        ProjectPage projects = new ProjectPage(driver);
        String name = "Automation Demo Project " + System.currentTimeMillis();
        projects.createProject(name, "Created by Selenium automation", "Hari Gowri Gari", "Active");
        projects.search(name);
        Assert.assertTrue(projects.isProjectVisible(name),
                "Newly created project should appear in the list");
        Assert.assertEquals(projects.getRowCount(), 1,
                "Search should return exactly the created project");
    }

    @Test(description = "Negative: project name is mandatory")
    public void verifyProjectNameValidation() {
        new DashboardPage(driver).goToProjects();
        ProjectPage projects = new ProjectPage(driver);
        projects.clickAdd();
        projects.clickSave();
        Assert.assertTrue(projects.getFormError().contains("required"),
                "Validation message should be shown for empty project name");
    }
}
