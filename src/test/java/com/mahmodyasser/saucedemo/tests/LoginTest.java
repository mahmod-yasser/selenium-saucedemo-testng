package com.mahmodyasser.saucedemo.tests;

import com.mahmodyasser.saucedemo.base.BaseTest;
import com.mahmodyasser.saucedemo.pages.InventoryPage;
import com.mahmodyasser.saucedemo.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Login coverage: TC-SD-01..15 and TC-SD-49..53 (see TEST_CASES.md).
 * 8 test methods, 20 executions including data-provider rows.
 */
public class LoginTest extends BaseTest {

    /**
     * All demo users that can log in. Only stable behaviour is asserted
     * (lands on Products, 6 items): problem_user has broken images,
     * error_user throws errors on some actions, visual_user has visual
     * glitches and performance_glitch_user is deliberately slow, so
     * nothing beyond a successful login is checked for them here.
     */
    @DataProvider(name = "validUsers")
    public Object[][] validUsers() {
        return new Object[][]{
                {"standard_user"},          // TC-SD-01
                {"problem_user"},           // TC-SD-02
                {"performance_glitch_user"},// TC-SD-03
                {"error_user"},             // TC-SD-04
                {"visual_user"},            // TC-SD-05
        };
    }

    @Test(dataProvider = "validUsers",
            description = "TC-SD-01..05 Valid demo user logs in and sees 6 products")
    public void validUserCanLogin(String username) {
        InventoryPage inventory = loginAs(username);
        Assert.assertTrue(inventory.isLoaded(), username + " should land on Products");
        Assert.assertEquals(inventory.productCount(), 6,
                username + " should see all 6 products");
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/inventory.html"));
    }

    @Test(description = "TC-SD-06 Locked-out user sees the locked error")
    public void lockedOutUser() {
        LoginPage login = new LoginPage(driver).open();
        login.login("locked_out_user", PASSWORD);
        Assert.assertTrue(login.errorText().contains("Sorry, this user has been locked out"),
                "Locked-out error expected");
        Assert.assertTrue(login.isLoginButtonDisplayed(), "Should stay on the login page");
    }

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][]{
                {"unknown_user", PASSWORD},        // TC-SD-07 wrong username
                {STANDARD_USER, "wrong_password"}, // TC-SD-08 wrong password
        };
    }

    @Test(dataProvider = "invalidCredentials",
            description = "TC-SD-07/08 Wrong username or password shows mismatch error")
    public void invalidCredentials(String username, String password) {
        LoginPage login = new LoginPage(driver).open();
        login.login(username, password);
        Assert.assertTrue(login.errorText().contains("Username and password do not match"),
                "Mismatch error expected for " + username);
    }

    @DataProvider(name = "emptyFields")
    public Object[][] emptyFields() {
        return new Object[][]{
                {"", "", "Username is required"},              // TC-SD-09 both empty
                {"", PASSWORD, "Username is required"},        // TC-SD-10 empty username
                {STANDARD_USER, "", "Password is required"},   // TC-SD-11 empty password
        };
    }

    @Test(dataProvider = "emptyFields",
            description = "TC-SD-09..11 Empty username/password validation")
    public void emptyFields(String username, String password, String expectedError) {
        LoginPage login = new LoginPage(driver).open();
        login.login(username, password);
        Assert.assertTrue(login.errorText().contains(expectedError),
                "Expected error: " + expectedError);
    }

    @Test(description = "TC-SD-12 Error banner can be dismissed with its close button")
    public void errorBannerCloseButton() {
        LoginPage login = new LoginPage(driver).open();
        login.login(STANDARD_USER, "wrong_password");
        login.errorText(); // wait for the banner before asserting (no implicit wait)
        Assert.assertTrue(login.isErrorDisplayed(), "Error should be shown first");
        login.closeError();
        Assert.assertFalse(login.isErrorDisplayed(), "Error should be gone after closing");
        Assert.assertTrue(login.isLoginButtonDisplayed());
    }

    @DataProvider(name = "protectedPages")
    public Object[][] protectedPages() {
        // {URL path to open, path named in the guard error} — the two differ
        // for the product-detail URL, whose error names the page without
        // the ?id= query string.
        return new Object[][]{
                {"/inventory.html", "/inventory.html"},               // TC-SD-13
                {"/cart.html", "/cart.html"},                         // TC-SD-14
                {"/checkout-step-one.html", "/checkout-step-one.html"},// TC-SD-15
                {"/checkout-step-two.html", "/checkout-step-two.html"},// TC-SD-49
                {"/checkout-complete.html", "/checkout-complete.html"},// TC-SD-50
                {"/inventory-item.html?id=0", "/inventory-item.html"}, // TC-SD-51
        };
    }

    @Test(dataProvider = "protectedPages",
            description = "TC-SD-13..15/49..51 Direct URL access while logged out redirects to login with error")
    public void directAccessWhileLoggedOut(String path, String pathInError) {
        LoginPage login = new LoginPage(driver).openUrl(BASE_URL + path);
        Assert.assertTrue(login.errorText()
                        .contains("You can only access '" + pathInError + "' when you are logged in"),
                "Logged-out access error expected for " + path);
        Assert.assertTrue(login.isLoginButtonDisplayed(),
                "Should be redirected to the login page for " + path);
    }

    @Test(description = "TC-SD-52 Correct login succeeds after a wrong-password error")
    public void loginSucceedsAfterError() {
        LoginPage login = new LoginPage(driver).open();
        login.login(STANDARD_USER, "wrong_password");
        Assert.assertTrue(login.errorText().contains("Username and password do not match"),
                "Mismatch error expected on the first attempt");

        login.login(STANDARD_USER, PASSWORD);
        InventoryPage inventory = new InventoryPage(driver);
        Assert.assertTrue(inventory.isLoaded(),
                "Retrying with the correct password should land on Products");
        Assert.assertEquals(inventory.productCount(), 6);
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/inventory.html"));
    }

    @Test(description = "TC-SD-53 Username is case-sensitive (uppercase is rejected)")
    public void usernameIsCaseSensitive() {
        LoginPage login = new LoginPage(driver).open();
        login.login("STANDARD_USER", PASSWORD);
        Assert.assertTrue(login.errorText().contains("Username and password do not match"),
                "Uppercase username should be rejected as a mismatch");
        Assert.assertTrue(login.isLoginButtonDisplayed(), "Should stay on the login page");
    }
}
