package com.automation.growcrm.utils;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;



public class WebDriverUtils {
    
    private static final Logger logger = LoggerFactory.getLogger(WebDriverUtils.class);
    
    public static void waitForElementToBeVisible(WebDriver driver, By locator, int timeoutSeconds) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, timeoutSeconds);
            wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            logger.error("Element not visible after {} seconds: {}", timeoutSeconds, locator);
            throw e;
        }
    }
    
    public static void waitForElementToBeClickable(WebDriver driver, By locator, int timeoutSeconds) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, timeoutSeconds);
            wait.until(ExpectedConditions.elementToBeClickable(locator));
        } catch (TimeoutException e) {
            logger.error("Element not clickable after {} seconds: {}", timeoutSeconds, locator);
            throw e;
        }
    }
    
    public static void waitForPageToLoad(WebDriver driver, int timeoutSeconds) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, timeoutSeconds);
            wait.until(webDriver -> ((JavascriptExecutor) webDriver)
                    .executeScript("return document.readyState").equals("complete"));
        } catch (TimeoutException e) {
            logger.error("Page did not load completely after {} seconds", timeoutSeconds);
            throw e;
        }
    }
    
    public static void clickElement(WebDriver driver, By locator) {
        try {
            waitForElementToBeClickable(driver, locator, 20);
            WebElement element = driver.findElement(locator);
            element.click();
            logger.info("Clicked element: {}", locator);
        } catch (Exception e) {
            logger.error("Failed to click element: {}", locator, e);
            throw e;
        }
    }
    
    public static void sendKeys(WebDriver driver, By locator, String text) {
        try {
            waitForElementToBeVisible(driver, locator, 20);
            WebElement element = driver.findElement(locator);
            element.clear();
            element.sendKeys(text);
            logger.info("Entered text '{}' in element: {}", text, locator);
        } catch (Exception e) {
            logger.error("Failed to enter text in element: {}", locator, e);
            logger.error("Current URL: {}", driver.getCurrentUrl());
            logger.error("Page title: {}", driver.getTitle());
            throw e;
        }
    }
    
    public static String getText(WebDriver driver, By locator) {
        try {
            waitForElementToBeVisible(driver, locator, 20);
            WebElement element = driver.findElement(locator);
            String text = element.getText();
            logger.info("Got text '{}' from element: {}", text, locator);
            return text;
        } catch (Exception e) {
            logger.error("Failed to get text from element: {}", locator, e);
            throw e;
        }
    }
    
    public static boolean isElementPresent(WebDriver driver, By locator) {
        try {
            driver.findElement(locator);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }
    
    public static void selectDropdownByVisibleText(WebDriver driver, By locator, String visibleText) {
        try {
            waitForElementToBeClickable(driver, locator, 20);
            WebElement element = driver.findElement(locator);
            org.openqa.selenium.support.ui.Select select = new org.openqa.selenium.support.ui.Select(element);
            select.selectByVisibleText(visibleText);
            logger.info("Selected '{}' from dropdown: {}", visibleText, locator);
        } catch (Exception e) {
            logger.error("Failed to select from dropdown: {}", locator, e);
            throw e;
        }
    }
    
    public static void selectDropdownByValue(WebDriver driver, By locator, String value) {
        try {
            waitForElementToBeClickable(driver, locator, 20);
            WebElement element = driver.findElement(locator);
            org.openqa.selenium.support.ui.Select select = new org.openqa.selenium.support.ui.Select(element);
            select.selectByValue(value);
            logger.info("Selected option with value '{}' from dropdown: {}", value, locator);
        } catch (Exception e) {
            logger.error("Failed to select option with value '{}' from dropdown: {}", value, locator, e);
            throw e;
        }
    }
    
    public static void scrollToElement(WebDriver driver, WebElement element) {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
            Thread.sleep(500);
        } catch (Exception e) {
            logger.error("Failed to scroll to element", e);
            throw new RuntimeException(e);
        }
    }
    
    public static void waitForSuccessMessage(WebDriver driver) {
        try {
            By successLocator = By.xpath("//div[contains(@class, 'success') or contains(@class, 'alert-success') or contains(text(), 'successfully')]");
            waitForElementToBeVisible(driver, successLocator, 20);
            logger.info("Success message appeared");
        } catch (TimeoutException e) {
            logger.warn("No success message found, continuing...");
        }
    }
}
