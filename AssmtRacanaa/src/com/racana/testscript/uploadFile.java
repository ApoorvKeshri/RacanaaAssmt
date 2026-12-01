
package com.racana.testscript;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class UploadFile extends BaseTest {

    private Path uploadFile;

    // Test Case 1 - Smoke
    @Test(groups = {"smoke"})
    public void test01_javascriptAlertsPageLoads() {

        open("/javascript_alerts");

        Assert.assertTrue(
                driver.findElement(By.tagName("h3"))
                        .getText().contains("JavaScript Alerts"),
                "JavaScript Alerts page not loaded"
        );
    }

    // Test Case 2 - Smoke
    @Test(groups = {"smoke"})
    public void test02_javascriptAlertCanBeAccepted() {

        open("/javascript_alerts");

        driver.findElement(By.xpath(
                "//button[normalize-space()='Click for JS Alert']"
        )).click();

        Alert alert = wait.until(
                ExpectedConditions.alertIsPresent()
        );

        Assert.assertEquals(
                alert.getText(),
                "I am a JS Alert"
        );

        alert.accept();

        Assert.assertEquals(
                driver.findElement(By.id("result")).getText(),
                "You successfully clicked an alert"
        );
    }

    // Test Case 3 - Smoke
    @Test(groups = {"smoke"})
    public void test03_dynamicLoadingPageCompletes() {

        open("/dynamic_loading/1");

        driver.findElement(
                By.cssSelector("#start button")
        ).click();

        String text = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("#finish h4")
                )
        ).getText();

        Assert.assertEquals(
                text,
                "Hello World!"
        );
    }

    // Test Case 4
    @Test
    public void test04_removeCheckbox() {

        open("/dynamic_controls");

        Assert.assertTrue(
                driver.findElement(
                        By.cssSelector("#checkbox input")
                ).isDisplayed()
        );

        driver.findElement(By.xpath(
                "//button[normalize-space()='Remove']"
        )).click();

        wait.until(
                ExpectedConditions.textToBe(
                        By.id("message"),
                        "It's gone!"
                )
        );

        wait.until(
                ExpectedConditions.numberOfElementsToBe(
                        By.cssSelector("#checkbox input"),
                        0
                )
        );

        Assert.assertEquals(
                driver.findElements(
                        By.cssSelector("#checkbox input")
                ).size(),
                0
        );
    }

    // Test Case 5
    @Test
    public void test05_addCheckbox() {

        open("/dynamic_controls");

        driver.findElement(By.xpath(
                "//button[normalize-space()='Remove']"
        )).click();

        wait.until(
                ExpectedConditions.textToBe(
                        By.id("message"),
                        "It's gone!"
                )
        );

        driver.findElement(By.xpath(
                "//button[normalize-space()='Add']"
        )).click();

        WebElement checkbox = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("#checkbox input")
                )
        );

        Assert.assertTrue(
                checkbox.isDisplayed(),
                "Checkbox was not added"
        );
    }

    // Test Case 6
    @Test
    public void test06_fileUploadWorks() throws Exception {

        uploadFile = Files.createTempFile(
                "selenium-testng-", ".txt"
        );

        Files.write(
                uploadFile,
                "Selenium TestNG upload check"
                        .getBytes(StandardCharsets.UTF_8)
        );

        open("/upload");

        driver.findElement(By.id("file-upload"))
                .sendKeys(uploadFile.toAbsolutePath().toString());

        driver.findElement(By.id("file-submit")).click();

        String uploadedName = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("uploaded-files")
                )
        ).getText().trim();

        Assert.assertEquals(
                uploadedName,
                uploadFile.getFileName().toString(),
                "Uploaded file name does not match"
        );

        Files.deleteIfExists(uploadFile);
    }

    // Test Case 7
    @Test
    public void test07_statusCode200PageLoads() {

        open("/status_codes/200");

        Assert.assertTrue(
                driver.findElement(By.tagName("h3"))
                        .getText().contains("Status Codes")
        );

        Assert.assertTrue(
                driver.findElement(By.tagName("p"))
                        .getText().contains("200")
        );
    }

    // Test Case 8
    @Test
    public void test08_redirectLinkWorks() {

        open("/redirector");

        driver.findElement(By.id("redirect")).click();

        wait.until(
                ExpectedConditions.urlContains("/status_codes/200")
        );

        Assert.assertTrue(
                driver.getCurrentUrl().contains("/status_codes/200"),
                "Redirect did not reach status code 200 page"
        );
    }

    // Test Case 9
    @Test
    public void test09_keyPressDisplaysEnteredKey() {

        open("/key_presses");

        driver.findElement(By.id("target"))
                .sendKeys("A");

        Assert.assertTrue(
                driver.findElement(By.id("result"))
                        .getText().contains("A"),
                "Entered key was not displayed"
        );
    }

    // Test Case 10
    @Test
    public void test10_hoversRevealUserDetails() {

        open("/hovers");

        List<WebElement> figures = driver.findElements(
                By.cssSelector(".figure")
        );

        Assert.assertEquals(
                figures.size(),
                3,
                "Expected 3 user figures"
        );

        Actions actions = new Actions(driver);

        actions.moveToElement(figures.get(0)).perform();

        WebElement caption = wait.until(
                ExpectedConditions.visibilityOf(
                        figures.get(0).findElement(
                                By.cssSelector(".figcaption")
                        )
                )
        );

        Assert.assertTrue(
                caption.isDisplayed(),
                "User details were not displayed after hover"
        );
    }
}
