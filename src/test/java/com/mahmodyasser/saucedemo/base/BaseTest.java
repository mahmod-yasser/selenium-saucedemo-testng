package com.mahmodyasser.saucedemo.base;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import java.time.Duration;
public class BaseTest {
    protected WebDriver driver;
    protected WebDriverWait wait;
    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        if (!"false".equalsIgnoreCase(System.getProperty("headless", "true")))
            options.addArguments("--headless=new");
        options.addArguments("--no-sandbox","--disable-dev-shm-usage","--window-size=1920,1080","--disable-notifications");
        String proxy=System.getenv("CHROME_PROXY"); if(proxy!=null&&!proxy.isBlank()) options.addArguments("--proxy-server="+proxy,"--ignore-certificate-errors");
        String bin = System.getenv("CHROME_BIN");
        if (bin != null && !bin.isBlank()) options.setBinary(bin);
        driver = new ChromeDriver(options); // Selenium Manager resolves the driver
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }
    @AfterMethod(alwaysRun = true)
    public void tearDown() { if (driver != null) driver.quit(); }
}
