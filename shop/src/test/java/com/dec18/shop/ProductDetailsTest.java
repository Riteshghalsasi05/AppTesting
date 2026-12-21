package com.dec18.shop;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;
import java.time.Duration;
import java.util.*;

public class ProductDetailsTest {
    WebDriver driver;
    WebDriverWait wait;

    @BeforeMethod
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get("https://www.saucedemo.com/");
        doLogin();
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    void click(By by) {
        wait.until(ExpectedConditions.elementToBeClickable(by)).click();
    }

    void login(String user, String pass) {
        driver.findElement(By.id("user-name")).sendKeys(user);
        driver.findElement(By.id("password")).sendKeys(pass);
        click(By.id("login-button"));
    }

    void doLogin() {
        login("standard_user", "secret_sauce");
    }

    @Test
    public void openProductShowsDetails() {
        click(By.id("item_4_title_link"));
        Assert.assertEquals(driver.findElement(By.cssSelector("[data-test='inventory-item-name']")).getText(),
                "Sauce Labs Backpack");
        Assert.assertTrue(driver.getCurrentUrl().contains("inventory-item.html"));
    }

    @Test
    public void detailsPageShowsPrice() {
        click(By.id("item_4_title_link"));
        Assert.assertEquals(driver.findElement(By.cssSelector("[data-test='inventory-item-price']")).getText(), "$29.99");
    }

    @Test
    public void backToProductsButton() {
        click(By.id("item_4_title_link"));
        click(By.id("back-to-products"));
        Assert.assertTrue(driver.getCurrentUrl().contains("inventory.html"));
    }

    @Test
    public void addToCartFromDetailsPage() {
        click(By.id("item_4_title_link"));
        click(By.id("add-to-cart"));
        Assert.assertEquals(driver.findElement(By.className("shopping_cart_badge")).getText(), "1");
    }
}