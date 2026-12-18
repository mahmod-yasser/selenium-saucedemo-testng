package com.mahmodyasser.saucedemo.tests;
import com.mahmodyasser.saucedemo.base.BaseTest;
import com.mahmodyasser.saucedemo.pages.*;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;
/** SauceDemo (Swag Labs) end-to-end practice suite. Test cases: see TEST_CASES.md */
public class SauceDemoTest extends BaseTest {
    private static final String PASS = "secret_sauce";
    @Test(description="TC-SD-01 Valid login lands on Products with 6 items")
    public void validLogin() {
        new LoginPage(driver).open().login("standard_user", PASS);
        InventoryPage inv = new InventoryPage(driver);
        Assert.assertTrue(inv.isLoaded()); Assert.assertEquals(inv.productCount(), 6);
    }
    @Test(description="TC-SD-02 Locked-out user sees locked error")
    public void lockedOutUser() {
        LoginPage lp = new LoginPage(driver).open(); lp.login("locked_out_user", PASS);
        Assert.assertTrue(lp.errorText().contains("Sorry, this user has been locked out"));
    }
    @Test(description="TC-SD-03 Wrong password shows mismatch error")
    public void invalidPassword() {
        LoginPage lp = new LoginPage(driver).open(); lp.login("standard_user", "wrong_password");
        Assert.assertTrue(lp.errorText().contains("Username and password do not match"));
    }
    @Test(description="TC-SD-04 Empty credentials validation")
    public void emptyCredentials() {
        LoginPage lp = new LoginPage(driver).open(); lp.login("", "");
        Assert.assertTrue(lp.errorText().contains("Username is required"));
    }
    @Test(description="TC-SD-05 Add two products, badge = 2; remove one, badge = 1")
    public void addAndRemoveFromCart() {
        new LoginPage(driver).open().login("standard_user", PASS);
        InventoryPage inv = new InventoryPage(driver); Assert.assertTrue(inv.isLoaded());
        inv.addToCart("sauce-labs-backpack"); inv.addToCart("sauce-labs-bike-light");
        Assert.assertEquals(inv.cartBadge(), "2");
        inv.removeFromCart("sauce-labs-backpack");
        Assert.assertEquals(inv.cartBadge(), "1");
    }
    @Test(description="TC-SD-06 Sort by price low-to-high puts cheapest first ($7.99)")
    public void sortPriceLowToHigh() {
        new LoginPage(driver).open().login("standard_user", PASS);
        InventoryPage inv = new InventoryPage(driver); Assert.assertTrue(inv.isLoaded());
        inv.sortBy("lohi"); Assert.assertEquals(inv.firstPrice(), 7.99);
    }
    @Test(description="TC-SD-07 Full checkout completes with thank-you message")
    public void checkoutHappyPath() {
        new LoginPage(driver).open().login("standard_user", PASS);
        InventoryPage inv = new InventoryPage(driver); Assert.assertTrue(inv.isLoaded());
        inv.addToCart("sauce-labs-backpack"); inv.openCart();
        wait.until(ExpectedConditions.elementToBeClickable(By.id("checkout"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("first-name"))).sendKeys("Mahmod");
        driver.findElement(By.id("last-name")).sendKeys("QA");
        driver.findElement(By.id("postal-code")).sendKeys("12345");
        driver.findElement(By.id("continue")).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.id("finish"))).click();
        String done = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("complete-header"))).getText();
        Assert.assertEquals(done, "Thank you for your order!");
    }
    @Test(description="TC-SD-08 Checkout without first name is blocked")
    public void checkoutValidation() {
        new LoginPage(driver).open().login("standard_user", PASS);
        InventoryPage inv = new InventoryPage(driver); Assert.assertTrue(inv.isLoaded());
        inv.addToCart("sauce-labs-onesie"); inv.openCart();
        wait.until(ExpectedConditions.elementToBeClickable(By.id("checkout"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.id("continue"))).click();
        String err = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='error']"))).getText();
        Assert.assertTrue(err.contains("First Name is required"));
    }
}
