package com.infrrd.qa.tests;

import com.infrrd.qa.base.BaseTest;
import com.infrrd.qa.pages.FlightSearchPage;
import com.infrrd.qa.pages.HomePage;
import org.openqa.selenium.By;
import org.testng.annotations.Test;

public class FlightSearchTest extends BaseTest {

    @Test
    public void testFlightSearchAndCheapestFlights() {
        System.out.println("Starting Flight Search Test...");

        try {
            // Initialize pages
            HomePage homePage = new HomePage(driver);
            FlightSearchPage flightSearchPage = new FlightSearchPage(driver);

            // Step 1: Navigate to travel website
            System.out.println("Step 1: Navigating to MakeMyTrip...");
            homePage.navigateToHomePage("https://www.makemytrip.com/");

            // Step 2: Go to Flights section
            System.out.println("Step 2: Going to Flights section...");
            homePage.goToFlightsSection();

            // Step 3: Enter source and destination
            System.out.println("Step 3: Entering source and destination...");
            flightSearchPage.enterSourceAndDestination("Delhi", "Mumbai");

            // Step 4: Select date for next month
            System.out.println("Step 4: Selecting date for next month...");
            flightSearchPage.selectNextMonthDate();

            // Step 5: Click on Search
            System.out.println("Step 5: Clicking search...");
            flightSearchPage.clickSearch();

            // Step 6: Identify and print flight details
            System.out.println("Step 6: Printing flight prices...");
            flightSearchPage.printCheapestFlights();

            // Step 7: Open new browser tab and navigate to Google
            System.out.println("Step 7: Opening Google in new tab...");
            flightSearchPage.openNewTab("https://www.google.com");
            flightSearchPage.switchToTab(1);
            System.out.println("Current URL: " + driver.getCurrentUrl());

            // Additional scenario: Search on Google
            System.out.println("Additional Scenario: Performing Google search...");
            performGoogleSearch();

            System.out.println("Test completed successfully!");

        } catch (Exception e) {
            System.out.println("Test failed with exception: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    private void performGoogleSearch() {
        try {
            // Navigate to Google
            driver.get("https://www.google.com");
            waitFor(2);

            // Handle cookies if present
            try {
                driver.switchTo().frame(0);
                driver.findElement(By.xpath("//span[contains(text(),'Accept all')]")).click();
                driver.switchTo().defaultContent();
            } catch (Exception e) {
                // Cookies already accepted or not present
            }

            // Perform search
            org.openqa.selenium.By searchBox = org.openqa.selenium.By.name("q");
            driver.findElement(searchBox).sendKeys("Infrrd AI");
            driver.findElement(searchBox).submit();

            waitFor(3);
            System.out.println("Google search completed for Infrrd AI");
            System.out.println("Search results page title: " + driver.getTitle());

        } catch (Exception e) {
            System.out.println("Google search failed: " + e.getMessage());
        }
    }
}