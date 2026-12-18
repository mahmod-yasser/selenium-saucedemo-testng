package com.mahmodyasser.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Page object for a single product's detail page (inventory-item.html). */
public class ProductDetailPage {

    private static final By NAME = By.className("inventory_details_name");
    private static final By DESCRIPTION = By.className("inventory_details_desc");
    private static final By PRICE = By.className("inventory_details_price");
    private static final By BACK_BUTTON = By.id("back-to-products");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public ProductDetailPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public String productName() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(NAME)).getText();
    }

    public String description() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(DESCRIPTION)).getText();
    }

    public double price() {
        String text = wait.until(ExpectedConditions.visibilityOfElementLocated(PRICE)).getText();
        return Double.parseDouble(text.replace("$", ""));
    }

    /** "Back to products" returns to the inventory list. */
    public InventoryPage backToProducts() {
        wait.until(ExpectedConditions.elementToBeClickable(BACK_BUTTON)).click();
        return new InventoryPage(driver);
    }
}
