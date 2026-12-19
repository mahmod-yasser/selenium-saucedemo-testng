package com.mahmodyasser.saucedemo.base;

import com.mahmodyasser.saucedemo.pages.InventoryPage;
import com.mahmodyasser.saucedemo.pages.LoginPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

/**
 * Base class for all SauceDemo tests: fresh headless Chrome per test method
 * (so every data-provider row also runs in a clean, logged-out session).
 */
public class BaseTest {

    public static final String BASE_URL = "https://www.saucedemo.com";
    public static final String STANDARD_USER = "standard_user";
    public static final String PASSWORD = "secret_sauce";

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        if (!"false".equalsIgnoreCase(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage",
                "--window-size=1920,1080", "--disable-notifications");
        String proxy = System.getenv("CHROME_PROXY");
        if (proxy != null && !proxy.isBlank()) {
            options.addArguments("--proxy-server=" + proxy, "--ignore-certificate-errors");
        }
        String bin = System.getenv("CHROME_BIN");
        if (bin != null && !bin.isBlank()) {
            options.setBinary(bin);
        }
        driver = new ChromeDriver(options); // Selenium Manager resolves the driver
        // Explicit waits only: no implicit wait, so waits never mix/compound
        // unpredictably (Selenium docs warn against combining the two).
        // Page objects wait explicitly before counting/listing elements.
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Current driver, for listeners (e.g. screenshot on failure). */
    public WebDriver getDriver() {
        return driver;
    }

    /** Logs in with the given user and returns the inventory page object. */
    protected InventoryPage loginAs(String username) {
        new LoginPage(driver).open().login(username, PASSWORD);
        InventoryPage inventory = new InventoryPage(driver);
        inventory.isLoaded();
        return inventory;
    }

    /** Logs in as standard_user (the fully working demo account). */
    protected InventoryPage loginAsStandardUser() {
        return loginAs(STANDARD_USER);
    }
}
