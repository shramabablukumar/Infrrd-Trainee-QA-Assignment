package com.infrrd.qa.tests;

import com.infrrd.qa.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class EasyTravelTest extends BaseTest {

    @Test
    public void testTravelWebsiteFlow() {
        System.out.println("Starting Easy Travel Website Test...");

        try {
            // Use a simpler travel website for demo
            String travelUrl = "https://www.booking.com";

            // Step 1: Navigate to travel website
            System.out.println("Step 1: Navigating to Booking.com...");
            driver.get(travelUrl);
            waitFor(3);

            // Handle cookies
            try {
                WebElement acceptCookies = driver.findElement(By.xpath("//button[@id='onetrust-accept-btn-handler']"));
                acceptCookies.click();
                waitFor(1);
            } catch (Exception e) {
                System.out.println("No cookies banner found or already accepted");
            }

            // Step 2: Go to Flights section
            System.out.println("Step 2: Going to Flights section...");
            WebElement flightsTab = driver.findElement(By.xpath("//a[contains(@aria-label,'Flights')]"));
            flightsTab.click();
            waitFor(3);

            // Step 3: Enter source and destination
            System.out.println("Step 3: Entering source and destination...");
            WebElement fromInput = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//input[@placeholder='Where from?']")));
            fromInput.clear();
            fromInput.sendKeys("Delhi");
            waitFor(2);
            fromInput.sendKeys(Keys.ENTER);

            WebElement toInput = driver.findElement(By.xpath("//input[@placeholder='Where to?']"));
            toInput.clear();
            toInput.sendKeys("Mumbai");
            waitFor(2);
            toInput.sendKeys(Keys.ENTER);

            // Step 4: Select date for next month
            System.out.println("Step 4: Selecting date for next month...");
            selectNextMonthDate();

            // Step 5: Click on Search
            System.out.println("Step 5: Clicking search...");
            WebElement searchButton = driver.findElement(By.xpath("//button[contains(@class,'search-form')]"));
            searchButton.click();
            waitFor(5);

            // Step 6: Identify and print flight details
            System.out.println("Step 6: Printing flight prices...");
            printFlightPrices();

            // Step 7: Open new browser tab and navigate to Google
            System.out.println("Step 7: Opening Google in new tab...");
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("window.open('https://www.google.com','_blank');");

            // Switch to new tab
            String originalWindow = driver.getWindowHandle();
            for (String windowHandle : driver.getWindowHandles()) {
                if (!originalWindow.contentEquals(windowHandle)) {
                    driver.switchTo().window(windowHandle);
                    break;
                }
            }

            System.out.println("Current URL: " + driver.getCurrentUrl());

            // Additional scenario: Search on Google
            System.out.println("Additional Scenario: Performing Google search...");
            performGoogleSearch();

            System.out.println("Test completed successfully!");

        } catch (Exception e) {
            System.out.println("Test failed with exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void selectNextMonthDate() {
        try {
            // Click on date field
            WebElement dateField = driver.findElement(By.xpath("//div[contains(@class,'date-field')]"));
            dateField.click();
            waitFor(2);

            // Navigate to next month
            WebElement nextMonth = driver.findElement(By.xpath("//button[contains(@aria-label,'Next month')]"));
            nextMonth.click();
            waitFor(1);

            // Select first available date
            WebElement firstDate = driver.findElement(By.xpath("//td[@role='gridcell']//span[not(contains(@class,'disabled'))]"));
            firstDate.click();
            waitFor(1);

        } catch (Exception e) {
            System.out.println("Error selecting date: " + e.getMessage());
        }
    }

    private void printFlightPrices() {
        try {
            waitFor(5);

            // Find flight prices
            List<WebElement> prices = driver.findElements(By.xpath("//span[contains(@class,'price')]"));

            if (!prices.isEmpty()) {
                System.out.println("=== FLIGHT PRICES FOUND ===");
                for (int i = 0; i < Math.min(prices.size(), 5); i++) {
                    String priceText = prices.get(i).getText();
                    if (!priceText.trim().isEmpty()) {
                        System.out.println("Flight " + (i + 1) + ": " + priceText);
                    }
                }
            } else {
                System.out.println("No flight prices found on this page");
            }

        } catch (Exception e) {
            System.out.println("Error printing flight prices: " + e.getMessage());
        }
    }

    private void performGoogleSearch() {
        try {
            // Navigate to Google if not already there
            if (!driver.getCurrentUrl().contains("google")) {
                driver.get("https://www.google.com");
            }

            waitFor(2);

            // Perform search
            WebElement searchBox = driver.findElement(By.name("q"));
            searchBox.sendKeys("Infrrd AI");
            searchBox.submit();

            waitFor(3);
            System.out.println("Google search completed for Infrrd AI");

        } catch (Exception e) {
            System.out.println("Google search failed: " + e.getMessage());
        }
    }
}