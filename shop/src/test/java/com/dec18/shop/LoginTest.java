package com.dec18.shop;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;
import java.time.Duration;
import java.util.*;

public class LoginTest {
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

    @Test
    public void validLogin() {
        login("standard_user", "secret_sauce");
        Assert.assertTrue(driver.getCurrentUrl().contains("inventory.html"));
        Assert.assertEquals(driver.findElement(By.className("title")).getText(), "Products");
    }

    @Test
    public void invalidPassword() {
        login("standard_user", "wrong_password");
        String err = driver.findElement(By.cssSelector("[data-test='error']")).getText();
        Assert.assertTrue(err.contains("Username and password do not match"));
    }

    @Test
    public void emptyUsername() {
        login("", "secret_sauce");
        String err = driver.findElement(By.cssSelector("[data-test='error']")).getText();
        Assert.assertEquals(err, "Epic sadface: Username is required");
    }

    @Test
    public void emptyPassword() {
        login("standard_user", "");
        String err = driver.findElement(By.cssSelector("[data-test='error']")).getText();
        Assert.assertEquals(err, "Epic sadface: Password is required");
    }

    // EXPECTED FAILURE #1: wrong expected message on purpose
    @Test
    public void lockedOutUser() {
        login("locked_out_user", "secret_sauce");
        String err = driver.findElement(By.cssSelector("[data-test='error']")).getText();
        Assert.assertEquals(err, "Epic sadface: Your account is suspended");
    }
}