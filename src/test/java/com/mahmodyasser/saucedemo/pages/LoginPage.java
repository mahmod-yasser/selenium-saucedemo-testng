package com.mahmodyasser.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Page object for the SauceDemo login page (https://www.saucedemo.com/). */
public class LoginPage {

    private static final By USERNAME = By.id("user-name");
    private static final By PASSWORD = By.id("password");
    private static final By LOGIN_BUTTON = By.id("login-button");
    private static final By ERROR = By.cssSelector("[data-test='error']");
    private static final By ERROR_CLOSE_BUTTON = By.className("error-button");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public LoginPage open() {
        driver.get("https://www.saucedemo.com/");
        wait.until(ExpectedConditions.visibilityOfElementLocated(LOGIN_BUTTON));
        return this;
    }

    /** Navigates straight to a URL (used for logged-out direct-access checks). */
    public LoginPage openUrl(String url) {
        driver.get(url);
        return this;
    }

    public void login(String username, String password) {
        // Clear first so retrying after a failed attempt replaces the
        // previously typed values instead of appending to them.
        var usernameField = wait.until(ExpectedConditions.visibilityOfElementLocated(USERNAME));
        usernameField.clear();
        usernameField.sendKeys(username);
        var passwordField = wait.until(ExpectedConditions.visibilityOfElementLocated(PASSWORD));
        passwordField.clear();
        passwordField.sendKeys(password);
        wait.until(ExpectedConditions.elementToBeClickable(LOGIN_BUTTON)).click();
    }

    public String errorText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR)).getText();
    }

    public boolean isErrorDisplayed() {
        return !driver.findElements(ERROR).isEmpty();
    }

    /** Clicks the X on the error banner and waits for it to disappear. */
    public void closeError() {
        wait.until(ExpectedConditions.elementToBeClickable(ERROR_CLOSE_BUTTON)).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(ERROR));
    }

    public boolean isLoginButtonDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(LOGIN_BUTTON)).isDisplayed();
    }
}
