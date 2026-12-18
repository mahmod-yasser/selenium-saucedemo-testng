package com.mahmodyasser.saucedemo.tests;

import com.mahmodyasser.saucedemo.base.BaseTest;
import com.mahmodyasser.saucedemo.pages.CartPage;
import com.mahmodyasser.saucedemo.pages.InventoryPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Cart coverage: TC-SD-33..35 (see TEST_CASES.md). 3 test methods.
 */
public class CartTest extends BaseTest {

    @Test(description = "TC-SD-33 Cart page lists added items with quantity 1 and correct prices")
    public void cartContents() {
        InventoryPage inventory = loginAsStandardUser();
        inventory.addToCart("sauce-labs-backpack");
        inventory.addToCart("sauce-labs-onesie");
        CartPage cart = inventory.openCart();

        Assert.assertEquals(cart.title(), "Your Cart");
        Assert.assertEquals(cart.itemCount(), 2);
        Assert.assertEquals(cart.itemNames(),
                List.of("Sauce Labs Backpack", "Sauce Labs Onesie"));
        Assert.assertEquals(cart.itemPrices(), List.of(29.99, 7.99));
        Assert.assertEquals(cart.itemQuantities(), List.of("1", "1"));
    }

    @Test(description = "TC-SD-34 Continue shopping returns to Products and keeps the cart")
    public void continueShopping() {
        InventoryPage inventory = loginAsStandardUser();
        inventory.addToCart("sauce-labs-bike-light");
        CartPage cart = inventory.openCart();

        InventoryPage back = cart.continueShopping();
        Assert.assertTrue(back.isLoaded(), "Continue shopping should return to Products");
        Assert.assertEquals(back.cartBadge(), "1", "Cart contents should be kept");
    }

    @Test(description = "TC-SD-35 Removing an item from the cart page updates list and badge")
    public void removeFromCartPage() {
        InventoryPage inventory = loginAsStandardUser();
        inventory.addToCart("sauce-labs-backpack");
        inventory.addToCart("sauce-labs-fleece-jacket");
        CartPage cart = inventory.openCart();
        Assert.assertEquals(cart.itemCount(), 2);

        cart.removeItem("sauce-labs-backpack");
        Assert.assertEquals(cart.itemCount(), 1);
        Assert.assertEquals(cart.itemNames(), List.of("Sauce Labs Fleece Jacket"));
        Assert.assertEquals(inventory.cartBadge(), "1", "Badge should drop to 1");
    }
}
