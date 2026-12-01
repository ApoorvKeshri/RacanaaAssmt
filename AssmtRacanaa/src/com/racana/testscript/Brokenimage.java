
package com.racana.testscript;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class Brokenimage extends BaseTest {

    // Test Case 1 - Smoke
    // URL: https://the-internet.herokuapp.com/
    @Test(groups = {"smoke"})
    public void test01_homePageLoads() {

        open("/");

        Assert.assertEquals(
                driver.getTitle(),
                "The Internet",
                "Home page title is incorrect"
        );

        Assert.assertTrue(
                driver.findElement(By.tagName("h1"))
                        .getText().contains("Welcome"),
                "Welcome heading not displayed"
        );
    }

    // Test Case 2 - Smoke
    // URL: https://the-internet.herokuapp.com/abtest
    @Test(groups = {"smoke"})
    public void test02_abTestingPageOpens() {

        open("/abtest");

        Assert.assertTrue(
                driver.findElement(By.tagName("h3"))
                        .getText().contains("A/B"),
                "A/B Testing page not loaded"
        );
    }

    // Test Case 3 - Smoke
    // URL: https://the-internet.herokuapp.com/checkboxes
    @Test(groups = {"smoke"})
    public void test03_checkboxesPageLoads() {

        open("/checkboxes");

        List<WebElement> checkboxes = driver.findElements(
                By.cssSelector("input[type='checkbox']")
        );

        Assert.assertEquals(
                checkboxes.size(),
                2,
                "Expected 2 checkboxes"
        );
    }

    // Test Case 4 - Smoke
    // URL: https://the-internet.herokuapp.com/dropdown
    @Test(groups = {"smoke"})
    public void test04_dropdownHasOptions() {

        open("/dropdown");

        Select dropdown = new Select(
                driver.findElement(By.id("dropdown"))
        );

        Assert.assertEquals(
                dropdown.getOptions().size(),
                3,
                "Dropdown options count is incorrect"
        );

        dropdown.selectByVisibleText("Option 1");

        Assert.assertEquals(
                dropdown.getFirstSelectedOption().getText(),
                "Option 1"
        );
    }

    // Test Case 5
    // URL: https://the-internet.herokuapp.com/checkboxes
    @Test
    public void test05_firstCheckboxCanBeSelected() {

        open("/checkboxes");

        WebElement first = driver.findElements(
                By.cssSelector("input[type='checkbox']")
        ).get(0);

        if (!first.isSelected()) {
            first.click();
        }

        Assert.assertTrue(
                first.isSelected(),
                "First checkbox was not selected"
        );
    }

    // Test Case 6
    // URL: https://the-internet.herokuapp.com/checkboxes
    @Test
    public void test06_secondCheckboxCanBeDeselected() {

        open("/checkboxes");

        WebElement second = driver.findElements(
                By.cssSelector("input[type='checkbox']")
        ).get(1);

        if (second.isSelected()) {
            second.click();
        }

        Assert.assertFalse(
                second.isSelected(),
                "Second checkbox was not deselected"
        );
    }

    // Test Case 7
    // URL: https://the-internet.herokuapp.com/inputs
    @Test
    public void test07_textInputAcceptsText() {

        open("/inputs");

        WebElement input = driver.findElement(
                By.tagName("input")
        );

        input.sendKeys("12345");

        Assert.assertEquals(
                input.getAttribute("value"),
                "12345",
                "Input value does not match"
        );
    }

    // Test Case 8
    // URL: https://the-internet.herokuapp.com/login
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
                message.contains("You logged into a secure area!"),
                "Valid login failed"
        );

        Assert.assertTrue(
                driver.getCurrentUrl().contains("/secure"),
                "User was not redirected to secure area"
        );
    }

    // Test Case 9
    // URL: https://the-internet.herokuapp.com/login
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
                message.contains("Your username is invalid!"),
                "Expected invalid username error was not displayed"
        );
    }

    // Test Case 10
    // URL: https://the-internet.herokuapp.com/add_remove_elements/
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

        Assert.assertTrue(
                deleteButton.isDisplayed(),
                "Delete button was not added"
        );

        deleteButton.click();

        wait.until(
                ExpectedConditions.numberOfElementsToBe(
                        By.cssSelector("#elements button.added-manually"),
                        0
                )
        );

        Assert.assertEquals(
                driver.findElements(
                        By.cssSelector("#elements button.added-manually")
                ).size(),
                0,
                "Delete button was not removed"
        );
    }
}
