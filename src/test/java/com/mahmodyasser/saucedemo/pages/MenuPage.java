package com.mahmodyasser.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.testng.Reporter;

import java.time.Duration;

/** Page object for the burger (side) menu available on every logged-in page. */
public class MenuPage {

    private static final By OPEN_BUTTON = By.id("react-burger-menu-btn");
    private static final By CLOSE_BUTTON = By.id("react-burger-cross-btn");
    private static final By MENU_WRAP = By.className("bm-menu-wrap");
    private static final By ALL_ITEMS_LINK = By.id("inventory_sidebar_link");
    private static final By ABOUT_LINK = By.id("about_sidebar_link");
    private static final By LOGOUT_LINK = By.id("logout_sidebar_link");
    private static final By RESET_LINK = By.id("reset_sidebar_link");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public MenuPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    private boolean menuAriaHiddenIs(String value) {
        return wait.until(d -> {
            try {
                return value.equals(d.findElement(MENU_WRAP).getAttribute("aria-hidden"));
            } catch (org.openqa.selenium.StaleElementReferenceException
                     | org.openqa.selenium.NoSuchElementException e) {
                return false;
            }
        });
    }

    /** Click that retries through the slide-in animation intercepting it. */
    private void clickWithRetry(By locator) {
        wait.until(d -> {
            try {
                d.findElement(locator).click();
                return true;
            } catch (ElementClickInterceptedException
                     | org.openqa.selenium.StaleElementReferenceException e) {
                return false;
            }
        });
    }

    public void openMenu() {
        wait.until(ExpectedConditions.elementToBeClickable(OPEN_BUTTON));
        clickWithRetry(OPEN_BUTTON);
        menuAriaHiddenIs("false");
    }

    private void clickLink(By locator) {
        // Native click first: it exercises the same visibility/interactability
        // checks a real user hits. The burger-menu slide-in animation can
        // briefly intercept clicks, so JS is kept only as a fallback for
        // that case -- and every fallback is logged, never silent, so a
        // genuinely unclickable link still shows up in the report.
        try {
            wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        } catch (ElementClickInterceptedException | TimeoutException e) {
            WebElement link = wait.until(
                    ExpectedConditions.presenceOfElementLocated(locator));
            String message = "JS click fallback used for menu link " + locator
                    + " (native click failed: " + e.getClass().getSimpleName() + ")";
            Reporter.log(message, true);
            System.err.println(message);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", link);
        }
    }

    public void closeMenu() {
        wait.until(ExpectedConditions.elementToBeClickable(CLOSE_BUTTON));
        clickWithRetry(CLOSE_BUTTON);
        menuAriaHiddenIs("true");
    }

    /** The react-burger-menu wrapper exposes aria-hidden=false while open. */
    public boolean isMenuOpen() {
        return "false".equals(wait.until(
                ExpectedConditions.presenceOfElementLocated(MENU_WRAP))
                .getAttribute("aria-hidden"));
    }

    public boolean isLogoutVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(LOGOUT_LINK))
                    .isDisplayed();
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public void clickAllItems() {
        clickLink(ALL_ITEMS_LINK);
    }

    /** About leaves the demo site and lands on saucelabs.com. */
    public void clickAbout() {
        clickLink(ABOUT_LINK);
    }

    public void clickLogout() {
        clickLink(LOGOUT_LINK);
    }

    /** Reset App State clears the cart (badge disappears). */
    public void clickResetAppState() {
        clickLink(RESET_LINK);
    }
}
