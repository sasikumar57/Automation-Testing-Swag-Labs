package TestNGSession2;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.*;
//import io.github.bonigarcia.wdm.WebDriverManager;
import java.util.List;

public class SwagLabsTestCaseTestNG {
	
	WebDriver driver;

    @BeforeMethod (groups = "swaglabs")
    public void setup() {
//        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("https://www.saucedemo.com/");
    }

    @AfterMethod (groups = "swaglabs")
    public void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // Helper method for login
    public void login(String username, String password) {
        driver.findElement(By.id("user-name")).sendKeys(username);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("login-button")).click();
    }

    // ---------- TEST CASES ----------

    @Test(priority = 1, groups = "swaglabs")
    public void validLogin() {
        login("standard_user", "secret_sauce");
        Assert.assertTrue(driver.getCurrentUrl().contains("inventory"));
    }

    @Test(priority = 2, groups = "swaglabs")
    public void invalidLogin() {
        login("standard_user", "wrongpass");
        String error = driver.findElement(By.cssSelector("h3[data-test='error']")).getText();
        Assert.assertTrue(error.contains("Username and password do not match"));
    }

    @Test(priority = 3, groups = "swaglabs")
    public void lockedOutUser() {
        login("locked_out_user", "secret_sauce");
        String error = driver.findElement(By.cssSelector("h3[data-test='error']")).getText();
        Assert.assertTrue(error.contains("locked out"));
    }

    @Test(priority = 4, groups = "swaglabs")
    public void verifyProductCount() {
        login("standard_user", "secret_sauce");
        List<WebElement> products = driver.findElements(By.className("inventory_item"));
        Assert.assertEquals(products.size(), 6);
    }

    @Test(priority = 5, groups = "swaglabs")
    public void addToCart() {
        login("standard_user", "secret_sauce");
        driver.findElement(By.xpath("//button[text()='Add to cart']")).click();
        String count = driver.findElement(By.className("shopping_cart_badge")).getText();
        Assert.assertEquals(count, "1");
    }

    @Test(priority = 6, groups = "swaglabs")
    public void removeFromCart() {
        login("standard_user", "secret_sauce");
        WebElement btn = driver.findElement(By.xpath("//button[text()='Add to cart']"));
        btn.click();
        btn = driver.findElement(By.xpath("//button[text()='Remove']"));
        btn.click();
        boolean badgePresent = driver.findElements(By.className("shopping_cart_badge")).size() > 0;
        Assert.assertFalse(badgePresent);
    }

    @Test(priority = 7, groups = "swaglabs")
    public void cartNavigation() {
        login("standard_user", "secret_sauce");
        driver.findElement(By.className("shopping_cart_link")).click();
        Assert.assertTrue(driver.getCurrentUrl().contains("cart"));
    }

    @Test(priority = 8, groups = "swaglabs")
    public void productDetails() {
        login("standard_user", "secret_sauce");
        driver.findElement(By.className("inventory_item_name")).click();
        Assert.assertTrue(driver.findElement(By.className("inventory_details_name")).isDisplayed());
    }

    @Test(priority = 9, groups = "swaglabs")
    public void continueShoppingFromCart() {
        login("standard_user", "secret_sauce");
        driver.findElement(By.className("shopping_cart_link")).click();
        driver.findElement(By.id("continue-shopping")).click();
        Assert.assertTrue(driver.getCurrentUrl().contains("inventory"));
    }

    @Test(priority = 10, groups = "swaglabs")
    public void checkoutButton() {
        login("standard_user", "secret_sauce");
        driver.findElement(By.xpath("//button[text()='Add to cart']")).click();
        driver.findElement(By.className("shopping_cart_link")).click();
        driver.findElement(By.id("checkout")).click();
        Assert.assertTrue(driver.getCurrentUrl().contains("checkout-step-one"));
    }

    @Test(priority = 11, groups = "swaglabs")
    public void checkoutWithValidDetails() {
        login("standard_user", "secret_sauce");
        driver.findElement(By.xpath("//button[text()='Add to cart']")).click();
        driver.findElement(By.className("shopping_cart_link")).click();
        driver.findElement(By.id("checkout")).click();
        driver.findElement(By.id("first-name")).sendKeys("John");
        driver.findElement(By.id("last-name")).sendKeys("Doe");
        driver.findElement(By.id("postal-code")).sendKeys("12345");
        driver.findElement(By.id("continue")).click();
        driver.findElement(By.id("finish")).click();
        Assert.assertTrue(driver.getPageSource().contains("Thank you for your order!"));
    }

    @Test(priority = 12, groups = "swaglabs")
    public void checkoutWithoutDetails() {
        login("standard_user", "secret_sauce");
        driver.findElement(By.xpath("//button[text()='Add to cart']")).click();
        driver.findElement(By.className("shopping_cart_link")).click();
        driver.findElement(By.id("checkout")).click();
        driver.findElement(By.id("continue")).click();
        String error = driver.findElement(By.cssSelector("h3[data-test='error']")).getText();
        Assert.assertTrue(error.contains("Error"));
    }

    @Test(priority = 13, groups = "swaglabs")
    public void sortProductsAtoZ() {
        login("standard_user", "secret_sauce");
        driver.findElement(By.className("product_sort_container")).sendKeys("Name (A to Z)");
        Assert.assertTrue(driver.findElement(By.className("inventory_item_name")).isDisplayed());
    }

    @Test(priority = 14, groups = "swaglabs")
    public void sortProductsHighToLow() {
        login("standard_user", "secret_sauce");
        driver.findElement(By.className("product_sort_container")).sendKeys("Price (high to low)");
        Assert.assertTrue(driver.findElement(By.className("inventory_item_price")).isDisplayed());
    }

    @Test(priority = 15, groups = "swaglabs")
    public void logout() {
        login("standard_user", "secret_sauce");
        driver.findElement(By.id("react-burger-menu-btn")).click();
        driver.findElement(By.id("logout_sidebar_link")).click();
        Assert.assertTrue(driver.getCurrentUrl().contains("saucedemo"));
    }

    @Test(priority = 16, groups = "swaglabs")
    public void menuOpens() {
        login("standard_user", "secret_sauce");
        driver.findElement(By.id("react-burger-menu-btn")).click();
        Assert.assertTrue(driver.findElement(By.id("logout_sidebar_link")).isDisplayed());
    }

    @Test(priority = 17, groups = "swaglabs")
    public void aboutLink() {
        login("standard_user", "secret_sauce");
        driver.findElement(By.id("react-burger-menu-btn")).click();
        driver.findElement(By.id("about_sidebar_link")).click();
        Assert.assertTrue(driver.getCurrentUrl().contains("saucelabs"));
    }

    @Test(priority = 18, groups = "swaglabs")
    public void resetAppState() {
        login("standard_user", "secret_sauce");
        driver.findElement(By.xpath("//button[text()='Add to cart']")).click();
        driver.findElement(By.id("react-burger-menu-btn")).click();
        driver.findElement(By.id("reset_sidebar_link")).click();
        driver.navigate().refresh();
        boolean badgePresent = driver.findElements(By.className("shopping_cart_badge")).size() > 0;
        Assert.assertFalse(badgePresent);
    }

    @Test(priority = 19, groups = "swaglabs")
    public void multipleAddToCart() {
        login("standard_user", "secret_sauce");
        List<WebElement> addButtons = driver.findElements(By.xpath("//button[text()='Add to cart']"));
        for (int i = 0; i < 3; i++) {
            addButtons.get(i).click();
        }
        String count = driver.findElement(By.className("shopping_cart_badge")).getText();
        Assert.assertEquals(count, "3");
    }

    @Test(priority = 20, groups = "swaglabs")
    public void backToProductsAfterCheckout() {
        login("standard_user", "secret_sauce");
        driver.findElement(By.xpath("//button[text()='Add to cart']")).click();
        driver.findElement(By.className("shopping_cart_link")).click();
        driver.findElement(By.id("checkout")).click();
        driver.findElement(By.id("first-name")).sendKeys("John");
        driver.findElement(By.id("last-name")).sendKeys("Doe");
        driver.findElement(By.id("postal-code")).sendKeys("12345");
        driver.findElement(By.id("continue")).click();
        driver.findElement(By.id("finish")).click();
        driver.findElement(By.id("back-to-products")).click();
        Assert.assertTrue(driver.getCurrentUrl().contains("inventory"));
    }

}
