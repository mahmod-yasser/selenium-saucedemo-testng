package com.mahmodyasser.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/** Page object for the cart page (cart.html). */
public class CartPage {

    private static final By TITLE = By.className("title");
    private static final By ITEM = By.className("cart_item");
    private static final By ITEM_NAME = By.className("inventory_item_name");
    private static final By ITEM_PRICE = By.className("inventory_item_price");
    private static final By ITEM_QUANTITY = By.className("cart_quantity");
    private static final By CONTINUE_SHOPPING = By.id("continue-shopping");
    private static final By CHECKOUT_BUTTON = By.id("checkout");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public String title() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(TITLE)).getText();
    }

    // Counting/listing waits for the cart page itself first (an empty cart
    // is valid, so waiting for items would time out on a correct page).
    public int itemCount() {
        title();
        return driver.findElements(ITEM).size();
    }

    public List<String> itemNames() {
        title();
        return driver.findElements(ITEM_NAME).stream().map(WebElement::getText).toList();
    }

    public List<Double> itemPrices() {
        title();
        return driver.findElements(ITEM_PRICE).stream()
                .map(e -> Double.parseDouble(e.getText().replace("$", "")))
                .toList();
    }

    public List<String> itemQuantities() {
        title();
        return driver.findElements(ITEM_QUANTITY).stream().map(WebElement::getText).toList();
    }

    public void removeItem(String productId) {
        int countBefore = itemCount();
        By removeButton = By.id("remove-" + productId);
        wait.until(ExpectedConditions.elementToBeClickable(removeButton)).click();
        // Wait for the removal to be reflected in the DOM before returning,
        // so callers never count/assert against a stale list: the item's
        // Remove button must disappear and the row count must have dropped.
        wait.until(ExpectedConditions.invisibilityOfElementLocated(removeButton));
        wait.until(ExpectedConditions.numberOfElementsToBe(ITEM, countBefore - 1));
    }

    public InventoryPage continueShopping() {
        wait.until(ExpectedConditions.elementToBeClickable(CONTINUE_SHOPPING)).click();
        return new InventoryPage(driver);
    }

    public CheckoutPage checkout() {
        wait.until(ExpectedConditions.elementToBeClickable(CHECKOUT_BUTTON)).click();
        wait.until(ExpectedConditions.urlContains("checkout-step-one"));
        return new CheckoutPage(driver);
    }
}
