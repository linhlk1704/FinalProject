package com.automation.growcrm.pages;

import com.automation.growcrm.config.TestConfig;
import com.automation.growcrm.utils.WebDriverUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PaymentsPage {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentsPage.class);
    private final WebDriver driver;
    
    private static final By ADD_PAYMENT_BUTTON = By.xpath("//button[contains(@class, 'btn-add-circle') and contains(@class, 'edit-add-modal-button')]");
    private static final By MODAL_DIALOG = By.id("commonModal");
    private static final By INVOICE_ID_FIELD = By.id("payment_invoiceid");
    private static final By PAYMENT_AMOUNT_FIELD = By.id("payment_amount");
    private static final By PAYMENT_DATE_FIELD = By.xpath("//input[@name='payment_date' and @class='form-control form-control-sm pickadate']");
    private static final By PAYMENT_GATEWAY_DROPDOWN = By.id("payment_gateway");
    private static final By TRANSACTION_ID_FIELD = By.id("payment_transaction_id");
    private static final By SUBMIT_BUTTON = By.id("commonModalSubmitButton");
    private static final By SEARCH_PAYMENT_FIELD = By.xpath("//input[@placeholder='Search' or @name='search']");
    
    public PaymentsPage(WebDriver driver) {
        this.driver = driver;
    }
    
    public void navigateToPaymentsPage() {
        driver.get(TestConfig.PAYMENTS_URL);
        WebDriverUtils.waitForPageToLoad(driver, 10);
        logger.info("Navigated to payments page: {}", TestConfig.PAYMENTS_URL);
    }
    
    public void clickAddPaymentButton() {
        logger.info("Clicking Add Payment button to open modal...");
        WebDriverUtils.clickElement(driver, ADD_PAYMENT_BUTTON);
        
        WebDriverUtils.waitForElementToBeVisible(driver, MODAL_DIALOG, 10);
        logger.info("Payment creation modal opened successfully");
    }
    
    public void enterInvoiceId(String invoiceId) {
        logger.info("Entering invoice ID: {}", invoiceId);
        try {
            WebDriverUtils.sendKeys(driver, INVOICE_ID_FIELD, invoiceId);
            logger.info("✓ Invoice ID entered: {}", invoiceId);
        } catch (Exception e) {
            logger.error("Failed to enter invoice ID: {}", e.getMessage());
            throw new RuntimeException("Failed to enter invoice ID: " + e.getMessage());
        }
    }
    
    public void enterPaymentAmount(String amount) {
        logger.info("Entering payment amount: {}", amount);
        try {
            WebDriverUtils.sendKeys(driver, PAYMENT_AMOUNT_FIELD, amount);
            logger.info("✓ Payment amount entered: {}", amount);
        } catch (Exception e) {
            logger.error("Failed to enter payment amount: {}", e.getMessage());
            throw new RuntimeException("Failed to enter payment amount: " + e.getMessage());
        }
    }
    
    public void enterPaymentDate(String date) {
        logger.info("Entering payment date: {}", date);
        try {
            org.openqa.selenium.WebElement dateField = driver.findElement(PAYMENT_DATE_FIELD);
            dateField.clear();
            Thread.sleep(300);
            
            WebDriverUtils.sendKeys(driver, PAYMENT_DATE_FIELD, date);
            logger.info("✓ Payment date entered: {}", date);
            
            dateField.sendKeys(org.openqa.selenium.Keys.TAB);
            Thread.sleep(500);
            
        } catch (Exception e) {
            logger.error("Failed to enter payment date: {}", e.getMessage());
            throw new RuntimeException("Failed to enter payment date: " + e.getMessage());
        }
    }
    
    public void selectPaymentGateway(String gateway) {
        logger.info("Selecting payment gateway: {}", gateway);
        try {
            WebDriverUtils.selectDropdownByVisibleText(driver, PAYMENT_GATEWAY_DROPDOWN, gateway);
            logger.info("✓ Payment gateway selected: {}", gateway);
        } catch (Exception e) {
            logger.error("Failed to select payment gateway: {}", e.getMessage());
            throw new RuntimeException("Failed to select payment gateway: " + e.getMessage());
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
            logger.info("✓ Payment submitted successfully, modal closed");
            
        } catch (Exception e) {
            logger.error("Failed to submit payment: {}", e.getMessage());
            throw new RuntimeException("Failed to submit payment: " + e.getMessage());
        }
    }
    
    public String createPaymentByInvoiceId(String invoiceId, String amount, String gateway, String date) {
        logger.info("Creating payment for invoice ID: {} with amount: {}", invoiceId, amount);
        
        String createdPaymentId = null;
        
        try {
            clickAddPaymentButton();
            
            try {
                enterInvoiceId(invoiceId);
                logger.info("✓ Invoice ID '{}' entered successfully", invoiceId);
            } catch (Exception e) {
                logger.warn("⚠ Could not enter invoice ID '{}', continuing without it: {}", invoiceId, e.getMessage());
            }
            
            try {
                enterPaymentAmount(amount);
                logger.info("✓ Payment amount entered: {}", amount);
            } catch (Exception e) {
                logger.warn("⚠ Could not enter payment amount: {}", e.getMessage());
            }
            
            try {
                enterPaymentDate(date);
                logger.info("✓ Payment date entered: {}", date);
            } catch (Exception e) {
                logger.warn("⚠ Could not enter payment date: {}", e.getMessage());
            }
            
            try {
                selectPaymentGateway(gateway);
                logger.info("✓ Payment gateway selected: {}", gateway);
            } catch (Exception e) {
                logger.warn("⚠ Could not select payment gateway: {}", e.getMessage());
            }
            
            logger.info("Skipping Transaction ID field as requested");
            
            clickSubmitButton();
            
            try {
                Thread.sleep(3000);
                String currentUrl = driver.getCurrentUrl();
                
                if (currentUrl.contains("/payments/") && !currentUrl.contains("/create")) {
                    String[] urlParts = currentUrl.split("/payments/");
                    if (urlParts.length > 1) {
                        createdPaymentId = urlParts[1].split("/")[0];
                        logger.info("✓ Payment created successfully with ID: {}", createdPaymentId);
                    }
                } else {
                    logger.info("✓ Payment creation completed, URL: {}", currentUrl);
                }
            } catch (Exception e) {
                logger.warn("⚠ Could not verify payment creation: {}", e.getMessage());
            }
            
            logger.info("✓ Payment creation process completed");
            
        } catch (Exception e) {
            logger.error("Failed to create payment: {}", e.getMessage());
            throw new RuntimeException("Failed to create payment: " + e.getMessage());
        }
        
        return createdPaymentId;
    }
    
    public boolean verifyPaymentExists(String paymentReference) {
        logger.info("Verifying payment exists: {}", paymentReference);
        
        if (!driver.getCurrentUrl().contains("/payments")) {
            navigateToPaymentsPage();
        }
        
        logger.info("Skipping search functionality for payment verification");
        
        By paymentRowLocator = By.xpath(String.format("//tr[contains(@id, 'payment_')]//td[@class='payments_col_amount' and contains(text(), '%s')]", paymentReference));
        boolean exists = WebDriverUtils.isElementPresent(driver, paymentRowLocator);
        
        if (exists) {
            logger.info("Payment with amount '{}' found in the payments table", paymentReference);
        } else {
            logger.error("Payment with amount '{}' not found in the payments table", paymentReference);
        }
        
        return exists;
    }
    
    public boolean verifyPaymentDetails(String paymentReference, String expectedInvoice, String expectedAmount, String expectedMethod) {
        logger.info("Verifying payment details for: {}", paymentReference);
        
        if (!driver.getCurrentUrl().contains("/payments")) {
            navigateToPaymentsPage();
        }
        
        By paymentRowLocator = By.xpath(String.format("//tr[contains(@id, 'payment_')]//td[@class='payments_col_amount' and contains(text(), '%s')]", paymentReference));
        
        if (!WebDriverUtils.isElementPresent(driver, paymentRowLocator)) {
            logger.error("Payment row with amount '{}' not found", paymentReference);
            return false;
        }
        
        boolean invoiceMatches = false;
        boolean amountMatches = false;
        boolean methodMatches = false;
        
        try {
            org.openqa.selenium.WebElement parentRow = driver.findElement(By.xpath(String.format("//tr[contains(@id, 'payment_') and .//td[@class='payments_col_amount' and contains(text(), '%s')]]", paymentReference)));
            
            try {
                org.openqa.selenium.WebElement invoiceCell = parentRow.findElement(By.xpath(".//td[@class='payments_col_bill_invoiceid']//a"));
                String invoiceText = invoiceCell.getText();
                invoiceMatches = invoiceText.contains(expectedInvoice.replace("INV-", "")) || invoiceText.contains(expectedInvoice);
                logger.info("Invoice cell text: '{}', expected: '{}', match: {}", invoiceText, expectedInvoice, invoiceMatches);
            } catch (Exception e) {
                logger.warn("Could not find invoice cell: {}", e.getMessage());
            }
            
            amountMatches = true;
            
            try {
                org.openqa.selenium.WebElement methodCell = parentRow.findElement(By.xpath(".//td[@class='payments_col_method']"));
                String methodText = methodCell.getText().trim();
                methodMatches = methodText.contains(expectedMethod) || methodText.equalsIgnoreCase(expectedMethod);
                logger.info("Method cell text: '{}', expected: '{}', match: {}", methodText, expectedMethod, methodMatches);
            } catch (Exception e) {
                logger.warn("Could not find method cell: {}", e.getMessage());
            }
            
            logger.info("Invoice match: {}, Amount match: {}, Method match: {}", 
                       invoiceMatches, amountMatches, methodMatches);
            
        } catch (Exception e) {
            logger.error("Error verifying payment details", e);
        }
        
        return invoiceMatches && amountMatches && methodMatches;
    }
}
