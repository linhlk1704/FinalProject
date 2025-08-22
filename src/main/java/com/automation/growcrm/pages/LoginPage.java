package com.automation.growcrm.pages;

import com.automation.growcrm.config.TestConfig;
import com.automation.growcrm.utils.WebDriverUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoginPage {
    
    private static final Logger logger = LoggerFactory.getLogger(LoginPage.class);
    private final WebDriver driver;
    
    private static final By USERNAME_FIELD = By.cssSelector("input[type='email'], input[name='email'], input[id='email'], input[placeholder*='email' i]");
    private static final By PASSWORD_FIELD = By.cssSelector("input[type='password'], input[name='password'], input[id='password']");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit'], input[type='submit'], .btn-primary, .btn-login");
    private static final By LOGIN_ERROR = By.cssSelector(".alert-danger, .error-message, .login-error");
    
    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }
    
    public void navigateToLoginPage() {
        driver.get(TestConfig.LOGIN_URL);
        WebDriverUtils.waitForPageToLoad(driver, 10);
        logger.info("Navigated to login page: {}", TestConfig.LOGIN_URL);
    }
    
    public void enterUsername(String username) {
        WebDriverUtils.sendKeys(driver, USERNAME_FIELD, username);
    }
    
    public void enterPassword(String password) {
        WebDriverUtils.sendKeys(driver, PASSWORD_FIELD, password);
    }
    
    public void clickLoginButton() {
        WebDriverUtils.clickElement(driver, LOGIN_BUTTON);
    }
    
    public void login(String username, String password) {
        logger.info("Attempting to login with username: {}", username);
        
        try {
            WebDriverUtils.sendKeys(driver, USERNAME_FIELD, "");
            WebDriverUtils.sendKeys(driver, PASSWORD_FIELD, "");
            
            enterUsername(username);
            enterPassword(password);
            
            logger.info("About to click login button...");
            
            clickLoginButton();
            
            WebDriverUtils.waitForPageToLoad(driver, 15);
            
            logger.info("Login attempt completed");
            
        } catch (Exception e) {
            logger.error("Error during login process: ", e);
            throw e;
        }
    }
    
    public boolean isLoginSuccessful() {
        try {
            Thread.sleep(3000);
            
            String currentUrl = driver.getCurrentUrl();
            logger.info("Current URL after login attempt: {}", currentUrl);
            
            boolean urlSuccess = !currentUrl.contains("/login") && 
                               (currentUrl.contains("/dashboard") || 
                                currentUrl.contains("/clients") || 
                                currentUrl.contains("/admin") ||
                                currentUrl.equals(TestConfig.BASE_URL + "/") ||
                                currentUrl.equals(TestConfig.BASE_URL));
            
            boolean dashboardElements = WebDriverUtils.isElementPresent(driver, By.cssSelector(".dashboard, .sidebar, .nav-menu, .user-menu")) ||
                                      WebDriverUtils.isElementPresent(driver, By.xpath("//a[contains(@href, '/clients') or contains(@href, '/dashboard')]"));
            
            boolean isSuccess = urlSuccess || dashboardElements;
            
            if (isSuccess) {
                logger.info("Login successful - URL: {}, Dashboard elements: {}", urlSuccess, dashboardElements);
            } else {
                logger.error("Login failed - URL: {}, Dashboard elements: {}", urlSuccess, dashboardElements);
                logger.debug("Page source: {}", driver.getPageSource());
            }
            
            return isSuccess;
        } catch (Exception e) {
            logger.error("Error checking login success: ", e);
            return false;
        }
    }
    
    public String getLoginErrorMessage() {
        if (WebDriverUtils.isElementPresent(driver, LOGIN_ERROR)) {
            return WebDriverUtils.getText(driver, LOGIN_ERROR);
        }
        return "";
    }
}
