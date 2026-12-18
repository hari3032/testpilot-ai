package com.hari.testpilot.tests;

import com.hari.testpilot.pages.DashboardPage;
import com.hari.testpilot.pages.LoginPage;
import com.hari.testpilot.utils.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Login / logout tests. Auto-login is disabled for this class so each test
 * starts on the login screen (see BaseTest).
 */
public class LoginTest extends BaseTest {

    public LoginTest() {
        this.autoLogin = false;
    }

    @Test(description = "Verify demo admin login reaches the dashboard")
    public void verifyDemoAdminLogin() {
        LoginPage login = new LoginPage(driver);
        Assert.assertTrue(login.isLoginFormDisplayed(),
                "Login form should be shown before login");
        login.demoLoginAsAdmin();
        DashboardPage dashboard = new DashboardPage(driver);
        Assert.assertTrue(dashboard.isDashboardDisplayed(),
                "Dashboard should be visible after demo admin login");
        Assert.assertTrue(login.isLoggedIn(),
                "Logout button should be visible after login");
    }

    /** Data-driven: every demo account logs in with email + password. */
    @DataProvider(name = "demoCredentials")
    public Object[][] demoCredentials() {
        return new Object[][]{
                {"admin@testpilot.local", "Admin@123"},
                {"lead@testpilot.local", "Lead@123"},
                {"tester@testpilot.local", "Tester@123"},
                {"dev@testpilot.local", "Dev@123"}
        };
    }

    @Test(dataProvider = "demoCredentials",
            description = "Data-driven: demo accounts log in with credentials")
    public void verifyCredentialLogin(String email, String password) {
        LoginPage login = new LoginPage(driver);
        login.loginAs(email, password);
        Assert.assertTrue(new DashboardPage(driver).isDashboardDisplayed(),
                "Dashboard should load after login as " + email);
    }

    /** Data-driven negative cases: wrong password / unknown user. */
    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][]{
                {"admin@testpilot.local", "Wrong@123"},
                {"nobody@testpilot.local", "Admin@123"}
        };
    }

    @Test(dataProvider = "invalidCredentials",
            description = "Negative: invalid login shows an error and stays on login")
    public void verifyInvalidLogin(String email, String password) {
        LoginPage login = new LoginPage(driver);
        login.loginAs(email, password);
        Assert.assertFalse(login.getLoginError().isEmpty(),
                "Error message should be shown for invalid login");
        Assert.assertTrue(login.isLoginFormDisplayed(),
                "User should remain on the login screen after failed login");
    }

    @Test(description = "Verify logout returns to the login screen")
    public void verifyLogout() {
        LoginPage login = new LoginPage(driver);
        login.demoLoginAsAdmin();
        Assert.assertTrue(login.isLoggedIn(), "User should be logged in first");
        login.logout();
        Assert.assertTrue(login.isLoginFormDisplayed(),
                "Login form should be shown again after logout");
    }
}
