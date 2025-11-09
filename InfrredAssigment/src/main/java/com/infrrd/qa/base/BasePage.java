package com.infrrd.qa.base;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected JavascriptExecutor js;
    protected Actions actions;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.js = (JavascriptExecutor) driver;
        this.actions = new Actions(driver);
    }

    protected void clickUsingJS(WebElement element) {
        js.executeScript("arguments[0].click();", element);
    }

    protected void scrollToElement(WebElement element) {
        js.executeScript("arguments[0].scrollIntoView(true);", element);
    }

    public void openNewTab(String url) {
        js.executeScript("window.open('" + url + "','_blank');");
    }

    public void switchToTab(int tabIndex) {
        String[] handles = driver.getWindowHandles().toArray(new String[0]);
        driver.switchTo().window(handles[tabIndex]);
    }

    public void waitForPageLoad() {
        wait.until(webDriver -> js.executeScript("return document.readyState").equals("complete"));
    }

    // Add this method to BasePage so all page classes can use it
    protected void waitForSeconds(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Enhanced click method that tries multiple approaches
    protected void safeClick(WebElement element) {
        try {
            // Try regular click first
            wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(element)).click();
        } catch (Exception e) {
            try {
                // If regular click fails, try JavaScript click
                clickUsingJS(element);
            } catch (Exception e2) {
                // If JavaScript click fails, try Actions click
                actions.moveToElement(element).click().perform();
            }
        }
    }

    // Method to clear any overlays
    protected void clearOverlays() {
        try {
            // Try to close any modals or overlays that might be present
            js.executeScript("document.querySelectorAll('[class*=\"modal\"], [class*=\"overlay\"], [class*=\"popup\"]').forEach(el => el.style.display = 'none');");
        } catch (Exception e) {
            // Ignore if no overlays found
        }
    }
}