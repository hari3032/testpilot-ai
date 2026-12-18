package com.hari.testpilot.utils;

import com.hari.testpilot.pages.LoginPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

/**
 * Base class for all UI tests.
 * Selenium Manager (built into Selenium 4) downloads the correct ChromeDriver
 * automatically - no manual driver setup and no extra library needed.
 *
 * Login handling (v2): the app now requires login, so setUp() performs a
 * one-click demo admin login once per test (fresh browser per method) when
 * the login form is shown. LoginTest sets autoLogin = false so it can test
 * the login screen itself. If the frontend is running in a no-login demo
 * mode, the login form never appears and setUp() simply continues.
 */
public class BaseTest {

    protected WebDriver driver;
    protected static final String BASE_URL =
            System.getProperty("baseUrl", "http://localhost:5173");

    /** Set to false in tests that exercise the login screen itself. */
    protected boolean autoLogin = true;

    @BeforeMethod
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1400,900");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.get(BASE_URL);
        if (autoLogin) {
            loginIfNeeded();
        }
    }

    /** Demo-login as admin only when the login screen is actually shown. */
    private void loginIfNeeded() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector("[data-testid='login-email']")));
            new LoginPage(driver).demoLoginAsAdmin();
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector("[data-testid='dashboard-page']")));
        } catch (Exception e) {
            // No login screen (demo mode) or already logged in - continue.
            System.out.println("Auto demo-login skipped: " + e.getMessage());
        }
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
