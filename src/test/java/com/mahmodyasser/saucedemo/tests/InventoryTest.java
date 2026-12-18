package com.mahmodyasser.saucedemo.tests;

import com.mahmodyasser.saucedemo.base.BaseTest;
import com.mahmodyasser.saucedemo.pages.InventoryPage;
import com.mahmodyasser.saucedemo.pages.ProductDetailPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Inventory coverage: TC-SD-16..32 (see TEST_CASES.md).
 * 4 test methods, 17 executions including data-provider rows.
 */
public class InventoryTest extends BaseTest {

    private static final List<String> ALL_PRODUCT_IDS = List.of(
            "sauce-labs-backpack", "sauce-labs-bike-light", "sauce-labs-bolt-t-shirt",
            "sauce-labs-fleece-jacket", "sauce-labs-onesie", "test.allthethings()-t-shirt-(red)");

    /** The 6 catalogue products: display name, price, add-to-cart button id suffix. */
    @DataProvider(name = "products")
    public Object[][] products() {
        return new Object[][]{
                {"Sauce Labs Backpack", 29.99, "sauce-labs-backpack"},                    // TC-SD-16
                {"Sauce Labs Bike Light", 9.99, "sauce-labs-bike-light"},                 // TC-SD-17
                {"Sauce Labs Bolt T-Shirt", 15.99, "sauce-labs-bolt-t-shirt"},            // TC-SD-18
                {"Sauce Labs Fleece Jacket", 49.99, "sauce-labs-fleece-jacket"},          // TC-SD-19
                {"Sauce Labs Onesie", 7.99, "sauce-labs-onesie"},                         // TC-SD-20
                {"Test.allTheThings() T-Shirt (Red)", 15.99, "test.allthethings()-t-shirt-(red)"}, // TC-SD-21
        };
    }

    @Test(dataProvider = "products",
            description = "TC-SD-16..21 Each product is listed with its price; add/remove updates the badge")
    public void productListedAndAddRemove(String name, double price, String productId) {
        InventoryPage inventory = loginAsStandardUser();
        Assert.assertTrue(inventory.productNames().contains(name), name + " should be listed");
        Assert.assertEquals(inventory.priceForProduct(name), price, 0.001,
                "Price of " + name);
        Assert.assertFalse(inventory.hasCartBadge(), "Badge should be hidden for an empty cart");

        inventory.addToCart(productId);
        Assert.assertEquals(inventory.cartBadge(), "1", "Badge after adding " + name);
        Assert.assertTrue(inventory.isRemoveButtonShown(productId),
                "Button should flip to Remove for " + name);

        inventory.removeFromCart(productId);
        Assert.assertFalse(inventory.hasCartBadge(), "Badge should disappear after removing " + name);
        Assert.assertFalse(inventory.isRemoveButtonShown(productId),
                "Button should flip back to Add to cart for " + name);
    }

    @DataProvider(name = "sortOrders")
    public Object[][] sortOrders() {
        List<String> az = List.of("Sauce Labs Backpack", "Sauce Labs Bike Light",
                "Sauce Labs Bolt T-Shirt", "Sauce Labs Fleece Jacket", "Sauce Labs Onesie",
                "Test.allTheThings() T-Shirt (Red)");
        return new Object[][]{
                {"az", az, List.of(29.99, 9.99, 15.99, 49.99, 7.99, 15.99)},                 // TC-SD-22
                {"za", List.of("Test.allTheThings() T-Shirt (Red)", "Sauce Labs Onesie",
                        "Sauce Labs Fleece Jacket", "Sauce Labs Bolt T-Shirt",
                        "Sauce Labs Bike Light", "Sauce Labs Backpack"),
                        List.of(15.99, 7.99, 49.99, 15.99, 9.99, 29.99)},                    // TC-SD-23
                {"lohi", List.of("Sauce Labs Onesie", "Sauce Labs Bike Light",
                        "Sauce Labs Bolt T-Shirt", "Test.allTheThings() T-Shirt (Red)",
                        "Sauce Labs Backpack", "Sauce Labs Fleece Jacket"),
                        List.of(7.99, 9.99, 15.99, 15.99, 29.99, 49.99)},                    // TC-SD-24
                {"hilo", List.of("Sauce Labs Fleece Jacket", "Sauce Labs Backpack",
                        "Sauce Labs Bolt T-Shirt", "Test.allTheThings() T-Shirt (Red)",
                        "Sauce Labs Bike Light", "Sauce Labs Onesie"),
                        List.of(49.99, 29.99, 15.99, 15.99, 9.99, 7.99)},                    // TC-SD-25
        };
    }

    @Test(dataProvider = "sortOrders",
            description = "TC-SD-22..25 Sorting reorders the full product list (names and prices)")
    public void sortOrders(String sortValue, List<String> expectedNames, List<Double> expectedPrices) {
        InventoryPage inventory = loginAsStandardUser();
        inventory.sortBy(sortValue);
        Assert.assertEquals(inventory.productNames(), expectedNames,
                "Full name order for sort " + sortValue);
        Assert.assertEquals(inventory.productPrices(), expectedPrices,
                "Full price order for sort " + sortValue);
    }

    /** Each product's detail page: name, price and a distinctive description fragment. */
    @DataProvider(name = "productDetails")
    public Object[][] productDetails() {
        return new Object[][]{
                {"Sauce Labs Backpack", 29.99, "carry.allTheThings()"},              // TC-SD-26
                {"Sauce Labs Bike Light", 9.99, "riding your bike at night"},         // TC-SD-27
                {"Sauce Labs Bolt T-Shirt", 15.99, "testing superhero"},              // TC-SD-28
                {"Sauce Labs Fleece Jacket", 49.99, "midweight quarter-zip fleece jacket"}, // TC-SD-29
                {"Sauce Labs Onesie", 7.99, "junior automation engineer"},            // TC-SD-30
                {"Test.allTheThings() T-Shirt (Red)", 15.99, "cozying up to your keyboard"}, // TC-SD-31
        };
    }

    @Test(dataProvider = "productDetails",
            description = "TC-SD-26..31 Product detail page shows name/price/description; Back returns to Products")
    public void productDetailPage(String name, double price, String descriptionFragment) {
        InventoryPage inventory = loginAsStandardUser();
        ProductDetailPage detail = inventory.openProduct(name);
        Assert.assertEquals(detail.productName(), name);
        Assert.assertEquals(detail.price(), price, 0.001, "Detail price of " + name);
        Assert.assertTrue(detail.description().contains(descriptionFragment),
                "Description of " + name + " should mention: " + descriptionFragment);
        Assert.assertTrue(detail.backToProducts().isLoaded(),
                "Back to products should return to the Products page");
    }

    @Test(description = "TC-SD-32 Add all 6 products (badge = 6), then remove all (badge gone)")
    public void addAllThenRemoveAll() {
        InventoryPage inventory = loginAsStandardUser();
        ALL_PRODUCT_IDS.forEach(inventory::addToCart);
        Assert.assertEquals(inventory.cartBadge(), "6", "Badge with all 6 products in cart");
        ALL_PRODUCT_IDS.forEach(inventory::removeFromCart);
        Assert.assertFalse(inventory.hasCartBadge(), "Badge should be gone after removing all");
    }
}
