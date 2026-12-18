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
    // The detail page has a single cart button whose label flips between
    // "Add to cart" and "Remove"; locate it by that label.
    private static final By ADD_BUTTON = By.xpath("//button[normalize-space()='Add to cart']");
    private static final By REMOVE_BUTTON = By.xpath("//button[normalize-space()='Remove']");
    private static final By CART_BADGE = By.className("shopping_cart_badge");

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

    public void addToCart() {
        wait.until(ExpectedConditions.elementToBeClickable(ADD_BUTTON)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(REMOVE_BUTTON));
        wait.until(ExpectedConditions.visibilityOfElementLocated(CART_BADGE));
    }

    public void removeFromCart() {
        wait.until(ExpectedConditions.elementToBeClickable(REMOVE_BUTTON)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(ADD_BUTTON));
    }

    /** True when the detail button reads "Remove" (product already in cart). */
    public boolean isRemoveButtonShown() {
        return !driver.findElements(REMOVE_BUTTON).isEmpty();
    }

    /** Badge text, or "0" when no badge is rendered (empty cart). */
    public String cartBadge() {
        var badges = driver.findElements(CART_BADGE);
        return badges.isEmpty() ? "0" : badges.get(0).getText();
    }

    public boolean hasCartBadge() {
        return !driver.findElements(CART_BADGE).isEmpty();
    }

    /** "Back to products" returns to the inventory list. */
    public InventoryPage backToProducts() {
        wait.until(ExpectedConditions.elementToBeClickable(BACK_BUTTON)).click();
        return new InventoryPage(driver);
    }
}
