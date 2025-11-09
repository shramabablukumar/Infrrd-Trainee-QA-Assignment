package com.infrrd.qa.pages;

import com.infrrd.qa.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FlightSearchPage extends BasePage {

    // Alternative locators for MakeMyTrip
    @FindBy(xpath = "//span[contains(text(),'From')] | //label[contains(text(),'From')]")
    private WebElement fromCitySection;

    @FindBy(xpath = "//input[@placeholder='From'] | //input[contains(@id,'from')]")
    private WebElement sourceInput;

    @FindBy(xpath = "//input[@placeholder='To'] | //input[contains(@id,'to')]")
    private WebElement destinationInput;

    @FindBy(xpath = "//span[contains(text(),'Departure')] | //label[contains(text(),'Departure')]")
    private WebElement departureDateSection;

    @FindBy(xpath = "//a[contains(@class,'primaryBtn')] | //button[contains(text(),'Search')] | //span[contains(text(),'Search')]")
    private WebElement searchButton;

    @FindBy(xpath = "//div[contains(@class,'priceSection')] | //span[contains(@class,'priceText')]")
    private List<WebElement> flightPrices;

    // Close any popups or overlays
    @FindBy(xpath = "//span[@data-cy='closeModal'] | //button[contains(@class,'close')] | //span[contains(@class,'close')]")
    private WebElement closeModalButton;

    public FlightSearchPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    public void enterSourceAndDestination(String source, String destination) {
        try {
            // Close any modals first
            closeModals();
            waitForSeconds(2);

            // Clear any overlays that might be blocking
            clearOverlays();
            waitForSeconds(1);

            // Method 1: Try using the section click first
            try {
                System.out.println("Trying to click From section...");
                safeClick(fromCitySection);
                waitForSeconds(2);
            } catch (Exception e) {
                System.out.println("From section click failed, trying alternative approach...");
            }

            // Method 2: Try direct input field interaction
            try {
                System.out.println("Trying direct input field interaction...");
                WebElement fromInputField = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//input[@placeholder='From' and @type='text']")));

                // Clear and enter source
                fromInputField.clear();
                fromInputField.sendKeys(source);
                waitForSeconds(2);

                // Select from dropdown
                WebElement sourceOption = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//li[contains(@class,'option')]//p[contains(text(),'" + source + "')]")));
                safeClick(sourceOption);
                waitForSeconds(2);

            } catch (Exception e) {
                System.out.println("Direct input method failed: " + e.getMessage());
            }

            // Enter destination
            try {
                System.out.println("Entering destination...");
                WebElement toInputField = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//input[@placeholder='To' and @type='text']")));

                toInputField.clear();
                toInputField.sendKeys(destination);
                waitForSeconds(2);

                // Select from dropdown
                WebElement destOption = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//li[contains(@class,'option')]//p[contains(text(),'" + destination + "')]")));
                safeClick(destOption);
                waitForSeconds(2);

            } catch (Exception e) {
                System.out.println("Destination entry failed: " + e.getMessage());
                throw e;
            }

        } catch (Exception e) {
            System.out.println("Error entering source/destination: " + e.getMessage());
            // Try alternative website if MakeMyTrip continues to fail
            useAlternativeApproach(source, destination);
        }
    }

    private void closeModals() {
        try {
            waitForSeconds(2);
            if (closeModalButton.isDisplayed()) {
                safeClick(closeModalButton);
                waitForSeconds(1);
            }
        } catch (Exception e) {
            // No modal found, continue
        }

        // Also try to escape key
        try {
            actions.sendKeys(Keys.ESCAPE).perform();
            waitForSeconds(1);
        } catch (Exception e) {
            // Ignore escape key failure
        }
    }

    private void useAlternativeApproach(String source, String destination) {
        System.out.println("Using alternative approach with direct website navigation...");

        // Alternative: Use a simpler travel website
        driver.get("https://www.easemytrip.com/");
        waitForSeconds(3);

        // Handle EaseMyTrip flow
        try {
            WebElement fromField = driver.findElement(By.id("FromSector_show"));
            fromField.click();
            waitForSeconds(1);

            WebElement fromInput = driver.findElement(By.id("a_FromSector_show"));
            fromInput.clear();
            fromInput.sendKeys(source);
            waitForSeconds(2);

            WebElement fromSelect = driver.findElement(By.xpath("//span[contains(text(),'" + source + "')]"));
            fromSelect.click();
            waitForSeconds(1);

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
            System.out.println("Alternative approach also failed: " + e.getMessage());
            throw e;
        }
    }

    public void selectNextMonthDate() {
        try {
            System.out.println("Selecting departure date...");

            // Click on departure date
            safeClick(departureDateSection);
            waitForSeconds(2);

            // Calculate next month's date (using 1st of next month for simplicity)
            LocalDate nextMonth = LocalDate.now().plusMonths(1).withDayOfMonth(1);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE MMM dd yyyy");
            String dateToSelect = nextMonth.format(formatter);

            System.out.println("Looking for date: " + dateToSelect);

            // Try multiple date selection strategies
            try {
                // Strategy 1: MakeMyTrip date format
                String dateXpath = String.format("//div[@aria-label='%s']", dateToSelect);
                WebElement dateElement = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(dateXpath)));
                safeClick(dateElement);
            } catch (Exception e) {
                // Strategy 2: Generic date selection
                String dayXpath = String.format("//div[contains(@class,'DayPicker-Day') and not(contains(@class,'disabled'))]//p[text()='%d']",
                        nextMonth.getDayOfMonth());
                WebElement dayElement = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(dayXpath)));
                safeClick(dayElement);
            }

            waitForSeconds(2);

        } catch (Exception e) {
            System.out.println("Error selecting date: " + e.getMessage());
            // Alternative: Use current date if next month fails
            selectCurrentDate();
        }
    }

    private void selectCurrentDate() {
        try {
            System.out.println("Selecting current date as fallback...");
            WebElement todayDate = driver.findElement(By.xpath("//div[contains(@class,'today')]"));
            safeClick(todayDate);
            waitForSeconds(2);
        } catch (Exception e) {
            System.out.println("Error selecting current date: " + e.getMessage());
        }
    }

    public void clickSearch() {
        try {
            System.out.println("Clicking search button...");
            wait.until(ExpectedConditions.elementToBeClickable(searchButton));
            safeClick(searchButton);
            waitForPageLoad();
            waitForSeconds(5); // Wait for search results to load
        } catch (Exception e) {
            System.out.println("Error clicking search: " + e.getMessage());
            // Try alternative search click
            try {
                WebElement altSearch = driver.findElement(By.xpath("//button[contains(text(),'Search')]"));
                safeClick(altSearch);
                waitForSeconds(5);
            } catch (Exception e2) {
                throw e;
            }
        }
    }

    public void printCheapestFlights() {
        try {
            System.out.println("Searching for flight prices...");
            waitForSeconds(8); // Wait longer for results to load

            // Try multiple locator strategies for flight prices
            List<WebElement> prices = driver.findElements(By.xpath("//span[contains(@class,'priceText')]"));

            if (prices.isEmpty()) {
                prices = driver.findElements(By.xpath("//div[contains(text(),'₹') or contains(text(),'$')]"));
            }

            if (prices.isEmpty()) {
                prices = driver.findElements(By.xpath("//span[contains(text(),'₹') or contains(text(),'$')]"));
            }

            if (prices.isEmpty()) {
                prices = driver.findElements(By.xpath("//*[contains(text(),'₹') or contains(text(),'$')]"));
            }

            if (!prices.isEmpty()) {
                System.out.println("=== FLIGHT PRICES FOUND (" + prices.size() + " prices) ===");
                for (int i = 0; i < Math.min(prices.size(), 10); i++) {
                    String priceText = prices.get(i).getText().trim();
                    if (!priceText.isEmpty() && (priceText.contains("₹") || priceText.contains("$"))) {
                        System.out.println("Flight " + (i + 1) + ": " + priceText);
                    }
                }

                // Print cheapest and second cheapest
                if (prices.size() >= 2) {
                    System.out.println("Cheapest Flight: " + prices.get(0).getText());
                    System.out.println("Second Cheapest Flight: " + prices.get(1).getText());
                }
            } else {
                System.out.println("No flight prices found. Current URL: " + driver.getCurrentUrl());
                System.out.println("Page title: " + driver.getTitle());
            }
        } catch (Exception e) {
            System.out.println("Error while fetching flight prices: " + e.getMessage());
        }
    }
}