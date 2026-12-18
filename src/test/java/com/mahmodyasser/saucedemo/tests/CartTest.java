package com.mahmodyasser.saucedemo.tests;

import com.mahmodyasser.saucedemo.base.BaseTest;
import com.mahmodyasser.saucedemo.pages.CartPage;
import com.mahmodyasser.saucedemo.pages.InventoryPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Cart coverage: TC-SD-33..35 and TC-SD-59..61 (see TEST_CASES.md).
 * 6 test methods, 6 executions.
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

    @Test(description = "TC-SD-59 Removing the last item on the cart page empties the cart and badge")
    public void removeLastItemFromCartPage() {
        InventoryPage inventory = loginAsStandardUser();
        inventory.addToCart("sauce-labs-onesie");
        CartPage cart = inventory.openCart();
        Assert.assertEquals(cart.itemCount(), 1);

        cart.removeItem("sauce-labs-onesie");
        Assert.assertEquals(cart.title(), "Your Cart", "Should stay on the cart page");
        Assert.assertEquals(cart.itemCount(), 0, "Cart should list no items");
        Assert.assertEquals(cart.itemNames(), List.of());
        Assert.assertFalse(inventory.hasCartBadge(),
                "Badge should disappear when the last item is removed");
    }

    @Test(description = "TC-SD-60 Cart lists items in the order they were added")
    public void cartKeepsAddOrder() {
        // Added in reverse catalogue order on purpose: the cart should
        // follow add order, not catalogue order.
        InventoryPage inventory = loginAsStandardUser();
        inventory.addToCart("sauce-labs-onesie");
        inventory.addToCart("sauce-labs-backpack");
        CartPage cart = inventory.openCart();

        Assert.assertEquals(cart.itemNames(),
                List.of("Sauce Labs Onesie", "Sauce Labs Backpack"));
        Assert.assertEquals(cart.itemPrices(), List.of(7.99, 29.99));
    }

    @Test(description = "TC-SD-61 Continue shopping, add a second item, cart holds both")
    public void continueShoppingThenAddMore() {
        InventoryPage inventory = loginAsStandardUser();
        inventory.addToCart("sauce-labs-bike-light");

        InventoryPage back = inventory.openCart().continueShopping();
        Assert.assertTrue(back.isLoaded(), "Continue shopping should return to Products");
        back.addToCart("sauce-labs-onesie");
        Assert.assertEquals(back.cartBadge(), "2",
                "Badge should count the kept item plus the newly added one");

        CartPage cart = back.openCart();
        Assert.assertEquals(cart.itemNames(),
                List.of("Sauce Labs Bike Light", "Sauce Labs Onesie"));
        Assert.assertEquals(cart.itemQuantities(), List.of("1", "1"));
    }
}
