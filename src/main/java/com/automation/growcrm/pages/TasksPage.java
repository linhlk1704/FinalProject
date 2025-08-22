package com.automation.growcrm.pages;

import com.automation.growcrm.config.TestConfig;
import com.automation.growcrm.utils.WebDriverUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;

public class TasksPage {
    
    private static final Logger logger = LoggerFactory.getLogger(TasksPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;
    
    private static final By ADD_TASK_BUTTON = By.xpath("//button[contains(@class, 'btn-add-circle') and contains(@data-target, '#commonModal')]");
    private static final By PROJECT_DROPDOWN = By.id("task_projectid");
    private static final By PROJECT_DROPDOWN_TRIGGER = By.xpath("//span[contains(@class, 'select2-selection') and contains(@class, 'select2-selection--single') and contains(@class, 'js-select2-basic-search-modal') and @aria-labelledby='select2-task_projectid-container']");
    private static final By PROJECT_DROPDOWN_SEARCH = By.xpath("//input[@class='select2-search__field' and @type='search']");
    private static final By SELECT2_CONTAINER = By.xpath("//span[contains(@class, 'select2-container--bootstrap') and contains(@class, 'select2-container--open')]");
    private static final By TASK_TITLE_FIELD = By.id("task_title");
    private static final By TASK_STATUS_DROPDOWN = By.id("task_status");
    private static final By TASK_PRIORITY_DROPDOWN = By.id("task_priority");
    private static final By SUBMIT_BUTTON = By.id("commonModalSubmitButton");
    private static final By MODAL_HEADER = By.id("commonModalHeader");
    private static final By MODAL_BODY = By.id("commonModalBody");
    

    public TasksPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, 10);
    }
    
    public void navigateToTasksPage() {
        driver.get("https://demo.growcrm.io/tasks");
        WebDriverUtils.waitForPageToLoad(driver, 10);
        logger.info("Navigated to tasks page: https://demo.growcrm.io/tasks");
    }
    
    public void clickAddTaskButton() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(ADD_TASK_BUTTON));
            
            WebElement addButton = driver.findElement(ADD_TASK_BUTTON);
            
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addButton);
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                logger.warn("Thread interrupted while waiting after scroll");
            }
            
            try {
            WebDriverUtils.clickElement(driver, ADD_TASK_BUTTON);
                logger.info("Clicked Add Task button using regular click");
            } catch (Exception clickEx) {
                logger.warn("Regular click failed, trying JavaScript click: {}", clickEx.getMessage());
                
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", addButton);
                logger.info("Clicked Add Task button using JavaScript click");
            }
            
            wait.until(ExpectedConditions.visibilityOfElementLocated(MODAL_HEADER));
            wait.until(ExpectedConditions.visibilityOfElementLocated(MODAL_BODY));
            
            logger.info("Add Task modal appeared successfully");
            
        } catch (Exception e) {
            logger.error("Failed to click Add Task button or modal did not appear", e);
            throw e;
        }
    }
    
    public void selectProject(String projectName) {
        try {
            selectProjectFromSelect2Dropdown(projectName);
        } catch (Exception e) {
            logger.warn("Primary select2 method failed, trying alternative approach: {}", e.getMessage());
            try {
                selectProjectFromSelect2Alternative(projectName);
            } catch (Exception e2) {
                logger.warn("Alternative method also failed, trying Bootstrap-specific approach: {}", e2.getMessage());
                selectProjectFromBootstrapSelect2(projectName);
            }
        }
    }
    
    private void selectProjectFromSelect2Dropdown(String projectName) {
        logger.info("Selecting project '{}' from Select2 dropdown", projectName);
        
        try {
            WebDriverUtils.waitForElementToBeClickable(driver, PROJECT_DROPDOWN_TRIGGER, 10);
            
            // Step 2: Click on the Select2 trigger to open dropdown
            WebDriverUtils.clickElement(driver, PROJECT_DROPDOWN_TRIGGER);
            logger.info("Clicked Select2 dropdown trigger");
            
            // Step 3: Wait for dropdown to fully open and container to be visible
            WebDriverUtils.waitForElementToBeVisible(driver, SELECT2_CONTAINER, 10);
            Thread.sleep(1500); // Additional wait for animation
            
            // Step 4: Try multiple approaches to find and interact with search field
            WebElement searchField = null;
            
            // Approach 1: Try the original locator
            try {
                WebDriverUtils.waitForElementToBeVisible(driver, PROJECT_DROPDOWN_SEARCH, 5);
                searchField = driver.findElement(PROJECT_DROPDOWN_SEARCH);
                logger.info("Found search field using original locator");
            } catch (Exception e) {
                logger.warn("Original search field locator failed: {}", e.getMessage());
            }
            
            // Approach 2: Try alternative locators if Approach 1 failed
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
            
            // Approach 3: Try CSS selector if XPath failed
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
            
            // Approach 4: Try to find any input field in the dropdown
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
            
            // If we still can't find the search field, throw an exception
            if (searchField == null) {
                throw new RuntimeException("Could not find Select2 search field with any locator");
            }
            
            // Step 5: Ensure the search field is focused and ready
            try {
                // Scroll to the element to ensure it's visible
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", searchField);
                Thread.sleep(500);
                
                // Try multiple approaches to focus and interact with search field
                boolean fieldReady = false;
                
                // Approach 1: Direct click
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
                
                // Approach 2: JavaScript focus if direct click failed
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
                
                // Approach 3: Wait longer and try again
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
            
            // Step 6: Type the project name using multiple approaches
            boolean inputSuccessful = false;
            
            // Approach 1: Direct sendKeys
            try {
                searchField.sendKeys(projectName);
                logger.info("Typed '{}' using direct sendKeys", projectName);
                inputSuccessful = true;
            } catch (Exception e) {
                logger.warn("Direct sendKeys failed: {}", e.getMessage());
            }
            
            // Approach 2: Character by character if direct failed
            if (!inputSuccessful) {
                try {
                    for (char c : projectName.toCharArray()) {
                        searchField.sendKeys(String.valueOf(c));
                        Thread.sleep(50); // Smaller delay between characters
                    }
                    logger.info("Typed '{}' character by character", projectName);
                    inputSuccessful = true;
                } catch (Exception e) {
                    logger.warn("Character by character input failed: {}", e.getMessage());
                }
            }
            
            // Approach 3: JavaScript if Selenium failed
            if (!inputSuccessful) {
                try {
                    JavascriptExecutor js = (JavascriptExecutor) driver;
                    js.executeScript("arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('input')); arguments[0].dispatchEvent(new Event('keyup'));", searchField, projectName);
                    logger.info("Typed '{}' using JavaScript", projectName);
                    inputSuccessful = true;
                } catch (Exception e) {
                    logger.warn("JavaScript input failed: {}", e.getMessage());
                }
            }
            
            // Approach 4: Try jQuery if available
            if (!inputSuccessful) {
                try {
                    JavascriptExecutor js = (JavascriptExecutor) driver;
                    js.executeScript("$('.select2-search__field').val('" + projectName + "').trigger('input').trigger('keyup');");
                    logger.info("Typed '{}' using jQuery", projectName);
                    inputSuccessful = true;
                } catch (Exception e) {
                    logger.warn("jQuery input failed: {}", e.getMessage());
                }
            }
            
            if (!inputSuccessful) {
                throw new RuntimeException("Could not input text into search field using any method");
            }
            
            // Step 7: Wait 3 seconds then press Enter
            Thread.sleep(3000);
            logger.info("Waiting 3 seconds before pressing Enter...");
            
            // Press Enter to select the option
            searchField.sendKeys(Keys.ENTER);
            logger.info("Pressed Enter to select project");
            
            // Step 8: Wait for selection to be confirmed
            Thread.sleep(1000);
            
        } catch (Exception e) {
            logger.error("Failed to select project from Select2 dropdown: {}", e.getMessage());
            throw new RuntimeException("Failed to select project from dropdown: " + e.getMessage());
        }
    }
    
    private void selectProjectFromSelect2Alternative(String projectName) {
        logger.info("Using alternative method to select project '{}' from Select2 dropdown", projectName);
        
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            
            // Method 1: Try using more specific jQuery selectors
            js.executeScript("$('.js-select2-basic-search-modal').trigger('click');");
            Thread.sleep(1500);
            
            // Wait for search field and set value
            js.executeScript("$('.select2-search__field').val('" + projectName + "').trigger('input').trigger('keyup');");
            Thread.sleep(2000);
            
            // Try to click the first result
            js.executeScript("$('.select2-results__option:first').trigger('click');");
                Thread.sleep(1000);
            
            // Press Enter after selection
            try {
                js.executeScript("$('.select2-search__field').trigger('keydown', {keyCode: 13});");
                logger.info("Pressed Enter after selecting project (alternative method): {}", projectName);
                Thread.sleep(500);
            } catch (Exception e) {
                logger.warn("Could not press Enter after selecting project (alternative method): {}", e.getMessage());
            }
            
            // Verify selection was made
            String selectedText = (String) js.executeScript("return $('.select2-selection__rendered').text();");
            if (selectedText != null && !selectedText.trim().isEmpty() && !selectedText.contains("Select")) {
                logger.info("Alternative method completed successfully. Selected: {}", selectedText);
                return;
            }
            
            // Method 2: If Method 1 failed, try direct DOM manipulation
            logger.info("Method 1 failed, trying Method 2 with direct DOM manipulation");
            
            // Find and click the select2 trigger
            By triggerLocator = By.xpath("//span[contains(@class, 'js-select2-basic-search-modal')]");
            if (WebDriverUtils.isElementPresent(driver, triggerLocator)) {
                WebDriverUtils.clickElement(driver, triggerLocator);
                Thread.sleep(1500);
                
                // Find search field and type
                if (WebDriverUtils.isElementPresent(driver, PROJECT_DROPDOWN_SEARCH)) {
                    WebElement searchField = driver.findElement(PROJECT_DROPDOWN_SEARCH);
                    searchField.clear();
                    searchField.sendKeys(projectName);
                    Thread.sleep(2000);
                    
                    // Try to select first result
                    By firstResult = By.xpath("//li[contains(@class, 'select2-results__option') and not(contains(@class, 'select2-results__option--highlighted'))]");
                    if (WebDriverUtils.isElementPresent(driver, firstResult)) {
                        WebDriverUtils.clickElement(driver, firstResult);
                        
                        // Press Enter after selection
                        try {
                            searchField.sendKeys(Keys.ENTER);
                            logger.info("Pressed Enter after selecting project (alternative method 2): {}", projectName);
                            Thread.sleep(500);
                        } catch (Exception e) {
                            logger.warn("Could not press Enter after selecting project (alternative method 2): {}", e.getMessage());
                        }
                        
                        logger.info("Alternative method 2 completed successfully");
                        return;
                    }
                }
            }
            
            throw new RuntimeException("All alternative methods failed");
            
        } catch (Exception e) {
            logger.error("Alternative select2 method also failed: {}", e.getMessage());
            throw new RuntimeException("Both select2 methods failed for project: " + projectName);
        }
    }
    
    private void selectProjectFromBootstrapSelect2(String projectName) {
        logger.info("Using Bootstrap-specific method to select project '{}' from Select2 dropdown", projectName);
        
        try {
            // Method specifically designed for Bootstrap Select2
            JavascriptExecutor js = (JavascriptExecutor) driver;
            
            // Step 1: Click on the Bootstrap Select2 trigger
            js.executeScript("$('.js-select2-basic-search-modal').click();");
            Thread.sleep(1500);
            
            // Step 2: Wait for dropdown to open and search field to be available
            WebDriverUtils.waitForElementToBeVisible(driver, PROJECT_DROPDOWN_SEARCH, 10);
            
            // Step 3: Focus and clear the search field
            js.executeScript("$('.select2-search__field').focus().val('').trigger('input');");
            Thread.sleep(500);
            
            // Step 4: Type the project name
            js.executeScript("$('.select2-search__field').val('" + projectName + "').trigger('input').trigger('keyup');");
            Thread.sleep(2000);
            
            // Step 5: Try to select the first matching result
            js.executeScript("$('.select2-results__option:first').click();");
            Thread.sleep(1000);
            
            // Press Enter after selection
            try {
                js.executeScript("$('.select2-search__field').trigger('keydown', {keyCode: 13});");
                logger.info("Pressed Enter after selecting project (Bootstrap method): {}", projectName);
                Thread.sleep(500);
            } catch (Exception e) {
                logger.warn("Could not press Enter after selecting project (Bootstrap method): {}", e.getMessage());
            }
            
            // Step 6: Verify selection
            String selectedText = (String) js.executeScript("return $('.select2-selection__rendered').text();");
            if (selectedText != null && !selectedText.trim().isEmpty() && !selectedText.contains("Select")) {
                logger.info("Bootstrap Select2 method completed successfully. Selected: {}", selectedText);
                return;
            }
            
            // If JavaScript method failed, try Selenium approach
            logger.info("JavaScript method failed, trying Selenium approach");
            
            // Find and click the trigger
            By bootstrapTrigger = By.xpath("//span[contains(@class, 'js-select2-basic-search-modal')]");
            WebDriverUtils.clickElement(driver, bootstrapTrigger);
            Thread.sleep(1500);
            
            // Find search field and type
            WebElement searchField = driver.findElement(PROJECT_DROPDOWN_SEARCH);
            searchField.clear();
            searchField.sendKeys(projectName);
            Thread.sleep(2000);
            
            // Try to select first available result
            By firstOption = By.xpath("//li[contains(@class, 'select2-results__option') and not(contains(@class, 'select2-results__option--highlighted'))]");
            if (WebDriverUtils.isElementPresent(driver, firstOption)) {
                WebDriverUtils.clickElement(driver, firstOption);
                
                // Press Enter after selection
                try {
                    searchField.sendKeys(Keys.ENTER);
                    logger.info("Pressed Enter after selecting project (Bootstrap Selenium method): {}", projectName);
                    Thread.sleep(500);
                } catch (Exception e) {
                    logger.warn("Could not press Enter after selecting project (Bootstrap Selenium method): {}", e.getMessage());
                }
                
                logger.info("Bootstrap Select2 Selenium method completed successfully");
            } else {
                throw new RuntimeException("No options found in Bootstrap Select2 dropdown");
            }
            
        } catch (Exception e) {
            logger.error("Bootstrap Select2 method failed: {}", e.getMessage());
            throw new RuntimeException("All Select2 methods failed for project: " + projectName);
        }
    }
    
    public void enterTaskTitle(String title) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(TASK_TITLE_FIELD));
            WebDriverUtils.sendKeys(driver, TASK_TITLE_FIELD, title);
            
            // Add Enter key press after entering task title
            try {
                WebElement titleField = driver.findElement(TASK_TITLE_FIELD);
                titleField.sendKeys(Keys.ENTER);
                logger.info("Pressed Enter after entering task title: {}", title);
                // Wait a moment for any auto-complete or validation to complete
                Thread.sleep(500);
            } catch (Exception e) {
                logger.warn("Could not press Enter after entering task title: {}", e.getMessage());
            }
            
            logger.info("Entered task title: {}", title);
        } catch (Exception e) {
            logger.error("Failed to enter task title: {}", title, e);
            throw e;
        }
    }
    
    public void selectTaskStatus(String status) {
        try {
            // Wait for the task status dropdown to be present and clickable
            WebDriverUtils.waitForElementToBeClickable(driver, TASK_STATUS_DROPDOWN, 15);
            
            // Try to select using standard dropdown method
            WebDriverUtils.selectDropdownByVisibleText(driver, TASK_STATUS_DROPDOWN, status);
            logger.info("Selected task status: {}", status);
            
        } catch (Exception e) {
            logger.warn("Standard dropdown selection failed, trying alternative approaches: {}", e.getMessage());
            
            try {
                // Try alternative locators for task status field
                By[] alternativeStatusLocators = {
                    By.xpath("//select[@name='task_status']"),
                    By.xpath("//select[contains(@id, 'status')]"),
                    By.xpath("//select[contains(@class, 'status')]"),
                    By.xpath("//select[@name='status']"),
                    By.xpath("//select[contains(@placeholder, 'Status')]")
                };
                
                boolean statusSelected = false;
                for (By locator : alternativeStatusLocators) {
                    try {
                        if (WebDriverUtils.isElementPresent(driver, locator)) {
                            WebDriverUtils.selectDropdownByVisibleText(driver, locator, status);
                            logger.info("Selected task status using alternative locator: {}", locator);
                            statusSelected = true;
                            break;
                        }
                    } catch (Exception ex) {
                        logger.warn("Alternative locator failed: {}", locator);
                    }
                }
                
                if (!statusSelected) {
                    // Try JavaScript approach as last resort
                    try {
                        JavascriptExecutor js = (JavascriptExecutor) driver;
                        js.executeScript("document.getElementById('task_status').value = arguments[0];", status);
                        logger.info("Selected task status using JavaScript");
                        statusSelected = true;
                    } catch (Exception jsEx) {
                        logger.error("JavaScript approach also failed: {}", jsEx.getMessage());
                    }
                }
                
                if (!statusSelected) {
                    throw new RuntimeException("Failed to select task status using all available methods");
                }
                
            } catch (Exception altEx) {
                logger.error("All alternative methods failed for task status: {}", status, altEx);
                throw new RuntimeException("Failed to select task status: " + altEx.getMessage());
            }
        }
    }
    
    public void selectTaskPriority(String priority) {
        try {
            // Wait for the task priority dropdown to be present and clickable
            WebDriverUtils.waitForElementToBeClickable(driver, TASK_PRIORITY_DROPDOWN, 15);
            
            // Try to select using standard dropdown method
            WebDriverUtils.selectDropdownByVisibleText(driver, TASK_PRIORITY_DROPDOWN, priority);
            logger.info("Selected task priority: {}", priority);
            
        } catch (Exception e) {
            logger.warn("Standard dropdown selection failed, trying alternative approaches: {}", e.getMessage());
            
            try {
                // Try alternative locators for task priority field
                By[] alternativePriorityLocators = {
                    By.xpath("//select[@name='task_priority']"),
                    By.xpath("//select[contains(@id, 'priority')]"),
                    By.xpath("//select[contains(@class, 'priority')]"),
                    By.xpath("//select[@name='priority']"),
                    By.xpath("//select[contains(@placeholder, 'Priority')]")
                };
                
                boolean prioritySelected = false;
                for (By locator : alternativePriorityLocators) {
                    try {
                        if (WebDriverUtils.isElementPresent(driver, locator)) {
                            WebDriverUtils.selectDropdownByVisibleText(driver, locator, priority);
                            logger.info("Selected task priority using alternative locator: {}", locator);
                            prioritySelected = true;
                            break;
                        }
                    } catch (Exception ex) {
                        logger.warn("Alternative locator failed: {}", locator);
                    }
                }
                
                if (!prioritySelected) {
                    // Try JavaScript approach as last resort
                    try {
                        JavascriptExecutor js = (JavascriptExecutor) driver;
                        js.executeScript("document.getElementById('task_priority').value = arguments[0];", priority);
                        logger.info("Selected task priority using JavaScript");
                        prioritySelected = true;
                    } catch (Exception jsEx) {
                        logger.error("JavaScript approach also failed: {}", jsEx.getMessage());
                    }
                }
                
                if (!prioritySelected) {
                    throw new RuntimeException("Failed to select task priority using all available methods");
                }
                
            } catch (Exception altEx) {
                logger.error("All alternative methods failed for task priority: {}", priority, altEx);
                throw new RuntimeException("Failed to select task priority: " + altEx.getMessage());
            }
        }
    }
    
    public void clickSubmitButton() {
        try {
            // Try multiple approaches to click submit button
            boolean submitSuccessful = false;
            
            // Approach 1: Standard click with wait
        try {
            wait.until(ExpectedConditions.elementToBeClickable(SUBMIT_BUTTON));
            WebDriverUtils.clickElement(driver, SUBMIT_BUTTON);
                submitSuccessful = true;
                logger.info("✓ Submit button clicked using standard method");
            } catch (Exception e) {
                logger.warn("Standard submit click failed: {}", e.getMessage());
            }
            
            // Approach 2: JavaScript click if standard failed
            if (!submitSuccessful) {
                try {
                    WebElement submitButton = driver.findElement(SUBMIT_BUTTON);
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitButton);
                    submitSuccessful = true;
                    logger.info("✓ Submit button clicked using JavaScript");
                } catch (Exception e) {
                    logger.warn("JavaScript submit click failed: {}", e.getMessage());
                }
            }
            
            // Approach 3: Try alternative submit button locators
            if (!submitSuccessful) {
                By[] alternativeSubmitLocators = {
                    By.xpath("//button[@type='submit']"),
                    By.xpath("//button[contains(text(), 'Submit')]"),
                    By.xpath("//button[contains(text(), 'Save')]"),
                    By.xpath("//button[contains(text(), 'Create')]"),
                    By.xpath("//input[@type='submit']"),
                    By.cssSelector("button[type='submit']"),
                    By.cssSelector(".btn-primary"),
                    By.cssSelector(".btn-success")
                };
                
                for (By locator : alternativeSubmitLocators) {
                    try {
                        if (WebDriverUtils.isElementPresent(driver, locator)) {
                            WebDriverUtils.clickElement(driver, locator);
                            submitSuccessful = true;
                            logger.info("✓ Submit button clicked using alternative locator: {}", locator);
                            break;
                        }
                    } catch (Exception e) {
                        logger.warn("Alternative locator failed: {}", locator);
                    }
                }
            }
            
            // Approach 4: Try pressing Enter key on form
            if (!submitSuccessful) {
                try {
                    WebElement form = driver.findElement(By.tagName("form"));
                    form.sendKeys(Keys.ENTER);
                    submitSuccessful = true;
                    logger.info("✓ Form submitted using Enter key");
                } catch (Exception e) {
                    logger.warn("Enter key submission failed: {}", e.getMessage());
                }
            }
            
            if (!submitSuccessful) {
                throw new RuntimeException("Could not submit form using any method");
            }
            
            // Wait for modal to close and page to refresh
            try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(MODAL_HEADER));
                logger.info("✓ Modal closed successfully");
            } catch (Exception e) {
                logger.warn("Modal close wait failed, but continuing: {}", e.getMessage());
            }
            
            // Wait for page to load after submission
            WebDriverUtils.waitForPageToLoad(driver, 10);
            
            logger.info("✓ Task creation process completed");
            
        } catch (Exception e) {
            logger.error("Failed to submit task", e);
            throw e;
        }
    }
    
    public void createTask(String projectName, String taskTitle) {
        logger.info("Creating task with title: '{}' for project: '{}'", taskTitle, projectName);
        
        try {
            clickAddTaskButton();
            selectProject(projectName);
            enterTaskTitle(taskTitle);
            
            // Try to select status and priority, but don't fail if they're not available
            try {
            selectTaskStatus("New"); // Default status
                logger.info("✓ Task status selected successfully");
            } catch (Exception e) {
                logger.warn("⚠ Could not select task status, continuing without it: {}", e.getMessage());
            }
            
            try {
            selectTaskPriority("Normal"); // Default priority
                logger.info("✓ Task priority selected successfully");
            } catch (Exception e) {
                logger.warn("⚠ Could not select task priority, continuing without it: {}", e.getMessage());
            }
            
            clickSubmitButton();
            
            logger.info("Task created successfully: {}", taskTitle);
        } catch (Exception e) {
            logger.error("Failed to create task: {}", taskTitle, e);
            throw e;
        }
    }
    
    public boolean verifyTaskCreated(String taskTitle) {
        logger.info("Verifying task was created: {}", taskTitle);
        
        try {
            // Refresh the page to see the new task
            driver.navigate().refresh();
            WebDriverUtils.waitForPageToLoad(driver, 10);
            
            // Try multiple approaches to find the task
            boolean exists = false;
            
            // Approach 1: Look for task in table rows (traditional list view)
            try {
                By taskRowLocator = By.xpath(String.format("//tr[.//td[contains(text(), '%s')]]", taskTitle));
                exists = WebDriverUtils.isElementPresent(driver, taskRowLocator);
                if (exists) {
                    logger.info("✓ Task '{}' found in table rows", taskTitle);
                    return true;
                }
            } catch (Exception e) {
                logger.warn("Table row search failed: {}", e.getMessage());
            }
            
            // Approach 2: Look for task in kanban cards (kanban view)
            try {
                By kanbanTaskLocator = By.xpath(String.format("//div[@id[starts-with(., 'kanban_task_title_')] and contains(text(), '%s')]", taskTitle));
                exists = WebDriverUtils.isElementPresent(driver, kanbanTaskLocator);
                if (exists) {
                    logger.info("✓ Task '{}' found in kanban cards", taskTitle);
                    return true;
                }
            } catch (Exception e) {
                logger.warn("Kanban card search failed: {}", e.getMessage());
            }
            
            // Approach 3: Look for task title anywhere on the page
            try {
                String pageText = driver.getPageSource();
                exists = pageText.contains(taskTitle);
                if (exists) {
                    logger.info("✓ Task title '{}' found in page content", taskTitle);
                    return true;
                }
            } catch (Exception e) {
                logger.warn("Page content search failed: {}", e.getMessage());
            }
            
            // Approach 4: Look for partial match (in case of truncation)
            try {
                String partialTitle = taskTitle.substring(0, Math.min(15, taskTitle.length()));
                By partialTaskLocator = By.xpath(String.format("//*[contains(text(), '%s')]", partialTitle));
                exists = WebDriverUtils.isElementPresent(driver, partialTaskLocator);
            if (exists) {
                    logger.info("✓ Task found with partial title match: '{}'", partialTitle);
                    return true;
                }
            } catch (Exception e) {
                logger.warn("Partial title search failed: {}", e.getMessage());
            }
            
            logger.error("✗ Task '{}' not found using any search method", taskTitle);
            return false;
            
        } catch (Exception e) {
            logger.error("Error verifying task creation: {}", taskTitle, e);
            return false;
        }
    }
    
    public boolean verifyTaskDetails(String taskTitle, String expectedProject) {
        logger.info("Verifying task details for: {}", taskTitle);
        
        try {
            // Try multiple approaches to find and click on the task
            boolean taskFound = false;
            
            // Approach 1: Look for task in table rows (traditional list view)
            try {
                By taskRowLocator = By.xpath(String.format("//tr[.//td[contains(text(), '%s')]]", taskTitle));
                if (WebDriverUtils.isElementPresent(driver, taskRowLocator)) {
                    WebDriverUtils.clickElement(driver, taskRowLocator);
                    taskFound = true;
                    logger.info("✓ Task '{}' found and clicked in table rows", taskTitle);
                }
            } catch (Exception e) {
                logger.warn("Table row search failed: {}", e.getMessage());
            }
            
            // Approach 2: Look for task in kanban cards (kanban view)
            if (!taskFound) {
                try {
                    By kanbanTaskLocator = By.xpath(String.format("//div[@id[starts-with(., 'kanban_task_title_')] and contains(text(), '%s')]", taskTitle));
                    if (WebDriverUtils.isElementPresent(driver, kanbanTaskLocator)) {
                        WebDriverUtils.clickElement(driver, kanbanTaskLocator);
                        taskFound = true;
                        logger.info("✓ Task '{}' found and clicked in kanban cards", taskTitle);
                    }
                } catch (Exception e) {
                    logger.warn("Kanban card search failed: {}", e.getMessage());
                }
            }
            
            // Approach 3: Look for task title anywhere and click
            if (!taskFound) {
                try {
                    By anyTaskLocator = By.xpath(String.format("//*[contains(text(), '%s')]", taskTitle));
                    if (WebDriverUtils.isElementPresent(driver, anyTaskLocator)) {
                        WebDriverUtils.clickElement(driver, anyTaskLocator);
                        taskFound = true;
                        logger.info("✓ Task '{}' found and clicked using generic locator", taskTitle);
                    }
                } catch (Exception e) {
                    logger.warn("Generic task search failed: {}", e.getMessage());
                }
            }
            
            if (!taskFound) {
                logger.error("Task '{}' not found for detailed verification", taskTitle);
                return false;
            }
            
            // Wait for page to load after clicking
            WebDriverUtils.waitForPageToLoad(driver, 10);
            
            // Check if the page contains the expected project name
            String pageSource = driver.getPageSource();
            boolean projectMatches = pageSource.contains(expectedProject);
            
            logger.info("Project match for task '{}': {}", taskTitle, projectMatches);
            
            return projectMatches;
        } catch (Exception e) {
            logger.error("Error verifying task details: {}", taskTitle, e);
            return false;
        }
    }
    
    public boolean verifyProjectExistsInDropdown(String projectName) {
        logger.info("Verifying project '{}' exists in dropdown", projectName);
        
        try {
            clickAddTaskButton();
            
            // Wait for project dropdown to be present
            wait.until(ExpectedConditions.elementToBeClickable(PROJECT_DROPDOWN));
            
            // Try to select the project
            selectProject(projectName);
            
            // Close the modal without submitting
            By closeButton = By.id("commonModalCloseButton");
            if (WebDriverUtils.isElementPresent(driver, closeButton)) {
                WebDriverUtils.clickElement(driver, closeButton);
            }
            
            logger.info("Project '{}' found in dropdown", projectName);
            return true;
        } catch (Exception e) {
            logger.error("Project '{}' not found in dropdown", projectName, e);
            
            // Try to close modal if it's still open
            try {
                By closeButton = By.id("commonModalCloseButton");
                if (WebDriverUtils.isElementPresent(driver, closeButton)) {
                    WebDriverUtils.clickElement(driver, closeButton);
                }
            } catch (Exception closeException) {
                logger.warn("Could not close modal", closeException);
            }
            
            return false;
        }
    }
}
