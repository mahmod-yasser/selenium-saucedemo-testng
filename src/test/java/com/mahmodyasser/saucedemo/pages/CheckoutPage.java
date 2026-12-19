package com.mahmodyasser.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;

/**
 * Page object covering the three checkout screens: your information
 * (step one), overview (step two) and the order-complete page.
 */
public class CheckoutPage {

    private static final By TITLE = By.className("title");
    private static final By FIRST_NAME = By.id("first-name");
    private static final By LAST_NAME = By.id("last-name");
    private static final By POSTAL_CODE = By.id("postal-code");
    private static final By CONTINUE_BUTTON = By.id("continue");
    private static final By CANCEL_BUTTON = By.id("cancel");
    private static final By FINISH_BUTTON = By.id("finish");
    private static final By ERROR = By.cssSelector("[data-test='error']");
    private static final By ITEM_TOTAL = By.className("summary_subtotal_label");
    private static final By TAX = By.className("summary_tax_label");
    private static final By GRAND_TOTAL = By.className("summary_total_label");
    private static final By PAYMENT_INFO = By.cssSelector("[data-test='payment-info-value']");
    private static final By SHIPPING_INFO = By.cssSelector("[data-test='shipping-info-value']");
    private static final By COMPLETE_HEADER = By.className("complete-header");
    private static final By COMPLETE_TEXT = By.className("complete-text");
    private static final By BACK_HOME_BUTTON = By.id("back-to-products");
    private static final By OVERVIEW_ITEM_NAME = By.className("inventory_item_name");
    private static final By OVERVIEW_ITEM_PRICE = By.className("inventory_item_price");
    private static final By OVERVIEW_ITEM_QUANTITY = By.className("cart_quantity");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CheckoutPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public String title() {
        return wait.until(d -> {
            try {
                String text = d.findElement(TITLE).getText();
                return text.isBlank() ? null : text;
            } catch (org.openqa.selenium.StaleElementReferenceException
                     | org.openqa.selenium.NoSuchElementException e) { return null; }
        });
    }

    /** Fills the step-one form; pass "" to leave a field empty. */
    public void fillInformation(String firstName, String lastName, String postalCode) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(FIRST_NAME)).sendKeys(firstName);
        wait.until(ExpectedConditions.visibilityOfElementLocated(LAST_NAME)).sendKeys(lastName);
        wait.until(ExpectedConditions.visibilityOfElementLocated(POSTAL_CODE)).sendKeys(postalCode);
    }

    public void continueCheckout() {
        wait.until(ExpectedConditions.elementToBeClickable(CONTINUE_BUTTON)).click();
        wait.until(d -> d.getCurrentUrl().contains("checkout-step-two")
                || !d.findElements(ERROR).isEmpty());
    }

    /** Cancel exists on both step one (back to cart) and step two (back to products). */
    public void cancel() {
        String before = driver.getCurrentUrl();
        wait.until(ExpectedConditions.elementToBeClickable(CANCEL_BUTTON)).click();
        wait.until(d -> !d.getCurrentUrl().equals(before));
    }

    public String errorText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR)).getText();
    }

    // --- Overview (step two) -------------------------------------------------

    /** Names of the line items listed on the overview, in display order. */
    public List<String> overviewItemNames() {
        title();
        return driver.findElements(OVERVIEW_ITEM_NAME).stream()
                .map(WebElement::getText).toList();
    }

    /** Prices of the line items listed on the overview, in display order. */
    public List<Double> overviewItemPrices() {
        title();
        return driver.findElements(OVERVIEW_ITEM_PRICE).stream()
                .map(e -> Double.parseDouble(e.getText().replace("$", "")))
                .toList();
    }

    /** Quantities of the line items listed on the overview, in display order. */
    public List<String> overviewItemQuantities() {
        title();
        return driver.findElements(OVERVIEW_ITEM_QUANTITY).stream()
                .map(WebElement::getText).toList();
    }

    public double itemTotal() {
        return parseAmount(ITEM_TOTAL);
    }

    public double tax() {
        return parseAmount(TAX);
    }

    public double grandTotal() {
        return parseAmount(GRAND_TOTAL);
    }

    public String paymentInfo() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PAYMENT_INFO)).getText();
    }

    public String shippingInfo() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(SHIPPING_INFO)).getText();
    }

    public void finish() {
        wait.until(ExpectedConditions.elementToBeClickable(FINISH_BUTTON)).click();
    }

    // --- Order complete ------------------------------------------------------

    public String completeHeader() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(COMPLETE_HEADER)).getText();
    }

    public String completeText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(COMPLETE_TEXT)).getText();
    }

    public InventoryPage backHome() {
        wait.until(ExpectedConditions.elementToBeClickable(BACK_HOME_BUTTON)).click();
        return new InventoryPage(driver);
    }

    private double parseAmount(By locator) {
        return wait.until(d -> {
            try {
                String text = d.findElement(locator).getText();
                return text.contains("$")
                        ? Double.parseDouble(text.substring(text.indexOf('$') + 1)) : null;
            } catch (org.openqa.selenium.StaleElementReferenceException
                     | org.openqa.selenium.NoSuchElementException e) { return null; }
        });
    }
}
