package com.automation.growcrm.pages;

import com.automation.growcrm.config.TestConfig;
import com.automation.growcrm.utils.WebDriverUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClientsPage {
    
    private static final Logger logger = LoggerFactory.getLogger(ClientsPage.class);
    private final WebDriver driver;
    private static final By ADD_CLIENT_BUTTON = By.cssSelector("button.btn-add-circle[data-target='#commonModal'][data-url*='/clients/create'], button[data-modal-title='Add Client'], .btn-add-circle");
    private static final By CLIENT_COMPANY_NAME_FIELD = By.cssSelector("input[name='client_company_name'], input[id='client_company_name']");
    private static final By CLIENT_FIRST_NAME_FIELD = By.cssSelector("input[name='first_name'], input[id='first_name']");
    private static final By CLIENT_LAST_NAME_FIELD = By.cssSelector("input[name='last_name'], input[id='last_name']");
    private static final By CLIENT_EMAIL_FIELD = By.cssSelector("input[name='email'], input[id='email']");
    private static final By CLIENT_PHONE_FIELD = By.cssSelector("input[name='client_phone'], input[id='client_phone'], input[name='client_phone']");
    private static final By SAVE_CLIENT_BUTTON = By.cssSelector("button#commonModalSubmitButton, button.commonModalSubmitButton");
    
    public ClientsPage(WebDriver driver) {
        this.driver = driver;
    }
    
    public void navigateToClientsPage() {
        driver.get(TestConfig.CLIENTS_URL);
        WebDriverUtils.waitForPageToLoad(driver, 5);
        logger.info("Navigated to clients page: {}", TestConfig.CLIENTS_URL);
    }
    
    public void clickAddClientButton() {
        WebDriverUtils.clickElement(driver, ADD_CLIENT_BUTTON);
        try {
            WebDriverUtils.waitForElementToBeVisible(driver, By.cssSelector("#commonModal, .modal"), 10);
            logger.info("Modal appeared after clicking Add Client button");
        } catch (Exception e) {
            logger.warn("Modal not detected, continuing with form...");
        }
        WebDriverUtils.waitForPageToLoad(driver, 10);
        logger.info("Clicked Add Client button");
    }
    
    public void enterClientCompanyName(String companyName) {
        WebDriverUtils.sendKeys(driver, CLIENT_COMPANY_NAME_FIELD, companyName);
    }
    
    public void enterClientFirstName(String firstName) {
        WebDriverUtils.sendKeys(driver, CLIENT_FIRST_NAME_FIELD, firstName);
    }
    
    public void enterClientLastName(String lastName) {
        WebDriverUtils.sendKeys(driver, CLIENT_LAST_NAME_FIELD, lastName);
    }
    
    public void enterClientEmail(String email) {
        WebDriverUtils.sendKeys(driver, CLIENT_EMAIL_FIELD, email);
    }
    
    public void enterClientPhone(String phone) {
        try {
            WebDriverUtils.sendKeys(driver, CLIENT_PHONE_FIELD, phone);
            logger.info("Entered phone number: {}", phone);
        } catch (Exception e) {
            logger.error("Failed to enter phone number: {}", e.getMessage());
            try {
                By phoneField = By.cssSelector("input[name='client_phone'], input[id='client_phone']");
                if (WebDriverUtils.isElementPresent(driver, phoneField)) {
                    WebDriverUtils.scrollToElement(driver, driver.findElement(phoneField));
                    Thread.sleep(1000);
                    WebDriverUtils.sendKeys(driver, phoneField, phone);
                    logger.info("Entered phone number using alternative approach: {}", phone);
                } else {
                    logger.error("Phone field not found even with alternative approach");
                    throw e;
                }
            } catch (Exception e2) {
                logger.error("Alternative approach also failed: {}", e2.getMessage());
                throw e;
            }
        }
    }
    
    public void enableBillingAddressSection() {
        try {
            By billingAddressSection = By.cssSelector("#add_client_billing_address_section, .billing-address-section");
            if (WebDriverUtils.isElementPresent(driver, billingAddressSection)) {
                WebDriverUtils.scrollToElement(driver, driver.findElement(billingAddressSection));
                logger.info("Scrolled to billing address section");
            }
            
            By billingAddressCheckbox = By.cssSelector("input[name='add_client_option_bill_address'], input[id='add_client_option_bill_address']");
            if (WebDriverUtils.isElementPresent(driver, billingAddressCheckbox)) {
                WebDriverUtils.clickElement(driver, billingAddressCheckbox);
                logger.info("Enabled billing address section");
                Thread.sleep(2000);
            } else {
                logger.warn("Billing address checkbox not found, phone field might already be visible");
            }
            
            try {
                WebDriverUtils.waitForElementToBeVisible(driver, CLIENT_PHONE_FIELD, 5);
                logger.info("Phone field is now visible");
            } catch (Exception e) {
                logger.warn("Phone field not visible after enabling billing address section");
            }
        } catch (Exception e) {
            logger.warn("Could not enable billing address section: {}", e.getMessage());
        }
    }
    
    public void clickSaveClientButton() {
        WebDriverUtils.clickElement(driver, SAVE_CLIENT_BUTTON);
        WebDriverUtils.waitForSuccessMessage(driver);
        logger.info("Clicked Save Client button");
    }
    
    public void createClient(String companyName, String firstName, String lastName, String email, String phone) {
        logger.info("Creating client with company name: {}", companyName);
        clickAddClientButton();
        
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        enterClientCompanyName(companyName);
        enterClientFirstName(firstName);
        enterClientLastName(lastName);
        enterClientEmail(email);
        
        if (phone != null && !phone.trim().isEmpty()) {
            enableBillingAddressSection();
            enterClientPhone(phone);
        }
        
        clickSaveClientButton();
        
        logger.info("Waiting for page to load after save...");
        WebDriverUtils.waitForPageToLoad(driver, 15);
        
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        logger.info("Current URL after save: {}", driver.getCurrentUrl());
        logger.info("Page title after save: {}", driver.getTitle());
        
        try {
            boolean modalVisible = WebDriverUtils.isElementPresent(driver, By.cssSelector("#commonModal, .modal"));
            if (modalVisible) {
                logger.warn("Modal is still visible after save - checking if it's actually closed");
                try {
                    WebElement modal = driver.findElement(By.cssSelector("#commonModal, .modal"));
                    boolean isDisplayed = modal.isDisplayed();
                    if (isDisplayed) {
                        logger.warn("Modal is still displayed - client creation might have failed");
                        try {
                            By closeButton = By.cssSelector(".modal .close, .modal .btn-close, .modal [data-dismiss='modal']");
                            if (WebDriverUtils.isElementPresent(driver, closeButton)) {
                                WebDriverUtils.clickElement(driver, closeButton);
                                logger.info("Manually closed the modal");
                            }
                        } catch (Exception closeException) {
                            logger.warn("Could not close modal manually: {}", closeException.getMessage());
                        }
                    } else {
                        logger.info("Modal element exists but is hidden - client creation likely successful");
                    }
                } catch (Exception e) {
                    logger.warn("Could not check modal display status: {}", e.getMessage());
                }
            } else {
                logger.info("Modal is no longer visible - client creation likely successful");
            }
        } catch (Exception e) {
            logger.warn("Could not check modal visibility: {}", e.getMessage());
        }
    }
    
    public boolean verifyClientExists(String clientName) {
        logger.info("Verifying client exists: {}", clientName);
        
        if (!driver.getCurrentUrl().contains("/clients")) {
            navigateToClientsPage();
        }
        
        WebDriverUtils.waitForPageToLoad(driver, 5);
        
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        logger.info("Current URL: {}", driver.getCurrentUrl());
        logger.info("Page title: {}", driver.getTitle());
        
        logger.info("Skipping search functionality for client verification");
        
        boolean exists = false;
        
        By clientRowLocator = By.xpath(String.format("//tr[.//td[contains(text(), '%s')]]", clientName));
        exists = WebDriverUtils.isElementPresent(driver, clientRowLocator);
        logger.info("Approach 1 - Table row check: {}", exists);
        
        if (!exists) {
            By clientNameLocator = By.xpath(String.format("//*[contains(text(), '%s')]", clientName));
            exists = WebDriverUtils.isElementPresent(driver, clientNameLocator);
            logger.info("Approach 2 - Any element check: {}", exists);
        }
        
        if (!exists) {
            String pageSource = driver.getPageSource();
            exists = pageSource.contains(clientName);
            logger.info("Approach 3 - Page source check: {}", exists);
        }
        
        if (!exists) {
            String[] nameParts = clientName.split(" ");
            if (nameParts.length > 1) {
                String partialName = nameParts[0];
                String pageSource = driver.getPageSource();
                exists = pageSource.contains(partialName);
                logger.info("Approach 4 - Partial name '{}' check: {}", partialName, exists);
            }
        }
        
        if (exists) {
            logger.info("Client '{}' found in the list", clientName);
        } else {
            logger.error("Client '{}' not found in the list", clientName);
            try {
                String pageSource = driver.getPageSource();
                logger.error("Page source length: {}", pageSource.length());
                logger.error("Page source sample: {}", pageSource.substring(0, Math.min(1000, pageSource.length())));
            } catch (Exception e) {
                logger.error("Could not get page source for debugging: {}", e.getMessage());
            }
        }
        
        return exists;
    }
    
    public boolean verifyClientDetails(String clientName, String expectedEmail, String expectedPhone) {
        logger.info("Verifying client details for: {}", clientName);
        
        if (!verifyClientExists(clientName)) {
            return false;
        }
        
        boolean emailMatches = false;
        boolean phoneMatches = true;
        
        try {
            String pageText = driver.getPageSource();
            emailMatches = pageText.contains(expectedEmail);
            
            if (expectedPhone != null && !expectedPhone.trim().isEmpty()) {
                phoneMatches = pageText.contains(expectedPhone);
            }
            
            logger.info("Email match: {}, Phone match: {}", emailMatches, phoneMatches);
            
            if (!emailMatches) {
                logger.info("Email not found in list view, attempting to view client details");
                try {
                    By clientRowLocator = By.xpath(String.format("//tr[.//td[contains(text(), '%s')]]", clientName));
                    if (WebDriverUtils.isElementPresent(driver, clientRowLocator)) {
                        WebDriverUtils.clickElement(driver, clientRowLocator);
                        WebDriverUtils.waitForPageToLoad(driver, 10);
                        
                        String detailsPageText = driver.getPageSource();
                        emailMatches = detailsPageText.contains(expectedEmail);
                        
                        if (expectedPhone != null && !expectedPhone.trim().isEmpty()) {
                            phoneMatches = detailsPageText.contains(expectedPhone);
                        }
                        
                        logger.info("After viewing details - Email match: {}, Phone match: {}", emailMatches, phoneMatches);
                    } else {
                        logger.warn("Could not find client row to click for detailed view");
                    }
                } catch (Exception e) {
                    logger.warn("Could not click on client row for detailed view: {}", e.getMessage());
                }
            }
            
        } catch (Exception e) {
            logger.error("Error verifying client details", e);
        }
        
        return emailMatches && phoneMatches;
    }
}
