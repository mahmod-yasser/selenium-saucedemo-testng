package com.mahmodyasser.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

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

    public void openMenu() {
        wait.until(ExpectedConditions.elementToBeClickable(OPEN_BUTTON)).click();
        wait.until(ExpectedConditions.elementToBeClickable(LOGOUT_LINK));
    }

    public void closeMenu() {
        wait.until(ExpectedConditions.elementToBeClickable(CLOSE_BUTTON)).click();
        wait.until(d -> "true".equals(d.findElement(MENU_WRAP).getAttribute("aria-hidden")));
    }

    /** The react-burger-menu wrapper exposes aria-hidden=false while open. */
    public boolean isMenuOpen() {
        return "false".equals(driver.findElement(MENU_WRAP).getAttribute("aria-hidden"));
    }

    public boolean isLogoutVisible() {
        return driver.findElement(LOGOUT_LINK).isDisplayed();
    }

    public void clickAllItems() {
        wait.until(ExpectedConditions.elementToBeClickable(ALL_ITEMS_LINK)).click();
    }

    /** About leaves the demo site and lands on saucelabs.com. */
    public void clickAbout() {
        wait.until(ExpectedConditions.elementToBeClickable(ABOUT_LINK)).click();
    }

    public void clickLogout() {
        wait.until(ExpectedConditions.elementToBeClickable(LOGOUT_LINK)).click();
    }

    /** Reset App State clears the cart (badge disappears). */
    public void clickResetAppState() {
        wait.until(ExpectedConditions.elementToBeClickable(RESET_LINK)).click();
    }
}
