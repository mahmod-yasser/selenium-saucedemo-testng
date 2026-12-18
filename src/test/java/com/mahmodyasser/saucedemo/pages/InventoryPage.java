package com.mahmodyasser.saucedemo.pages;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.util.List;
public class InventoryPage {
    private final WebDriver driver; private final WebDriverWait wait;
    public InventoryPage(WebDriver d){driver=d;wait=new WebDriverWait(d,java.time.Duration.ofSeconds(20));}
    public boolean isLoaded(){return wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("title"))).getText().equals("Products");}
    public int productCount(){return driver.findElements(By.className("inventory_item")).size();}
    public void addToCart(String id){driver.findElement(By.id("add-to-cart-"+id)).click();}
    public void removeFromCart(String id){driver.findElement(By.id("remove-"+id)).click();}
    public String cartBadge(){List<WebElement> b=driver.findElements(By.className("shopping_cart_badge"));return b.isEmpty()?"0":b.get(0).getText();}
    public void sortBy(String value){new Select(driver.findElement(By.className("product_sort_container"))).selectByValue(value);}
    public double firstPrice(){return Double.parseDouble(driver.findElements(By.className("inventory_item_price")).get(0).getText().replace("$",""));}
    public void openCart(){driver.findElement(By.className("shopping_cart_link")).click();}
}
