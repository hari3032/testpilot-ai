package com.hari.testpilot.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for the Login / Register screen.
 * Assumed data-testid values (documented in qa-automation/README.md):
 * login-email, login-password, login-submit, auth-error, auth-tab-register,
 * demo-login-admin, demo-login-qa_lead, demo-login-tester, demo-login-developer,
 * logout-btn, user-chip.
 */
public class LoginPage extends BasePage {

    private final By emailField = testId("login-email");
    private final By passwordField = testId("login-password");
    private final By submitButton = testId("login-submit-btn");
    private final By loginError = testId("auth-error");
    private final By registerLink = testId("auth-tab-register");
    private final By logoutButton = testId("logout-btn");
    private final By currentUser = testId("user-chip");

    public LoginPage(WebDriver driver) { super(driver); }

    public boolean isLoginFormDisplayed() { return isDisplayed(emailField); }

    public void loginAs(String email, String password) {
        type(emailField, email);
        type(passwordField, password);
        click(submitButton);
    }

    /** One-click demo login buttons, e.g. demoLogin("admin"). */
    public void demoLogin(String role) {
        click(testId("demo-login-" + role));
    }

    public void demoLoginAsAdmin() { demoLogin("admin"); }

    public String getLoginError() { return textOf(loginError); }

    public boolean isLoggedIn() { return isDisplayed(logoutButton); }

    public String getCurrentUserText() { return textOf(currentUser); }

    public void logout() { click(logoutButton); }

    public void goToRegister() { click(registerLink); }
}
