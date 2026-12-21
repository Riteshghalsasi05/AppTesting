package com.dec18.shop;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;
import java.time.Duration;
import java.util.*;

public class MenuTest {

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
        driver.findElement(By.id("login-button")).click();
        wait.until(ExpectedConditions.urlContains("inventory.html"));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    void openMenu() {
        wait.until(ExpectedConditions.elementToBeClickable(By.id("react-burger-menu-btn"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link")));
    }

    @Test
    public void menuShowsFourLinks() {
        openMenu();
        Assert.assertTrue(driver.findElement(By.id("inventory_sidebar_link")).isDisplayed());
        Assert.assertTrue(driver.findElement(By.id("about_sidebar_link")).isDisplayed());
        Assert.assertTrue(driver.findElement(By.id("logout_sidebar_link")).isDisplayed());
        Assert.assertTrue(driver.findElement(By.id("reset_sidebar_link")).isDisplayed());
    }

    @Test
    public void logoutReturnsToLogin() {
        openMenu();
        wait.until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link"))).click();
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("login-button"))).isDisplayed());
    }

    @Test
    public void resetAppStateClearsCart() {
        wait.until(ExpectedConditions.elementToBeClickable(By.id("add-to-cart-sauce-labs-backpack"))).click();
        openMenu();
        wait.until(ExpectedConditions.elementToBeClickable(By.id("reset_sidebar_link"))).click();
        driver.navigate().refresh();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("inventory_list")));
        Assert.assertEquals(driver.findElements(By.className("shopping_cart_badge")).size(), 0);
    }

    @Test
    public void aboutLinkOpensSauceLabs() {
        openMenu();
        wait.until(ExpectedConditions.elementToBeClickable(By.id("about_sidebar_link"))).click();
        wait.until(ExpectedConditions.urlContains("saucelabs.com"));
        Assert.assertTrue(driver.getCurrentUrl().contains("saucelabs.com"));
    }
}