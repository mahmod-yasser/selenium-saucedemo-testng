package com.mahmodyasser.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/** Page object for the Products (inventory) page shown after login. */
public class InventoryPage {

    /** SauceDemo always lists exactly six products. */
    private static final int EXPECTED_PRODUCT_COUNT = 6;
    private static final By TITLE = By.className("title");
    private static final By ITEM = By.className("inventory_item");
    private static final By ITEM_NAME = By.className("inventory_item_name");
    private static final By ITEM_PRICE = By.className("inventory_item_price");
    private static final By CART_BADGE = By.className("shopping_cart_badge");
    private static final By CART_LINK = By.className("shopping_cart_link");
    private static final By SORT_DROPDOWN = By.className("product_sort_container");
    private static final By ITEM_IMAGE = By.cssSelector(".inventory_item_img img");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public InventoryPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    /** True once the "Products" heading is visible. */
    public boolean isLoaded() {
        // Stale-safe: right after navigation the old page's title node can
        // go stale mid-read; keep waiting instead of failing the test.
        return wait.until(d -> {
            try {
                return "Products".equals(d.findElement(TITLE).getText());
            } catch (org.openqa.selenium.StaleElementReferenceException
                     | org.openqa.selenium.NoSuchElementException e) {
                return false;
            }
        });
    }

    public String title() {
        return wait.until(d -> {
            try {
                String text = d.findElement(TITLE).getText();
                return text.isBlank() ? null : text;
            } catch (org.openqa.selenium.StaleElementReferenceException
                     | org.openqa.selenium.NoSuchElementException e) {
                return null;
            }
        });
    }

    /** Explicit wait so counting/listing never runs before the grid renders. */
    private void waitForItems() {
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(ITEM, 0));
    }

    public int productCount() {
        waitForItems();
        return driver.findElements(ITEM).size();
    }

    /** Product names in the order currently displayed. */
    public List<String> productNames() {
        // Retry through re-renders: sorting replaces the grid nodes. If a
        // product is missing, fail with what was actually listed instead of
        // an opaque timeout.
        try {
            return wait.until(d -> {
                try {
                    var names = d.findElements(ITEM_NAME).stream().map(WebElement::getText).toList();
                    return names.size() == EXPECTED_PRODUCT_COUNT
                            && names.stream().noneMatch(String::isBlank) ? names : null;
                } catch (org.openqa.selenium.StaleElementReferenceException e) { return null; }
            });
        } catch (TimeoutException e) {
            var names = driver.findElements(ITEM_NAME).stream().map(WebElement::getText).toList();
            throw new AssertionError("Expected " + EXPECTED_PRODUCT_COUNT
                    + " products on the inventory page but found " + names.size()
                    + ": " + names, e);
        }
    }

    /** Product prices in the order currently displayed. */
    public List<Double> productPrices() {
        try {
            return wait.until(d -> {
                try {
                    var prices = d.findElements(ITEM_PRICE).stream()
                            .map(e -> Double.parseDouble(e.getText().replace("$", ""))).toList();
                    return prices.size() == EXPECTED_PRODUCT_COUNT ? prices : null;
                } catch (org.openqa.selenium.StaleElementReferenceException e) { return null; }
            });
        } catch (TimeoutException e) {
            var prices = driver.findElements(ITEM_PRICE).stream()
                    .map(WebElement::getText).toList();
            throw new AssertionError("Expected " + EXPECTED_PRODUCT_COUNT
                    + " product prices on the inventory page but found "
                    + prices.size() + ": " + prices, e);
        }
    }

    /** Product image URLs in display order (problem_user seeds a broken-image defect). */
    public List<String> productImageSources() {
        waitForItems();
        return driver.findElements(ITEM_IMAGE).stream()
                .map(e -> e.getAttribute("src"))
                .toList();
    }

    /** Price shown for one named product; fails loudly if it is not listed. */
    public double priceForProduct(String productName) {
        waitForItems();
        for (WebElement item : driver.findElements(ITEM)) {
            if (item.findElement(ITEM_NAME).getText().equals(productName)) {
                return Double.parseDouble(item.findElement(ITEM_PRICE).getText().replace("$", ""));
            }
        }
        throw new AssertionError("Product not listed on inventory page: " + productName);
    }

    public void addToCart(String productId) {
        wait.until(ExpectedConditions.elementToBeClickable(By.id("add-to-cart-" + productId))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("remove-" + productId)));
        wait.until(ExpectedConditions.visibilityOfElementLocated(CART_BADGE));
    }

    public void removeFromCart(String productId) {
        wait.until(ExpectedConditions.elementToBeClickable(By.id("remove-" + productId))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("add-to-cart-" + productId)));
    }

    /** After adding, the product's button flips from "Add to cart" to "Remove". */
    public boolean isRemoveButtonShown(String productId) {
        return !driver.findElements(By.id("remove-" + productId)).isEmpty();
    }

    /** Badge text, or "0" when no badge is rendered (empty cart). */
    public String cartBadge() {
        List<WebElement> badges = driver.findElements(CART_BADGE);
        return badges.isEmpty() ? "0" : badges.get(0).getText();
    }

    public boolean hasCartBadge() {
        return !driver.findElements(CART_BADGE).isEmpty();
    }

    /** Sort values: az, za, lohi (price low to high), hilo (price high to low). */
    public void sortBy(String value) {
        Select sort = new Select(
                wait.until(ExpectedConditions.elementToBeClickable(SORT_DROPDOWN)));
        sort.selectByValue(value);
        // Explicitly wait until the dropdown actually holds the new value
        // before callers assert on the reordered list.
        wait.until(d -> {
            try {
                return value.equals(new Select(d.findElement(SORT_DROPDOWN))
                        .getFirstSelectedOption().getAttribute("value"));
            } catch (org.openqa.selenium.StaleElementReferenceException e) { return false; }
        });
    }

    /** Opens a product's detail page by clicking its name. */
    public ProductDetailPage openProduct(String productName) {
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText(productName))).click();
        return new ProductDetailPage(driver);
    }

    public CartPage openCart() {
        wait.until(ExpectedConditions.elementToBeClickable(CART_LINK)).click();
        wait.until(ExpectedConditions.urlContains("/cart.html"));
        return new CartPage(driver);
    }
}
