package com.mahmodyasser.saucedemo.pages;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
public class LoginPage {
    private final WebDriver driver; private final WebDriverWait wait;
    public LoginPage(WebDriver d){driver=d;wait=new WebDriverWait(d,java.time.Duration.ofSeconds(20));}
    public LoginPage open(){driver.get("https://www.saucedemo.com/");return this;}
    public void login(String u,String p){
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("user-name"))).sendKeys(u);
        driver.findElement(By.id("password")).sendKeys(p);
        driver.findElement(By.id("login-button")).click();
    }
    public String errorText(){return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='error']"))).getText();}
}
