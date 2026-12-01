
package com.racana.testscript;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

public class uploadFile {

    private WebDriver driver;
    private WebDriverWait wait;
    private Path uploadFile;

    private final String url = "https://the-internet.herokuapp.com";

    @BeforeMethod
    public void setUp() {

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1440,1000");

        driver = new ChromeDriver(options);

        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {

        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            if (uploadFile != null) {
                Files.deleteIfExists(uploadFile);
            }
        }
    }

    // Test Case 1 - Smoke
    @Test(groups = {"smoke"})
    public void test01_javascriptAlertsPageLoads() {

        driver.get(url + "/javascript_alerts");

        Assert.assertTrue(
                driver.findElement(By.tagName("h3"))
                        .getText().contains("JavaScript Alerts"));
    }

    // Test Case 2 - Smoke
    @Test(groups = {"smoke"})
    public void test02_javascriptAlertCanBeAccepted() {

        driver.get(url + "/javascript_alerts");

        driver.findElement(By.xpath(
                "//button[normalize-space()='Click for JS Alert']"))
                .click();

        Alert alert = wait.until(
                ExpectedConditions.alertIsPresent());

        Assert.assertEquals(alert.getText(), "I am a JS Alert");

        alert.accept();

        Assert.assertEquals(
                driver.findElement(By.id("result")).getText(),
                "You successfully clicked an alert");
    }

    // Test Case 3 - Smoke
    @Test(groups = {"smoke"})
    public void test03_dynamicLoadingPageCompletes() {

        driver.get(url + "/dynamic_loading/1");

        driver.findElement(By.cssSelector("#start button")).click();

        String text = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("#finish h4")))
                .getText();

        Assert.assertEquals(text, "Hello World!");
    }

    // Test Case 4
    @Test
    public void test04_removeCheckbox() {

        driver.get(url + "/dynamic_controls");

        Assert.assertTrue(
                driver.findElement(By.cssSelector("#checkbox input"))
                        .isDisplayed());

        driver.findElement(By.xpath(
                "//button[normalize-space()='Remove']")).click();

        wait.until(ExpectedConditions.textToBe(
                By.id("message"), "It's gone!"));

        Assert.assertEquals(
                driver.findElements(
                        By.cssSelector("#checkbox input")).size(), 0);
    }

    // Test Case 5
    @Test
    public void test05_addCheckbox() {

        driver.get(url + "/dynamic_controls");

        driver.findElement(By.xpath(
                "//button[normalize-space()='Remove']")).click();

        wait.until(ExpectedConditions.textToBe(
                By.id("message"), "It's gone!"));

        driver.findElement(By.xpath(
                "//button[normalize-space()='Add']")).click();

        WebElement checkbox = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("#checkbox input")));

        Assert.assertTrue(checkbox.isDisplayed());
    }

    // Test Case 6
    @Test
    public void test06_fileUploadWorks() throws Exception {

        uploadFile = Files.createTempFile(
                "selenium-testng-", ".txt");

        Files.write(
                uploadFile,
                "Selenium TestNG upload check"
                        .getBytes(StandardCharsets.UTF_8));

        driver.get(url + "/upload");

        driver.findElement(By.id("file-upload"))
                .sendKeys(uploadFile.toAbsolutePath().toString());

        driver.findElement(By.id("file-submit")).click();

        String uploadedName = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("uploaded-files")))
                .getText().trim();

        Assert.assertEquals(
                uploadedName,
                uploadFile.getFileName().toString());
    }

    // Test Case 7
    @Test
    public void test07_statusCode200PageLoads() {

        driver.get(url + "/status_codes/200");

        Assert.assertTrue(
                driver.findElement(By.tagName("h3"))
                        .getText().contains("Status Codes"));

        Assert.assertTrue(
                driver.findElement(By.tagName("p"))
                        .getText().contains("200"));
    }

    // Test Case 8
    @Test
    public void test08_redirectLinkWorks() {

        driver.get(url + "/redirector");

        driver.findElement(By.id("redirect")).click();

        wait.until(ExpectedConditions.urlContains("/status_codes"));

        Assert.assertTrue(
                driver.getCurrentUrl().contains("/status_codes"));
    }

    // Test Case 9
    @Test
    public void test09_keyPressDisplaysEnteredKey() {

        driver.get(url + "/key_presses");

        driver.findElement(By.id("target")).sendKeys("A");

        Assert.assertTrue(
                driver.findElement(By.id("result"))
                        .getText().contains("A"));
    }

    // Test Case 10
    @Test
    public void test10_hoversRevealUserDetails() {

        driver.get(url + "/hovers");

        List<WebElement> figures = driver.findElements(
                By.cssSelector(".figure"));

        Assert.assertEquals(figures.size(), 3);

        Actions actions = new Actions(driver);

        actions.moveToElement(figures.get(0)).perform();

        WebElement caption = wait.until(
                ExpectedConditions.visibilityOf(
                        figures.get(0).findElement(
                                By.cssSelector(".figcaption"))));

        Assert.assertTrue(caption.isDisplayed());
    }
}
