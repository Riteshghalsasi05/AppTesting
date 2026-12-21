package com.dec18.shop;


import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;
import java.time.Duration;
import java.util.*;

public class InventoryTest {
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
    public void sixProductsDisplayed() {
        Assert.assertEquals(driver.findElements(By.className("inventory_item")).size(), 6);
    }

    @Test
    public void sortNameZtoA() {
        new Select(driver.findElement(By.cssSelector("[data-test='product-sort-container']"))).selectByValue("za");
        String first = driver.findElements(By.className("inventory_item_name")).get(0).getText();
        Assert.assertEquals(first, "Test.allTheThings() T-Shirt (Red)");
    }

    @Test
    public void sortPriceLowToHigh() {
        new Select(driver.findElement(By.cssSelector("[data-test='product-sort-container']"))).selectByValue("lohi");
        List<Double> prices = new ArrayList<>();
        for (WebElement p : driver.findElements(By.className("inventory_item_price")))
            prices.add(Double.parseDouble(p.getText().replace("$", "")));
        List<Double> sorted = new ArrayList<>(prices);
        Collections.sort(sorted);
        Assert.assertEquals(prices, sorted);
    }

    @Test
    public void sortPriceHighToLow() {
        new Select(driver.findElement(By.cssSelector("[data-test='product-sort-container']"))).selectByValue("hilo");
        String first = driver.findElements(By.className("inventory_item_price")).get(0).getText();
        Assert.assertEquals(first, "$49.99");
    }

    @Test
    public void addButtonChangesToRemove() {
        click(By.id("add-to-cart-sauce-labs-backpack"));
        Assert.assertTrue(driver.findElement(By.id("remove-sauce-labs-backpack")).isDisplayed());
    }
}