package com.mahmodyasser.saucedemo.tests;

import com.mahmodyasser.saucedemo.base.BaseTest;
import com.mahmodyasser.saucedemo.pages.CartPage;
import com.mahmodyasser.saucedemo.pages.InventoryPage;
import com.mahmodyasser.saucedemo.pages.LoginPage;
import com.mahmodyasser.saucedemo.pages.MenuPage;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Burger-menu coverage: TC-SD-44..48 and TC-SD-67 (see TEST_CASES.md).
 * 6 test methods, 6 executions.
 */
public class MenuTest extends BaseTest {

    @Test(description = "TC-SD-44 Burger menu opens (links visible) and closes again")
    public void menuOpenAndClose() {
        loginAsStandardUser();
        MenuPage menu = new MenuPage(driver);
        Assert.assertFalse(menu.isMenuOpen(), "Menu should start closed");

        menu.openMenu();
        Assert.assertTrue(menu.isMenuOpen(), "Menu should be open");
        Assert.assertTrue(menu.isLogoutVisible(), "Menu links should be visible");

        menu.closeMenu();
        Assert.assertFalse(menu.isMenuOpen(), "Menu should be closed again");
    }

    @Test(description = "TC-SD-45 All Items in the menu returns from the cart to Products")
    public void allItemsReturnsToProducts() {
        InventoryPage inventory = loginAsStandardUser();
        CartPage cart = inventory.openCart();
        Assert.assertEquals(cart.title(), "Your Cart");

        MenuPage menu = new MenuPage(driver);
        menu.openMenu();
        menu.clickAllItems();
        Assert.assertTrue(new InventoryPage(driver).isLoaded(),
                "All Items should land on Products");
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/inventory.html"));
    }

    @Test(description = "TC-SD-46 About in the menu leaves the demo site for saucelabs.com")
    public void aboutOpensSauceLabsSite() {
        loginAsStandardUser();
        MenuPage menu = new MenuPage(driver);
        menu.openMenu();
        menu.clickAbout();
        wait.until(ExpectedConditions.urlContains("saucelabs.com"));
        Assert.assertTrue(driver.getCurrentUrl().contains("saucelabs.com"),
                "About should navigate to saucelabs.com, was: " + driver.getCurrentUrl());
    }

    @Test(description = "TC-SD-47 Logout returns to the login page")
    public void logoutReturnsToLogin() {
        loginAsStandardUser();
        MenuPage menu = new MenuPage(driver);
        menu.openMenu();
        menu.clickLogout();
        Assert.assertTrue(new LoginPage(driver).isLoginButtonDisplayed(),
                "Logout should show the login form again");
    }

    @Test(description = "TC-SD-48 Reset App State clears the cart badge")
    public void resetAppStateClearsCart() {
        InventoryPage inventory = loginAsStandardUser();
        inventory.addToCart("sauce-labs-backpack");
        inventory.addToCart("sauce-labs-onesie");
        Assert.assertEquals(inventory.cartBadge(), "2");

        MenuPage menu = new MenuPage(driver);
        menu.openMenu();
        menu.clickResetAppState();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.className("shopping_cart_badge")));
        Assert.assertFalse(inventory.hasCartBadge(),
                "Badge should be gone after Reset App State");
    }

    @Test(description = "TC-SD-67 Logout invalidates the session (direct inventory URL is guarded again)")
    public void logoutInvalidatesSession() {
        loginAsStandardUser();
        MenuPage menu = new MenuPage(driver);
        menu.openMenu();
        menu.clickLogout();
        Assert.assertTrue(new LoginPage(driver).isLoginButtonDisplayed(),
                "Logout should show the login form again");

        LoginPage login = new LoginPage(driver).openUrl(BASE_URL + "/inventory.html");
        Assert.assertTrue(login.errorText()
                        .contains("You can only access '/inventory.html' when you are logged in"),
                "Inventory should be guarded again after logout");
        Assert.assertTrue(login.isLoginButtonDisplayed(),
                "Should be redirected to the login page after logout");
    }
}
