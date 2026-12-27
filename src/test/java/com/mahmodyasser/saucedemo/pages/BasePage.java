package com.mahmodyasser.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Driver, explicit wait and page-title wait shared by every page object. */
public abstract class BasePage {

    private static final Duration TIMEOUT = Duration.ofSeconds(20);

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
    }

    /**
     * Waits for the page heading. The URL changes before the new page is
     * rendered, so waiting for the URL alone can still read the old page.
     */
    protected void waitForTitle(String expected) {
        wait.until(ExpectedConditions.textToBe(By.className("title"), expected));
    }
}
