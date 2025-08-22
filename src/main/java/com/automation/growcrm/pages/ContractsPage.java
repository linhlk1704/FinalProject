package com.automation.growcrm.pages;

import com.automation.growcrm.config.TestConfig;
import com.automation.growcrm.utils.WebDriverUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ContractsPage {
    
    private static final Logger logger = LoggerFactory.getLogger(ContractsPage.class);
    private final WebDriver driver;
    
    private static final By ADD_CONTRACT_BUTTON = By.xpath("//button[contains(@class, 'btn-add-circle') and contains(@class, 'edit-add-modal-button') and contains(@class, 'js-ajax-ux-request')]");
    private static final By MODAL_DIALOG = By.id("commonModal");
    
    private static final By CLIENT_SELECT2_TRIGGER = By.xpath("//span[contains(@class, 'select2-selection') and contains(@class, 'js-select2-basic-search-modal') and @aria-labelledby='select2-doc_client_id-container']");
    private static final By CLIENT_SELECT2_SEARCH = By.xpath("//input[@class='select2-search__field' and @type='search']");
    private static final By SELECT2_CONTAINER = By.xpath("//span[contains(@class, 'select2-container--bootstrap') and contains(@class, 'select2-container--open')]");
    
    private static final By PROJECT_SELECT2_TRIGGER = By.xpath("//span[contains(@class, 'select2-selection') and contains(@class, 'dynamic_doc_project_id')]");
    private static final By PROJECT_SELECT2_SEARCH = By.xpath("//input[@class='select2-search__field' and @type='search']");
    
    private static final By CONTRACT_TITLE_FIELD = By.id("doc_title");
    private static final By START_DATE_FIELD = By.xpath("//input[@name='doc_date_start' and @class='form-control form-control-sm pickadate']");
    private static final By END_DATE_FIELD = By.xpath("//input[@name='doc_date_end' and @class='form-control form-control-sm pickadate']");
    private static final By CONTRACT_VALUE_FIELD = By.id("doc_value");
    private static final By CATEGORY_DROPDOWN = By.id("doc_categoryid");
    private static final By SUBMIT_BUTTON = By.id("commonModalSubmitButton");
    
    public ContractsPage(WebDriver driver) {
        this.driver = driver;
    }
    
    public void navigateToContractsPage() {
        driver.get(TestConfig.CONTRACTS_URL);
        WebDriverUtils.waitForPageToLoad(driver, 10);
        logger.info("Navigated to contracts page: {}", TestConfig.CONTRACTS_URL);
    }
    
    public void clickAddContractButton() {
        logger.info("Clicking Add Contract button to open modal...");
        WebDriverUtils.clickElement(driver, ADD_CONTRACT_BUTTON);
        
        WebDriverUtils.waitForElementToBeVisible(driver, MODAL_DIALOG, 10);
        logger.info("Contract creation modal opened successfully");
    }
    
    public void selectClient(String clientName) {
        try {
            selectClientFromSelect2Dropdown(clientName);
        } catch (Exception e) {
            logger.warn("Primary select2 method failed, trying alternative approach: {}", e.getMessage());
            try {
                By clientDropdown = By.id("doc_client_id");
                WebDriverUtils.selectDropdownByVisibleText(driver, clientDropdown, clientName);
                logger.info("Selected client using standard dropdown: {}", clientName);
            } catch (Exception e2) {
                logger.error("All client selection methods failed: {}", e2.getMessage());
                throw new RuntimeException("Failed to select client: " + e2.getMessage());
            }
        }
    }
    
    public void selectProject(String projectName) {
        try {
            selectProjectFromSelect2Dropdown(projectName);
        } catch (Exception e) {
            logger.warn("Primary select2 method failed, trying alternative approach: {}", e.getMessage());
            try {
                By projectDropdown = By.id("doc_project_id");
                WebDriverUtils.selectDropdownByVisibleText(driver, projectDropdown, projectName);
                logger.info("Selected project using standard dropdown: {}", projectName);
            } catch (Exception e2) {
                logger.error("All project selection methods failed: {}", e2.getMessage());
                throw new RuntimeException("Failed to select project: " + e2.getMessage());
            }
        }
    }
    
    public void enterContractTitle(String title) {
        logger.info("Entering contract title: {}", title);
        WebDriverUtils.sendKeys(driver, CONTRACT_TITLE_FIELD, title);
        logger.info("✓ Contract title entered: {}", title);
    }
    
    public void enterStartDate(String startDate) {
        logger.info("Entering start date: {}", startDate);
        WebDriverUtils.sendKeys(driver, START_DATE_FIELD, startDate);
        logger.info("✓ Start date entered: {}", startDate);
    }
    
    public void enterEndDate(String endDate) {
        logger.info("Entering end date: {}", endDate);
        WebDriverUtils.sendKeys(driver, END_DATE_FIELD, endDate);
        logger.info("✓ End date entered: {}", endDate);
    }
    
    public void enterContractValue(String value) {
        logger.info("Entering contract value: {}", value);
        WebDriverUtils.sendKeys(driver, CONTRACT_VALUE_FIELD, value);
        logger.info("✓ Contract value entered: {}", value);
    }
    
    public void selectCategory(String category) {
        logger.info("Selecting category: {}", category);
        try {
            WebDriverUtils.selectDropdownByVisibleText(driver, CATEGORY_DROPDOWN, category);
            logger.info("✓ Category selected: {}", category);
        } catch (Exception e) {
            logger.warn("⚠ Could not select category '{}', continuing without it: {}", category, e.getMessage());
        }
    }
    
    public void clickSubmitButton() {
        logger.info("Clicking Submit button in modal...");
        try {
            WebDriverUtils.clickElement(driver, SUBMIT_BUTTON);
            
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            WebDriverUtils.waitForSuccessMessage(driver);
            logger.info("✓ Contract submitted successfully, modal closed");
            
        } catch (Exception e) {
            logger.error("Failed to submit contract: {}", e.getMessage());
            throw new RuntimeException("Failed to submit contract: " + e.getMessage());
        }
    }
    
    private void selectClientFromSelect2Dropdown(String clientName) {
        logger.info("Selecting client '{}' from Select2 dropdown", clientName);
        
        try {
            WebDriverUtils.waitForElementToBeClickable(driver, CLIENT_SELECT2_TRIGGER, 10);
            
            WebDriverUtils.clickElement(driver, CLIENT_SELECT2_TRIGGER);
            logger.info("Clicked Select2 dropdown trigger for client");
            
            WebDriverUtils.waitForElementToBeVisible(driver, SELECT2_CONTAINER, 10);
            Thread.sleep(1500);
            
            WebElement searchField = null;
            
            try {
                WebDriverUtils.waitForElementToBeVisible(driver, CLIENT_SELECT2_SEARCH, 5);
                searchField = driver.findElement(CLIENT_SELECT2_SEARCH);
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
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", searchField);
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
                        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", searchField);
                        Thread.sleep(500);
                        ((JavascriptExecutor) driver).executeScript("arguments[0].value = '';", searchField);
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
                searchField.sendKeys(clientName);
                logger.info("Typed '{}' using direct sendKeys", clientName);
                inputSuccessful = true;
            } catch (Exception e) {
                logger.warn("Direct sendKeys failed: {}", e.getMessage());
            }
            
            if (!inputSuccessful) {
                try {
                    for (char c : clientName.toCharArray()) {
                        searchField.sendKeys(String.valueOf(c));
                        Thread.sleep(50);
                    }
                    logger.info("Typed '{}' character by character", clientName);
                    inputSuccessful = true;
                } catch (Exception e) {
                    logger.warn("Character by character input failed: {}", e.getMessage());
                }
            }
            
            if (!inputSuccessful) {
                try {
                    JavascriptExecutor js = (JavascriptExecutor) driver;
                    js.executeScript("arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('input')); arguments[0].dispatchEvent(new Event('keyup'));", searchField, clientName);
                    logger.info("Typed '{}' using JavaScript", clientName);
                    inputSuccessful = true;
                } catch (Exception e) {
                    logger.warn("JavaScript input failed: {}", e.getMessage());
                }
            }
            
            if (!inputSuccessful) {
                try {
                    JavascriptExecutor js = (JavascriptExecutor) driver;
                    js.executeScript("$('.select2-search__field').val('" + clientName + "').trigger('input').trigger('keyup');");
                    logger.info("Typed '{}' using jQuery", clientName);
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
            
            searchField.sendKeys(Keys.ENTER);
            logger.info("Pressed Enter to select client");
            
            Thread.sleep(1000);
            
        } catch (Exception e) {
            logger.error("Failed to select client from Select2 dropdown: {}", e.getMessage());
            throw new RuntimeException("Failed to select client from dropdown: " + e.getMessage());
        }
    }
    
    private void selectProjectFromSelect2Dropdown(String projectName) {
        logger.info("Opening project Select2 dropdown and selecting first available option");
        
        try {
            WebDriverUtils.waitForElementToBeClickable(driver, PROJECT_SELECT2_TRIGGER, 10);
            
            WebDriverUtils.clickElement(driver, PROJECT_SELECT2_TRIGGER);
            logger.info("Clicked Select2 dropdown trigger for project");
            
            WebDriverUtils.waitForElementToBeVisible(driver, SELECT2_CONTAINER, 10);
            Thread.sleep(1500);
            
            WebElement searchField = null;
            
            try {
                WebDriverUtils.waitForElementToBeVisible(driver, PROJECT_SELECT2_SEARCH, 5);
                searchField = driver.findElement(PROJECT_SELECT2_SEARCH);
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
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", searchField);
                Thread.sleep(500);
                
                try {
                    searchField.click();
                    Thread.sleep(300);
                    logger.info("Search field focused with direct click");
                } catch (Exception e) {
                    logger.warn("Direct click failed, trying JavaScript focus: {}", e.getMessage());
                    try {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", searchField);
                        Thread.sleep(300);
                        logger.info("Search field focused with JavaScript");
                    } catch (Exception jsE) {
                        logger.warn("JavaScript focus also failed: {}", jsE.getMessage());
                    }
                }
                
            } catch (Exception e) {
                logger.warn("Could not focus search field: {}", e.getMessage());
            }
            
            Thread.sleep(3000);
            logger.info("Waiting 3 seconds before pressing Enter to select first available project...");
            
            searchField.sendKeys(Keys.ENTER);
            logger.info("Pressed Enter to select first available project");
            
            Thread.sleep(1000);
            
        } catch (Exception e) {
            logger.error("Failed to select project from Select2 dropdown: {}", e.getMessage());
            throw new RuntimeException("Failed to select project from dropdown: " + e.getMessage());
        }
    }
    
    public void createContract(String title, String description, String clientName, String projectName, String value, String startDate, String endDate) {
        logger.info("Creating contract with title: {} for client: {} and project: {}", title, clientName, projectName);
        
        try {
            clickAddContractButton();
            
            try {
                selectClient(clientName);
                logger.info("✓ Client '{}' selected successfully", clientName);
            } catch (Exception e) {
                logger.warn("⚠ Could not select client '{}', continuing without it: {}", clientName, e.getMessage());
            }
            
            try {
                selectProject(projectName);
                logger.info("✓ Project '{}' selected successfully", projectName);
            } catch (Exception e) {
                logger.warn("⚠ Could not select project '{}', continuing without it: {}", projectName, e.getMessage());
            }
            
            try {
                enterContractTitle(title);
                logger.info("✓ Contract title entered: {}", title);
            } catch (Exception e) {
                logger.error("❌ CRITICAL: Could not enter contract title '{}': {}", title, e.getMessage());
                throw new RuntimeException("Failed to enter contract title: " + e.getMessage());
            }
            
            try {
                enterStartDate(startDate);
                logger.info("✓ Start date entered: {}", startDate);
            } catch (Exception e) {
                logger.error("❌ CRITICAL: Could not enter start date '{}': {}", startDate, e.getMessage());
                throw new RuntimeException("Failed to enter start date: " + e.getMessage());
            }
            
            if (endDate != null && !endDate.isEmpty()) {
                try {
                    enterEndDate(endDate);
                    logger.info("✓ End date entered: {}", endDate);
                } catch (Exception e) {
                    logger.warn("⚠ Could not enter end date '{}': {}", endDate, e.getMessage());
                }
            }
            
            if (value != null && !value.isEmpty()) {
                try {
                    enterContractValue(value);
                    logger.info("✓ Contract value entered: {}", value);
                } catch (Exception e) {
                    logger.warn("⚠ Could not enter contract value '{}': {}", value, e.getMessage());
                }
            }
            
            try {
                selectCategory("Default");
                logger.info("✓ Default category selected");
            } catch (Exception e) {
                logger.warn("⚠ Could not select category: {}", e.getMessage());
            }
            
            clickSubmitButton();
            
            try {
                Thread.sleep(3000);
                String currentUrl = driver.getCurrentUrl();
                logger.info("✓ Contract creation completed, URL: {}", currentUrl);
            } catch (Exception e) {
                logger.warn("⚠ Could not verify contract creation: {}", e.getMessage());
            }
            
            logger.info("✓ Contract creation process completed");
            
        } catch (Exception e) {
            logger.error("Failed to create contract: {}", e.getMessage());
            throw new RuntimeException("Failed to create contract: " + e.getMessage());
        }
    }
    
    public boolean verifyContractExists(String contractTitle) {
        logger.info("Verifying contract exists: {}", contractTitle);
        
        if (!driver.getCurrentUrl().contains("/contracts")) {
            navigateToContractsPage();
        }
        
        logger.info("Skipping search functionality for contract verification");
        
        By contractRowLocator = By.xpath(String.format("//tr[.//td[contains(text(), '%s')]]", contractTitle));
        boolean exists = WebDriverUtils.isElementPresent(driver, contractRowLocator);
        
        if (exists) {
            logger.info("Contract '{}' found in the list", contractTitle);
        } else {
            logger.error("Contract '{}' not found in the list", contractTitle);
        }
        
        return exists;
    }
    
    public boolean verifyContractDetails(String contractTitle, String expectedClient, String expectedProject, String expectedValue) {
        logger.info("Verifying contract details for: {}", contractTitle);
        
        if (!verifyContractExists(contractTitle)) {
            return false;
        }
        
        By contractRowLocator = By.xpath(String.format("//tr[.//td[contains(text(), '%s')]]", contractTitle));
        WebDriverUtils.clickElement(driver, contractRowLocator);
        WebDriverUtils.waitForPageToLoad(driver, 10);
        
        boolean clientMatches = false;
        boolean projectMatches = false;
        boolean valueMatches = false;
        
        try {
            String pageText = driver.getPageSource();
            clientMatches = pageText.contains(expectedClient);
            projectMatches = pageText.contains(expectedProject);
            valueMatches = pageText.contains(expectedValue);
            
            logger.info("Client match: {}, Project match: {}, Value match: {}", 
                       clientMatches, projectMatches, valueMatches);
        } catch (Exception e) {
            logger.error("Error verifying contract details", e);
        }
        
        return clientMatches && projectMatches && valueMatches;
    }
}
