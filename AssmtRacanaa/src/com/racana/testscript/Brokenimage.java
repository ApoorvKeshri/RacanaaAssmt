
package com.racana.testscript;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class Brokenimage {

    private static final String BASE_URL =
            "https://the-internet.herokuapp.com";

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeMethod
    public void setUp() {

        String browser = System.getProperty("browser", "chrome");
        boolean headless = Boolean.parseBoolean(
                System.getProperty("headless", "true"));

        if ("firefox".equalsIgnoreCase(browser)) {

            FirefoxOptions options = new FirefoxOptions();

            if (headless) {
                options.addArguments("-headless");
            }

            driver = new FirefoxDriver(options);

        } else {

            ChromeOptions options = new ChromeOptions();

            if (headless) {
                options.addArguments("--headless=new");
                options.addArguments("--no-sandbox");
                options.addArguments("--disable-dev-shm-usage");
            }

            options.addArguments("--window-size=1440,1000");

            driver = new ChromeDriver(options);
        }

        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }

    private void open(String path) {
        driver.get(BASE_URL + path);
    }

    // Test Case 1 - Smoke
    @Test(groups = {"smoke"})
    public void test01_homePageLoads() {

        open("/");

        Assert.assertEquals(driver.getTitle(), "The Internet");

        Assert.assertTrue(
                driver.findElement(By.tagName("h1"))
                        .getText().contains("Welcome"));
    }

    // Test Case 2 - Smoke
    @Test(groups = {"smoke"})
    public void test02_abTestingPageOpens() {

        open("/abtest");

        Assert.assertTrue(
                driver.findElement(By.tagName("h3"))
                        .getText().contains("A/B"));
    }

    // Test Case 3 - Smoke
    @Test(groups = {"smoke"})
    public void test03_checkboxesPageLoads() {

        open("/checkboxes");

        Assert.assertEquals(
                driver.findElements(
                        By.cssSelector("input[type='checkbox']")
                ).size(), 2);
    }

    // Test Case 4 - Smoke
    @Test(groups = {"smoke"})
    public void test04_dropdownHasOptions() {

        open("/dropdown");

        Select dropdown = new Select(
                driver.findElement(By.id("dropdown")));

        Assert.assertEquals(dropdown.getOptions().size(), 3);

        dropdown.selectByVisibleText("Option 1");

        Assert.assertEquals(
                dropdown.getFirstSelectedOption().getText(),
                "Option 1");
    }

    // Test Case 5
    @Test
    public void test05_firstCheckboxCanBeSelected() {

        open("/checkboxes");

        WebElement first = driver.findElements(
                By.cssSelector("input[type='checkbox']")
        ).get(0);

        if (!first.isSelected()) {
            first.click();
        }

        Assert.assertTrue(first.isSelected());
    }

    // Test Case 6
    @Test
    public void test06_secondCheckboxCanBeDeselected() {

        open("/checkboxes");

        WebElement second = driver.findElements(
                By.cssSelector("input[type='checkbox']")
        ).get(1);

        if (second.isSelected()) {
            second.click();
        }

        Assert.assertFalse(second.isSelected());
    }

    // Test Case 7
    @Test
    public void test07_textInputAcceptsText() {

        open("/inputs");

        WebElement input = driver.findElement(By.tagName("input"));

        input.sendKeys("12345");

        Assert.assertEquals(
                input.getAttribute("value"), "12345");
    }

    // Test Case 8
    @Test
    public void test08_validLoginSucceeds() {

        open("/login");

        driver.findElement(By.id("username"))
                .sendKeys("tomsmith");

        driver.findElement(By.id("password"))
                .sendKeys("SuperSecretPassword!");

        driver.findElement(
                By.cssSelector("button[type='submit']")
        ).click();

        String message = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("flash")
                )
        ).getText();

        Assert.assertTrue(
                message.contains("You logged into a secure area!"));
    }

    // Test Case 9
    @Test
    public void test09_invalidLoginShowsError() {

        open("/login");

        driver.findElement(By.id("username"))
                .sendKeys("wrong-user");

        driver.findElement(By.id("password"))
                .sendKeys("wrong-password");

        driver.findElement(
                By.cssSelector("button[type='submit']")
        ).click();

        String message = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("flash")
                )
        ).getText();

        Assert.assertTrue(
                message.contains("Your username is invalid!"));
    }

    // Test Case 10
    @Test
    public void test10_addAndRemoveElement() {

        open("/add_remove_elements/");

        driver.findElement(
                By.xpath("//button[normalize-space()='Add Element']")
        ).click();

        WebElement deleteButton = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("#elements button.added-manually")
                )
        );

        Assert.assertTrue(deleteButton.isDisplayed());

        deleteButton.click();

        Assert.assertEquals(
                driver.findElements(
                        By.cssSelector("#elements button.added-manually")
                ).size(), 0);
    }
}
