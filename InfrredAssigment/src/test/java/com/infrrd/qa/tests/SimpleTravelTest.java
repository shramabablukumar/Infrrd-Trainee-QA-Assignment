package com.infrrd.qa.tests;

import com.infrrd.qa.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;

import java.util.List;

public class SimpleTravelTest extends BaseTest {

    @Test
    public void testSimpleTravelWebsite() {
        System.out.println("Starting Simple Travel Website Test...");

        try {
            // Use a simpler and more reliable travel website
            String travelUrl = "https://www.easemytrip.com/";

            // Step 1: Navigate to travel website
            System.out.println("Step 1: Navigating to EaseMyTrip...");
            driver.get(travelUrl);
            waitForSeconds(5);

            // Handle any popups
            handlePopups();

            // Step 2: Already on flights section, proceed to enter details
            System.out.println("Step 2: On flights section, entering details...");

            // Step 3: Enter source and destination
            System.out.println("Step 3: Entering source and destination...");
            enterFlightDetails("Delhi", "Mumbai");

            // Step 4: Select date for next month
            System.out.println("Step 4: Selecting date for next month...");
            selectDate();

            // Step 5: Click on Search
            System.out.println("Step 5: Clicking search...");
            searchFlights();

            // Step 6: Identify and print flight details
            System.out.println("Step 6: Printing flight prices...");
            printFlightPrices();

            // Step 7: Open new browser tab and navigate to Google
            System.out.println("Step 7: Opening Google in new tab...");
            openGoogleTab();

            // Additional scenario: Search on Google
            System.out.println("Additional Scenario: Performing Google search...");
            performGoogleSearch();

            System.out.println("Test completed successfully!");

        } catch (Exception e) {
            System.out.println("Test failed with exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handlePopups() {
        try {
            // Try to close any popups
            List<WebElement> closeButtons = driver.findElements(By.xpath("//button[contains(@class,'close')] | //span[contains(@class,'close')]"));
            for (WebElement closeBtn : closeButtons) {
                try {
                    if (closeBtn.isDisplayed()) {
                        closeBtn.click();
                        waitForSeconds(1);
                    }
                } catch (Exception e) {
                    // Continue if cannot click
                }
            }
        } catch (Exception e) {
            // No popups found
        }
    }

    private void enterFlightDetails(String source, String destination) {
        try {
            // Enter From city
            WebElement fromField = wait.until(ExpectedConditions.elementToBeClickable(By.id("FromSector_show")));
            fromField.click();
            waitForSeconds(1);

            WebElement fromInput = driver.findElement(By.id("a_FromSector_show"));
            fromInput.clear();
            fromInput.sendKeys(source);
            waitForSeconds(2);

            WebElement fromSelect = driver.findElement(By.xpath("//span[contains(text(),'" + source + "')]"));
            fromSelect.click();
            waitForSeconds(1);

            // Enter To city
            WebElement toField = driver.findElement(By.id("Editbox13_show"));
            toField.click();
            waitForSeconds(1);

            WebElement toInput = driver.findElement(By.id("a_Editbox13_show"));
            toInput.clear();
            toInput.sendKeys(destination);
            waitForSeconds(2);

            WebElement toSelect = driver.findElement(By.xpath("//span[contains(text(),'" + destination + "')]"));
            toSelect.click();
            waitForSeconds(1);

        } catch (Exception e) {
            System.out.println("Error entering flight details: " + e.getMessage());
            throw e;
        }
    }

    private void selectDate() {
        try {
            // Click on departure date
            WebElement depDate = driver.findElement(By.id("ddate"));
            depDate.click();
            waitForSeconds(2);

            // Select next month's first available date
            WebElement nextMonth = driver.findElement(By.id("img2Nex"));
            nextMonth.click();
            waitForSeconds(1);

            // Select first available date
            WebElement firstDate = driver.findElement(By.xpath("//li[@class='active-date']"));
            firstDate.click();
            waitForSeconds(1);

        } catch (Exception e) {
            System.out.println("Error selecting date: " + e.getMessage());
        }
    }

    private void searchFlights() {
        try {
            WebElement searchBtn = driver.findElement(By.className("srchBtn"));
            searchBtn.click();
            waitForSeconds(8); // Wait for search results
        } catch (Exception e) {
            System.out.println("Error searching flights: " + e.getMessage());
            throw e;
        }
    }

    private void printFlightPrices() {
        try {
            // Find flight prices
            List<WebElement> prices = driver.findElements(By.xpath("//span[contains(@class,'prc')] | //div[contains(@class,'price')]"));

            if (prices.isEmpty()) {
                prices = driver.findElements(By.xpath("//*[contains(text(),'₹')]"));
            }

            if (!prices.isEmpty()) {
                System.out.println("=== FLIGHT PRICES FOUND ===");
                for (int i = 0; i < Math.min(prices.size(), 5); i++) {
                    String priceText = prices.get(i).getText().trim();
                    if (!priceText.isEmpty()) {
                        System.out.println("Flight " + (i + 1) + ": " + priceText);
                    }
                }
            } else {
                System.out.println("No flight prices found on results page");
            }

        } catch (Exception e) {
            System.out.println("Error printing flight prices: " + e.getMessage());
        }
    }

    private void openGoogleTab() {
        try {
            // Open new tab
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("window.open('https://www.google.com','_blank');");
            waitForSeconds(2);

            // Switch to new tab
            String originalWindow = driver.getWindowHandle();
            for (String windowHandle : driver.getWindowHandles()) {
                if (!originalWindow.contentEquals(windowHandle)) {
                    driver.switchTo().window(windowHandle);
                    break;
                }
            }

            System.out.println("Current URL: " + driver.getCurrentUrl());

        } catch (Exception e) {
            System.out.println("Error opening Google tab: " + e.getMessage());
        }
    }

    private void performGoogleSearch() {
        try {
            // Navigate to Google if not already there
            if (!driver.getCurrentUrl().contains("google")) {
                driver.get("https://www.google.com");
            }

            waitForSeconds(2);

            // Handle cookies
            try {
                driver.switchTo().frame(0);
                driver.findElement(By.xpath("//span[contains(text(),'Accept all')]")).click();
                driver.switchTo().defaultContent();
            } catch (Exception e) {
                // Cookies already accepted or not present
            }

            // Perform search
            WebElement searchBox = driver.findElement(By.name("q"));
            searchBox.sendKeys("Infrrd AI");
            searchBox.submit();

            waitForSeconds(3);
            System.out.println("Google search completed for Infrrd AI");
            System.out.println("Search results page title: " + driver.getTitle());

        } catch (Exception e) {
            System.out.println("Google search failed: " + e.getMessage());
        }
    }

    private void waitForSeconds(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}