package com.automation.growcrm.pages;

import com.automation.growcrm.config.TestConfig;
import com.automation.growcrm.utils.WebDriverUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UsersPage {
    
    private static final Logger logger = LoggerFactory.getLogger(UsersPage.class);
    private final WebDriver driver;
    
    private static final By ADD_USER_BUTTON = By.xpath("//button[contains(@data-modal-title, 'Create A New User') or contains(@class, 'btn-add-circle')]");
    private static final By MODAL_DIALOG = By.id("commonModal");
    
    private static final By COMPANY_SELECT2_TRIGGER = By.xpath("//span[contains(@class, 'select2-selection') and contains(@class, 'js-select2-basic-search-modal')]");
    private static final By COMPANY_SELECT2_SEARCH = By.xpath("//input[@class='select2-search__field' and @type='search']");
    private static final By SELECT2_CONTAINER = By.xpath("//span[contains(@class, 'select2-container--bootstrap') and contains(@class, 'select2-container--open')]");
    
    private static final By FIRST_NAME_FIELD = By.xpath("//input[@name='first_name' or @id='first_name']");
    private static final By LAST_NAME_FIELD = By.xpath("//input[@name='last_name' or @id='last_name']");
    private static final By USER_EMAIL_FIELD = By.xpath("//input[@name='email' or @id='email']");
    private static final By SAVE_USER_BUTTON = By.xpath("//button[@type='submit' or @id='commonModalSubmitButton' or contains(@class, 'btn-primary') or contains(@class, 'commonModalSubmitButton') or contains(text(), 'Save') or contains(text(), 'Create') or contains(text(), 'Submit')]");
    private static final By SEARCH_USER_FIELD = By.xpath("//input[@placeholder='Search' or @name='search_query']");
    
    public UsersPage(WebDriver driver) {
        this.driver = driver;
    }
    
    public void navigateToUsersPage() {
        driver.get(TestConfig.USERS_URL);
        WebDriverUtils.waitForPageToLoad(driver, 10);
        logger.info("Navigated to users page: {}", TestConfig.USERS_URL);
    }
    
    public void clickAddUserButton() {
        logger.info("Clicking Add User button to open modal...");
        WebDriverUtils.clickElement(driver, ADD_USER_BUTTON);
        
        WebDriverUtils.waitForElementToBeVisible(driver, MODAL_DIALOG, 10);
        logger.info("User creation modal opened successfully");
    }
    
    public void enterCompanyName(String companyName) {
        logger.info("Selecting company '{}' from Select2 dropdown", companyName);
        
        try {
            WebDriverUtils.waitForElementToBeClickable(driver, COMPANY_SELECT2_TRIGGER, 10);
            
            WebDriverUtils.clickElement(driver, COMPANY_SELECT2_TRIGGER);
            logger.info("Clicked Select2 dropdown trigger");
            
            WebDriverUtils.waitForElementToBeVisible(driver, SELECT2_CONTAINER, 20);
            Thread.sleep(3000);
            
            org.openqa.selenium.WebElement searchField = null;
            
            try {
                WebDriverUtils.waitForElementToBeVisible(driver, COMPANY_SELECT2_SEARCH, 15);
                searchField = driver.findElement(COMPANY_SELECT2_SEARCH);
                logger.info("Found search field using original locator");
            } catch (Exception e) {
                logger.warn("Original search field locator failed: {}", e.getMessage());
            }
            
            if (searchField == null) {
                try {
                    By alternativeSearchLocator = By.xpath("//input[@class='select2-search__field']");
                    WebDriverUtils.waitForElementToBeVisible(driver, alternativeSearchLocator, 5);
                    searchField = driver.findElement(alternativeSearchLocator);
                    logger.info("Found search field using alternative locator");
                } catch (Exception e) {
                    logger.warn("Alternative search field locator failed: {}", e.getMessage());
                }
            }
            
            if (searchField == null) {
                try {
                    By cssSearchLocator = By.cssSelector(".select2-search__field");
                    WebDriverUtils.waitForElementToBeVisible(driver, cssSearchLocator, 5);
                    searchField = driver.findElement(cssSearchLocator);
                    logger.info("Found search field using CSS selector");
                } catch (Exception e) {
                    logger.warn("CSS search field locator failed: {}", e.getMessage());
                }
            }
            
            if (searchField == null) {
                try {
                    By anyInputLocator = By.xpath("//span[contains(@class, 'select2-container--open')]//input[@type='text' or @type='search']");
                    WebDriverUtils.waitForElementToBeVisible(driver, anyInputLocator, 5);
                    searchField = driver.findElement(anyInputLocator);
                    logger.info("Found search field using generic input locator");
                } catch (Exception e) {
                    logger.warn("Generic input locator failed: {}", e.getMessage());
                }
            }
            
            if (searchField == null) {
                throw new RuntimeException("Could not find Select2 search field with any locator");
            }
            
            try {
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", searchField);
                Thread.sleep(500);
                
                boolean fieldReady = false;
                
                try {
                    searchField.click();
                    Thread.sleep(500);
                    searchField.clear();
                    Thread.sleep(300);
                    fieldReady = true;
                    logger.info("Search field focused with direct click");
                } catch (Exception e) {
                    logger.warn("Direct click failed: {}", e.getMessage());
                }
                
                if (!fieldReady) {
                    try {
                        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].focus();", searchField);
                        Thread.sleep(500);
                        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].value = '';", searchField);
                        Thread.sleep(300);
                        fieldReady = true;
                        logger.info("Search field focused with JavaScript");
                    } catch (Exception e) {
                        logger.warn("JavaScript focus failed: {}", e.getMessage());
                    }
                }
                
                if (!fieldReady) {
                    try {
                        Thread.sleep(2000);
                        searchField.click();
                        Thread.sleep(500);
                        searchField.clear();
                        Thread.sleep(300);
                        fieldReady = true;
                        logger.info("Search field focused after longer wait");
                    } catch (Exception e) {
                        logger.warn("Longer wait approach failed: {}", e.getMessage());
                    }
                }
                
                if (!fieldReady) {
                    logger.warn("Could not properly focus search field, continuing anyway");
                }
                
            } catch (Exception e) {
                logger.warn("Could not focus search field: {}", e.getMessage());
            }
            
            boolean inputSuccessful = false;
            try {
                searchField.sendKeys(companyName);
                logger.info("Typed '{}' using direct sendKeys", companyName);
                inputSuccessful = true;
            } catch (Exception e) {
                logger.warn("Direct sendKeys failed: {}", e.getMessage());
            }
            
            if (!inputSuccessful) {
                try {
                    for (char c : companyName.toCharArray()) {
                        searchField.sendKeys(String.valueOf(c));
                        Thread.sleep(50);
                    }
                    logger.info("Typed '{}' character by character", companyName);
                    inputSuccessful = true;
                } catch (Exception e) {
                    logger.warn("Character by character input failed: {}", e.getMessage());
                }
            }
            
            if (!inputSuccessful) {
                try {
                    org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
                    js.executeScript("arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('input')); arguments[0].dispatchEvent(new Event('keyup'));", searchField, companyName);
                    logger.info("Typed '{}' using JavaScript", companyName);
                    inputSuccessful = true;
                } catch (Exception e) {
                    logger.warn("JavaScript input failed: {}", e.getMessage());
                }
            }
            
            if (!inputSuccessful) {
                try {
                    org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
                    js.executeScript("$('.select2-search__field').val('" + companyName + "').trigger('input').trigger('keyup');");
                    logger.info("Typed '{}' using jQuery", companyName);
                    inputSuccessful = true;
                } catch (Exception e) {
                    logger.warn("jQuery input failed: {}", e.getMessage());
                }
            }
            
            if (!inputSuccessful) {
                throw new RuntimeException("Could not input text into search field using any method");
            }
            
            Thread.sleep(3000);
            logger.info("Waiting 3 seconds before pressing Enter...");
            
            searchField.sendKeys(org.openqa.selenium.Keys.ENTER);
            logger.info("Pressed Enter to select company");
            
            Thread.sleep(1000);
            
        } catch (Exception e) {
            logger.error("Failed to select company from Select2 dropdown: {}", e.getMessage());
            throw new RuntimeException("Failed to select company from dropdown: " + e.getMessage());
        }
    }
    
    public void enterFirstName(String firstName) {
        WebDriverUtils.sendKeys(driver, FIRST_NAME_FIELD, firstName);
        logger.info("Entered first name: {}", firstName);
    }
    
    public void enterLastName(String lastName) {
        WebDriverUtils.sendKeys(driver, LAST_NAME_FIELD, lastName);
        logger.info("Entered last name: {}", lastName);
    }
    
    public void enterUserEmail(String email) {
        WebDriverUtils.sendKeys(driver, USER_EMAIL_FIELD, email);
        logger.info("Entered email: {}", email);
    }
    
    public void clickSaveUserButton() {
        logger.info("Clicking Save User button in modal...");
        
        try {
            boolean buttonClicked = false;
            
            try {
                WebDriverUtils.clickElement(driver, SAVE_USER_BUTTON);
                logger.info("Clicked save button using updated locator");
                buttonClicked = true;
            } catch (Exception e) {
                logger.warn("Updated locator failed: {}", e.getMessage());
            }
            
            if (!buttonClicked) {
                try {
                    By specificButton = By.id("commonModalSubmitButton");
                    if (WebDriverUtils.isElementPresent(driver, specificButton)) {
                        WebDriverUtils.clickElement(driver, specificButton);
                        logger.info("Clicked save button using specific ID");
                        buttonClicked = true;
                    }
                } catch (Exception e) {
                    logger.warn("Specific ID approach failed: {}", e.getMessage());
                }
            }
            
            if (!buttonClicked) {
                try {
                    org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
                    js.executeScript("document.getElementById('commonModalSubmitButton').click();");
                    logger.info("Clicked save button using JavaScript");
                    buttonClicked = true;
                } catch (Exception e) {
                    logger.warn("JavaScript approach failed: {}", e.getMessage());
                }
            }
            
            if (!buttonClicked) {
                try {
                    org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
                    js.executeScript("$('#commonModalSubmitButton').click();");
                    logger.info("Clicked save button using jQuery");
                    buttonClicked = true;
                } catch (Exception e) {
                    logger.warn("jQuery approach failed: {}", e.getMessage());
                }
            }
            
            if (!buttonClicked) {
                throw new RuntimeException("Could not click save button using any method");
            }
            
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            WebDriverUtils.waitForSuccessMessage(driver);
            logger.info("User saved successfully, modal closed");
            
        } catch (Exception e) {
            logger.error("Failed to click save button: {}", e.getMessage());
            throw new RuntimeException("Failed to save user: " + e.getMessage());
        }
    }
    
    public void createUser(String firstName, String lastName, String email, String companyName) {
        logger.info("Creating user with email: {} for company: {}", email, companyName);
        
        try {
            navigateToUsersPage();
            clickAddUserButton();
            
            enterFirstName(firstName);
            enterLastName(lastName);
            enterUserEmail(email);
            enterCompanyName(companyName);
            
            clickSaveUserButton();
            WebDriverUtils.waitForPageToLoad(driver, 10);
            
            logger.info("User created successfully");
            
        } catch (Exception e) {
            logger.error("Failed to create user: {}", e.getMessage());
            throw new RuntimeException("Failed to create user: " + e.getMessage());
        }
    }
    
    public boolean verifyUserExists(String userEmail) {
        logger.info("Verifying user exists: {}", userEmail);
        
        if (!driver.getCurrentUrl().contains("/users")) {
            navigateToUsersPage();
        }
        
        logger.info("Skipping search functionality for user verification");
        
        By userRowLocator = By.xpath(String.format("//tr[.//td[contains(text(), '%s')]]", userEmail));
        boolean exists = WebDriverUtils.isElementPresent(driver, userRowLocator);
        
        if (exists) {
            logger.info("User '{}' found in the list", userEmail);
        } else {
            logger.error("User '{}' not found in the list", userEmail);
        }
        
        return exists;
    }
    
    public boolean verifyUserDetails(String userEmail, String expectedFirstName, String expectedLastName, String expectedCompanyName) {
        logger.info("Verifying user details for: {}", userEmail);
        
        if (!verifyUserExists(userEmail)) {
            return false;
        }
        
        By userRowLocator = By.xpath(String.format("//tr[.//td[contains(text(), '%s')]]", userEmail));
        WebDriverUtils.clickElement(driver, userRowLocator);
        WebDriverUtils.waitForPageToLoad(driver, 10);
        
        boolean companyNameMatches = false;
        boolean firstNameMatches = false;
        boolean lastNameMatches = false;
        
        try {
            String pageText = driver.getPageSource();
            companyNameMatches = pageText.contains(expectedCompanyName);
            firstNameMatches = pageText.contains(expectedFirstName);
            lastNameMatches = pageText.contains(expectedLastName);
            
            logger.info("Company name match: {}, First name match: {}, Last name match: {}", 
                       companyNameMatches, firstNameMatches, lastNameMatches);
        } catch (Exception e) {
            logger.error("Error verifying user details", e);
        }
        
        return companyNameMatches && firstNameMatches && lastNameMatches;
    }
}
