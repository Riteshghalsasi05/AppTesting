package com.dec18.shop;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;
import java.time.Duration;
import java.util.*;

public class CartTest {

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
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get("https://www.saucedemo.com/");
        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        click(By.id("login-button"));
        wait.until(ExpectedConditions.urlContains("inventory.html"));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    void click(By by) {
        wait.ignoring(StaleElementReferenceException.class)
            .until(ExpectedConditions.elementToBeClickable(by)).click();
    }

    void openCart() {
        click(By.className("shopping_cart_link"));
        wait.until(ExpectedConditions.urlContains("cart.html"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("cart_list")));
    }

    @Test
    public void addOneItemShowsBadge() {
        click(By.id("add-to-cart-sauce-labs-backpack"));
        Assert.assertEquals(driver.findElement(By.className("shopping_cart_badge")).getText(), "1");
    }

    @Test
    public void cartContainsAddedItem() {
        click(By.id("add-to-cart-sauce-labs-bike-light"));
        openCart();
        Assert.assertEquals(driver.findElement(By.className("inventory_item_name")).getText(), "Sauce Labs Bike Light");
    }

    @Test
    public void removeItemFromCart() {
        click(By.id("add-to-cart-sauce-labs-backpack"));
        openCart();
        wait.ignoring(StaleElementReferenceException.class).until(d -> {
            d.findElement(By.id("remove-sauce-labs-backpack")).click();
            return true;
        });
        wait.until(ExpectedConditions.numberOfElementsToBe(By.className("cart_item"), 0));
        Assert.assertEquals(driver.findElements(By.className("cart_item")).size(), 0);
    }

    @Test
    public void continueShoppingReturnsToProducts() {
        openCart();
        click(By.id("continue-shopping"));
        wait.until(ExpectedConditions.urlContains("inventory.html"));
        Assert.assertTrue(driver.getCurrentUrl().contains("inventory.html"));
    }

    // EXPECTED FAILURE: 2 items added but badge expected as 3
    @Test
    public void addTwoItemsShowsBadge() {
        click(By.id("add-to-cart-sauce-labs-backpack"));
        click(By.id("add-to-cart-sauce-labs-bike-light"));
        Assert.assertEquals(driver.findElement(By.className("shopping_cart_badge")).getText(), "3");
    }
}