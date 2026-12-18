package com.mahmodyasser.saucedemo.tests;

import com.mahmodyasser.saucedemo.base.BaseTest;
import com.mahmodyasser.saucedemo.pages.CartPage;
import com.mahmodyasser.saucedemo.pages.CheckoutPage;
import com.mahmodyasser.saucedemo.pages.InventoryPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Checkout coverage: TC-SD-36..43 and TC-SD-62..66 (see TEST_CASES.md).
 * 8 test methods, 13 executions including data-provider rows.
 * Tax on the overview page is 8% of the item total, rounded to cents.
 */
public class CheckoutTest extends BaseTest {

    /** Logs in, adds the given products and goes to checkout step one. */
    private CheckoutPage startCheckout(String... productIds) {
        InventoryPage inventory = loginAsStandardUser();
        for (String productId : productIds) {
            inventory.addToCart(productId);
        }
        return inventory.openCart().checkout();
    }

    @DataProvider(name = "missingFields")
    public Object[][] missingFields() {
        return new Object[][]{
                {"", "QA", "12345", "First Name is required"},   // TC-SD-36
                {"Mahmod", "", "12345", "Last Name is required"},// TC-SD-37
                {"Mahmod", "QA", "", "Postal Code is required"}, // TC-SD-38
        };
    }

    @Test(dataProvider = "missingFields",
            description = "TC-SD-36..38 Each missing checkout field blocks Continue with its own error")
    public void checkoutFieldValidation(String firstName, String lastName,
                                        String postalCode, String expectedError) {
        CheckoutPage checkout = startCheckout("sauce-labs-onesie");
        Assert.assertEquals(checkout.title(), "Checkout: Your Information");
        checkout.fillInformation(firstName, lastName, postalCode);
        checkout.continueCheckout();
        Assert.assertTrue(checkout.errorText().contains(expectedError),
                "Expected error: " + expectedError);
        Assert.assertEquals(checkout.title(), "Checkout: Your Information",
                "Should stay on step one when validation fails");
    }

    @Test(description = "TC-SD-39 Cancel on checkout step one returns to the cart")
    public void cancelFromStepOne() {
        CheckoutPage checkout = startCheckout("sauce-labs-backpack");
        checkout.cancel();
        CartPage cart = new CartPage(driver);
        Assert.assertEquals(cart.title(), "Your Cart");
        Assert.assertEquals(cart.itemCount(), 1, "Item should still be in the cart");
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/cart.html"));
    }

    @Test(description = "TC-SD-40 Cancel on checkout overview (step two) returns to Products")
    public void cancelFromStepTwo() {
        CheckoutPage checkout = startCheckout("sauce-labs-backpack");
        checkout.fillInformation("Mahmod", "QA", "12345");
        checkout.continueCheckout();
        Assert.assertEquals(checkout.title(), "Checkout: Overview");
        checkout.cancel();
        Assert.assertTrue(new InventoryPage(driver).isLoaded(),
                "Overview Cancel should return to Products");
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/inventory.html"));
    }

    @Test(description = "TC-SD-41 Single-item totals (item + 8% tax), finish, thank-you and Back Home")
    public void singleItemTotalsAndFinish() {
        CheckoutPage checkout = startCheckout("sauce-labs-backpack"); // $29.99
        checkout.fillInformation("Mahmod", "QA", "12345");
        checkout.continueCheckout();

        Assert.assertEquals(checkout.title(), "Checkout: Overview");
        Assert.assertEquals(checkout.itemTotal(), 29.99, 0.001);
        Assert.assertEquals(checkout.tax(), 2.40, 0.001, "8% tax on $29.99");
        Assert.assertEquals(checkout.grandTotal(), 32.39, 0.001);
        Assert.assertEquals(checkout.paymentInfo(), "SauceCard #31337");
        Assert.assertEquals(checkout.shippingInfo(), "Free Pony Express Delivery!");

        checkout.finish();
        Assert.assertEquals(checkout.completeHeader(), "Thank you for your order!");
        Assert.assertTrue(checkout.completeText().contains("Your order has been dispatched"));

        InventoryPage home = checkout.backHome();
        Assert.assertTrue(home.isLoaded(), "Back Home should return to Products");
        Assert.assertFalse(home.hasCartBadge(), "Cart should be empty after ordering");
    }

    @Test(description = "TC-SD-42 Multi-item overview totals: item total, 8% tax and grand total")
    public void multipleItemTotals() {
        // Backpack $29.99 + Bike Light $9.99 + Onesie $7.99 = $47.97
        CheckoutPage checkout = startCheckout(
                "sauce-labs-backpack", "sauce-labs-bike-light", "sauce-labs-onesie");
        checkout.fillInformation("Mahmod", "QA", "12345");
        checkout.continueCheckout();

        Assert.assertEquals(checkout.itemTotal(), 47.97, 0.001);
        Assert.assertEquals(checkout.tax(), 3.84, 0.001, "8% tax on $47.97");
        Assert.assertEquals(checkout.grandTotal(), 51.81, 0.001);
    }

