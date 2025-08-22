package com.automation.growcrm.config;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import io.github.bonigarcia.wdm.WebDriverManager;

public class TestConfig {
    
    private static final long TIMESTAMP = System.currentTimeMillis();
    
    public static final String BASE_URL = "https://demo.growcrm.io";
    public static final String LOGIN_URL = BASE_URL + "/login";
    public static final String CLIENTS_URL = BASE_URL + "/clients";
    public static final String USERS_URL = BASE_URL + "/users";
    public static final String PROJECTS_URL = BASE_URL + "/projects";
    public static final String TASKS_URL = BASE_URL + "/tasks";
    public static final String INVOICES_URL = BASE_URL + "/invoices";
    public static final String PAYMENTS_URL = BASE_URL + "/payments";
    public static final String ESTIMATES_URL = BASE_URL + "/estimates";
    public static final String CONTRACTS_URL = BASE_URL + "/contracts";
    
    public static final String USERNAME = "admin@example.com";
    public static final String PASSWORD = "growcrm";
    
    public static final String CLIENT_COMPANY_NAME = "Test Company " + TIMESTAMP;
    public static final String CLIENT_FIRST_NAME = "John";
    public static final String CLIENT_LAST_NAME = "Doe";
    public static final String CLIENT_EMAIL = "testclient" + TIMESTAMP + "@example.com";
    public static final String CLIENT_PHONE = "+1234567890";
    
    public static final String USER_FIRST_NAME = "Test";
    public static final String USER_LAST_NAME = "User";
    public static final String USER_EMAIL = "testuser" + TIMESTAMP + "@example.com";
    public static final String USER_PASSWORD = "TestPassword123!";
    
    public static final String PROJECT_NAME = "Test Project " + TIMESTAMP;
    public static final String PROJECT_DESCRIPTION = "This is a test project for automation testing";
    public static final String PROJECT_START_DATE = "01-01-2024";
    public static final String PROJECT_END_DATE = "12-31-2024";
    
    public static final String TASK_TITLE = "Test Task " + TIMESTAMP;
    public static final String TASK_DESCRIPTION = "This is a test task for automation testing";
    public static final String TASK_DUE_DATE = "06-30-2024";
    
    public static final String INVOICE_TITLE = "Test Invoice " + TIMESTAMP;
    public static final String INVOICE_DESCRIPTION = "Test invoice description";
    public static final String INVOICE_AMOUNT = "1000.00";
    public static final String INVOICE_DUE_DATE = "08-23-2025";
    
    public static final String PAYMENT_AMOUNT = "500.00";
    public static final String PAYMENT_METHOD = "Bank Transfer";
    public static final String PAYMENT_REFERENCE = "REF" + TIMESTAMP;
    
    public static final String ESTIMATE_TITLE = "Test Estimate " + TIMESTAMP;
    public static final String ESTIMATE_DESCRIPTION = "Test estimate description";
    public static final String ESTIMATE_AMOUNT = "1500.00";
    public static final String ESTIMATE_VALID_UNTIL = "08-31-2024";
    
    public static final String CONTRACT_TITLE = "Test Contract " + TIMESTAMP;
    public static final String CONTRACT_DESCRIPTION = "Test contract description";
    public static final String CONTRACT_START_DATE = "01-01-2024";
    public static final String CONTRACT_END_DATE = "12-31-2024";
    public static final String CONTRACT_VALUE = "5000.00";
    
    public static WebDriver getWebDriver() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        return new ChromeDriver(options);
    }
    
    public static WebDriverWait getWebDriverWait(WebDriver driver) {
        return new WebDriverWait(driver, 20);
    }
}
