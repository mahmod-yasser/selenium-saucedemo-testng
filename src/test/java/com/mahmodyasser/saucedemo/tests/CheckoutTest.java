package com.mahmodyasser.saucedemo.tests;

import com.mahmodyasser.saucedemo.base.BaseTest;
import com.mahmodyasser.saucedemo.pages.CartPage;
import com.mahmodyasser.saucedemo.pages.CheckoutPage;
import com.mahmodyasser.saucedemo.pages.InventoryPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Checkout coverage: TC-SD-36..43 (see TEST_CASES.md).
 * 6 test methods, 8 executions including data-provider rows.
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
}
