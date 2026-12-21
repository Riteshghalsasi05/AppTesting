package com.dec18.shop;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;
import java.time.Duration;
import java.util.*;

public class CheckoutTest {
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
        loginAndAddItem();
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

    void loginAndAddItem() {
        login("standard_user", "secret_sauce");
        click(By.id("add-to-cart-sauce-labs-backpack"));
        click(By.className("shopping_cart_link"));
        click(By.id("checkout"));
    }

    void fillInfo(String first, String last, String zip) {
        driver.findElement(By.id("first-name")).sendKeys(first);
        driver.findElement(By.id("last-name")).sendKeys(last);
        driver.findElement(By.id("postal-code")).sendKeys(zip);
        click(By.id("continue"));
    }

    @Test
    public void missingFirstName() {
        fillInfo("", "Ghalsasi", "400001");
        Assert.assertEquals(driver.findElement(By.cssSelector("[data-test='error']")).getText(),
                "Error: First Name is required");
    }

    @Test
    public void missingPostalCode() {
        fillInfo("Ritesh", "Ghalsasi", "");
        Assert.assertEquals(driver.findElement(By.cssSelector("[data-test='error']")).getText(),
                "Error: Postal Code is required");
    }

    @Test
    public void overviewShowsCorrectItemTotal() {
        fillInfo("Ritesh", "Ghalsasi", "400001");
        Assert.assertEquals(driver.findElement(By.className("summary_subtotal_label")).getText(), "Item total: $29.99");
    }

    @Test
    public void completeOrder() {
        fillInfo("Ritesh", "Ghalsasi", "400001");
        click(By.id("finish"));
        Assert.assertEquals(driver.findElement(By.className("complete-header")).getText(), "Thank you for your order!");
    }

    // EXPECTED FAILURE #3: wrong expected total on purpose (real total is $32.39)
    @Test
    public void overviewShowsGrandTotal() {
        fillInfo("Ritesh", "Ghalsasi", "400001");
        Assert.assertEquals(driver.findElement(By.className("summary_total_label")).getText(), "Total: $35.00");
    }
}