    @Test(description = "TC-SD-43 Empty-cart checkout is allowed by the site and totals $0.00")
    public void emptyCartCheckout() {
        // Actual site behaviour (documented, not ideal): checkout with an
        // empty cart is not blocked and can be finished with $0 totals.
        InventoryPage inventory = loginAsStandardUser();
        CheckoutPage checkout = inventory.openCart().checkout();
        checkout.fillInformation("Mahmod", "QA", "12345");
        checkout.continueCheckout();

        Assert.assertEquals(checkout.title(), "Checkout: Overview");
        Assert.assertEquals(checkout.itemTotal(), 0.00, 0.001);
        Assert.assertEquals(checkout.tax(), 0.00, 0.001);
        Assert.assertEquals(checkout.grandTotal(), 0.00, 0.001);

        checkout.finish();
        Assert.assertEquals(checkout.completeHeader(), "Thank you for your order!");
    }

    /**
     * Varied carts for the overview: each row is a distinct basket whose
     * 8% tax exercises a different cent-rounding case. The overview line
     * items (names, prices, quantities) are asserted as well as the totals.
     */
    @DataProvider(name = "overviewCarts")
    public Object[][] overviewCarts() {
        return new Object[][]{
                // TC-SD-62 cheapest single item: 7.99, tax 0.6392 -> 0.64
                {List.of("sauce-labs-onesie"),
                        List.of("Sauce Labs Onesie"), List.of(7.99),
                        7.99, 0.64, 8.63},
                // TC-SD-63 two items: 9.99 + 49.99 = 59.98, tax 4.7984 -> 4.80
                {List.of("sauce-labs-bike-light", "sauce-labs-fleece-jacket"),
                        List.of("Sauce Labs Bike Light", "Sauce Labs Fleece Jacket"),
                        List.of(9.99, 49.99),
                        59.98, 4.80, 64.78},
                // TC-SD-64 equal-price pair: 15.99 + 15.99 = 31.98, tax 2.5584 -> 2.56
                {List.of("sauce-labs-bolt-t-shirt", "test.allthethings()-t-shirt-(red)"),
                        List.of("Sauce Labs Bolt T-Shirt", "Test.allTheThings() T-Shirt (Red)"),
                        List.of(15.99, 15.99),
                        31.98, 2.56, 34.54},
                // TC-SD-65 whole catalogue: 129.94, tax 10.3952 -> 10.40
                {List.of("sauce-labs-backpack", "sauce-labs-bike-light",
                                "sauce-labs-bolt-t-shirt", "sauce-labs-fleece-jacket",
                                "sauce-labs-onesie", "test.allthethings()-t-shirt-(red)"),
                        List.of("Sauce Labs Backpack", "Sauce Labs Bike Light",
                                "Sauce Labs Bolt T-Shirt", "Sauce Labs Fleece Jacket",
                                "Sauce Labs Onesie", "Test.allTheThings() T-Shirt (Red)"),
                        List.of(29.99, 9.99, 15.99, 49.99, 7.99, 15.99),
                        129.94, 10.40, 140.34},
        };
    }

    @Test(dataProvider = "overviewCarts",
            description = "TC-SD-62..65 Overview line items and tax/total rounding for varied carts")
    public void overviewItemsAndTotals(List<String> productIds, List<String> expectedNames,
                                       List<Double> expectedPrices, double expectedItemTotal,
                                       double expectedTax, double expectedGrandTotal) {
        CheckoutPage checkout = startCheckout(productIds.toArray(new String[0]));
        checkout.fillInformation("Mahmod", "QA", "12345");
        checkout.continueCheckout();

        Assert.assertEquals(checkout.title(), "Checkout: Overview");
        Assert.assertEquals(checkout.overviewItemNames(), expectedNames,
                "Overview should list exactly the cart items");
        Assert.assertEquals(checkout.overviewItemPrices(), expectedPrices,
                "Overview prices should match the catalogue prices");
        Assert.assertEquals(checkout.overviewItemQuantities(),
                expectedNames.stream().map(name -> "1").toList(),
                "Every overview quantity should be 1");
        Assert.assertEquals(checkout.itemTotal(), expectedItemTotal, 0.001,
                "Item total for " + expectedNames);
        Assert.assertEquals(checkout.tax(), expectedTax, 0.001,
                "8% tax rounded to cents for " + expectedNames);
        Assert.assertEquals(checkout.grandTotal(), expectedGrandTotal, 0.001,
                "Grand total for " + expectedNames);
    }

    @Test(description = "TC-SD-66 Cancel on the overview keeps the cart contents intact")
    public void cancelFromStepTwoKeepsCart() {
        CheckoutPage checkout = startCheckout("sauce-labs-backpack");
        checkout.fillInformation("Mahmod", "QA", "12345");
        checkout.continueCheckout();
        Assert.assertEquals(checkout.title(), "Checkout: Overview");

        checkout.cancel();
        InventoryPage inventory = new InventoryPage(driver);
        Assert.assertTrue(inventory.isLoaded(),
                "Overview Cancel should return to Products");
        Assert.assertEquals(inventory.cartBadge(), "1",
                "Badge should still show the item after cancelling");

        CartPage cart = inventory.openCart();
        Assert.assertEquals(cart.itemCount(), 1);
        Assert.assertEquals(cart.itemNames(), List.of("Sauce Labs Backpack"),
                "Item should still be in the cart after cancelling the overview");
    }
}
