package com.infrrd.qa.pages;

import com.infrrd.qa.base.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class HomePage extends BasePage {

    // More specific locators for MakeMyTrip
    @FindBy(xpath = "//li[@data-cy='menu_Flights']//a")
    private WebElement flightsLink;

    @FindBy(xpath = "//li[@data-cy='roundTrip']")
    private WebElement roundTripRadio;

    @FindBy(xpath = "//span[contains(text(),'From')]")
    private WebElement fromCityLabel;

    @FindBy(xpath = "//button[contains(text(),'ACCEPT')]")
    private WebElement acceptCookiesButton;

    public HomePage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    public void navigateToHomePage(String url) {
        driver.get(url);
        handleCookiesIfPresent();
        waitForPageLoad();
        waitForSeconds(3);
    }

    public void goToFlightsSection() {
        try {
            // Wait for page to load completely
            waitForSeconds(3);

            // Try multiple ways to click flights
            try {
                wait.until(ExpectedConditions.elementToBeClickable(flightsLink)).click();
            } catch (Exception e) {
                // Alternative: Click using JavaScript
                clickUsingJS(flightsLink);
            }

            waitForPageLoad();
            waitForSeconds(3);

            // Wait for flight search form to load
            wait.until(ExpectedConditions.visibilityOf(fromCityLabel));

        } catch (Exception e) {
            System.out.println("Error navigating to flights section: " + e.getMessage());
            throw e;
        }
    }

    private void handleCookiesIfPresent() {
        try {
            waitForSeconds(2);
            if (acceptCookiesButton.isDisplayed()) {
                acceptCookiesButton.click();
                waitForSeconds(1);
            }
        } catch (Exception e) {
            // Cookies banner not present, continue
        }
    }
}