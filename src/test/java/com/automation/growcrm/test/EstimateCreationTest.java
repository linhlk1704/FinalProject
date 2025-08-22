package com.automation.growcrm.test;

import com.automation.growcrm.config.TestConfig;
import com.automation.growcrm.pages.*;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.*;

public class EstimateCreationTest {
    
    private static final Logger logger = LoggerFactory.getLogger(EstimateCreationTest.class);
    private WebDriver driver;
    private LoginPage loginPage;
    private ClientsPage clientsPage;
    private ProjectsPage projectsPage;
    private EstimatesPage estimatesPage;
    
    @BeforeClass
    public void setUp() {
        logger.info("Setting up estimate test environment...");
        driver = TestConfig.getWebDriver();
        
        loginPage = new LoginPage(driver);
        clientsPage = new ClientsPage(driver);
        projectsPage = new ProjectsPage(driver);
        estimatesPage = new EstimatesPage(driver);
    }
    
    @AfterClass
    public void tearDown() {
        logger.info("Cleaning up estimate test environment...");
        if (driver != null) {
            driver.quit();
        }
    }
    
    @Test(description = "Test Estimate Creation Workflow")
    public void testEstimateCreation() {
        logger.info("Starting estimate creation test...");
        
        try {
            logger.info("=== Step 1: Login to GrowCRM ===");
            loginPage.navigateToLoginPage();
            loginPage.login(TestConfig.USERNAME, TestConfig.PASSWORD);
            Assert.assertTrue(loginPage.isLoginSuccessful(), "Login should be successful");
            logger.info("✓ Login successful");
            
            logger.info("=== Step 2: Create client ===");
            clientsPage.navigateToClientsPage();
            clientsPage.createClient(
                TestConfig.CLIENT_COMPANY_NAME,
                TestConfig.CLIENT_FIRST_NAME,
                TestConfig.CLIENT_LAST_NAME,
                TestConfig.CLIENT_EMAIL,
                null
            );
            
            boolean clientCreated = clientsPage.verifyClientExists(TestConfig.CLIENT_COMPANY_NAME);
            Assert.assertTrue(clientCreated, "Client should be created successfully");
            logger.info("✓ Client created successfully");
            
            logger.info("=== Step 3: Create project ===");
            projectsPage.navigateToProjectsPage();
            projectsPage.createProject(
                TestConfig.PROJECT_NAME,
                TestConfig.PROJECT_DESCRIPTION,
                TestConfig.CLIENT_COMPANY_NAME,
                TestConfig.PROJECT_START_DATE,
                TestConfig.PROJECT_END_DATE
            );
            
            boolean projectCreated = projectsPage.verifyProjectExists(TestConfig.PROJECT_NAME);
            Assert.assertTrue(projectCreated, "Project should be created successfully");
            logger.info("✓ Project created successfully");
            
            logger.info("=== Step 4: Create and verify estimate ===");
            estimatesPage.navigateToEstimatesPage();
            String createdEstimateId = estimatesPage.createEstimate(
                TestConfig.CLIENT_COMPANY_NAME,
                TestConfig.PROJECT_NAME,
                "08-22-2025"
            );
            
            Assert.assertNotNull(createdEstimateId, "Estimate ID should be extracted after creation");
            logger.info("✓ Estimate created successfully with ID: {}", createdEstimateId);
            
            logger.info("=== Step 5: Estimate ID {} is ready for further use ===", createdEstimateId);
            
            logger.info("🎉 Estimate creation test completed successfully!");
            
        } catch (Exception e) {
            logger.error("Estimate creation test failed with exception: ", e);
            Assert.fail("Estimate creation test failed: " + e.getMessage());
        }
    }
}
