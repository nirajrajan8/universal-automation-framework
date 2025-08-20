package com.automation.base;

import com.automation.utils.*;
import com.automation.exceptions.AutomationException;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import io.appium.java_client.AppiumDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.*;

import java.lang.reflect.Method;

public class BaseTest {

    protected static final Logger logger = LogManager.getLogger(BaseTest.class);
    protected static ExtentReports extent;
    protected static ThreadLocal<ExtentTest> test = new ThreadLocal<>();
    protected static ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    // Configuration properties
    protected ConfigManager config;
    protected ElementManager elementManager;
    protected APIManager apiManager;

    @BeforeSuite
    public void beforeSuite() {
        try {
            logger.info("Starting Test Suite Execution");
            config = ConfigManager.getInstance();
            extent = ReportManager.getInstance().getExtentReports();
            logger.info("Test Suite initialized successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize test suite: " + e.getMessage(), e);
            throw new AutomationException("Suite initialization failed", e);
        }
    }

    @BeforeClass
    public void beforeClass() {
        try {
            logger.info("Initializing Test Class: " + this.getClass().getSimpleName());
            elementManager = new ElementManager();
            apiManager = new APIManager();
        } catch (Exception e) {
            logger.error("Failed to initialize test class: " + e.getMessage(), e);
            throw new AutomationException("Class initialization failed", e);
        }
    }

    @BeforeMethod
    public void beforeMethod(Method method) {
        try {
            String testName = method.getName();
            logger.info("Starting Test: " + testName);

            ExtentTest extentTest = extent.createTest(testName);
            test.set(extentTest);

            // Initialize driver based on test requirements
            String driverType = config.getProperty("driver.type", "web");
            if ("web".equalsIgnoreCase(driverType)) {
                WebDriver webDriver = DriverManager.getDriver();
                driver.set(webDriver);
            } else if ("mobile".equalsIgnoreCase(driverType)) {
                AppiumDriver mobileDriver = MobileDriverManager.getDriver();
                driver.set(mobileDriver);
            }

        } catch (Exception e) {
            logger.error("Failed to setup test method: " + e.getMessage(), e);
            throw new AutomationException("Test method setup failed", e);
        }
    }

    @AfterMethod
    public void afterMethod() {
        try {
            logger.info("Cleaning up after test method");

            if (driver.get() != null) {
                DriverManager.closeDriver();
                driver.remove();
            }

            test.remove();
        } catch (Exception e) {
            logger.error("Failed to cleanup test method: " + e.getMessage(), e);
        }
    }

    @AfterClass
    public void afterClass() {
        logger.info("Test Class completed: " + this.getClass().getSimpleName());
    }

    @AfterSuite
    public void afterSuite() {
        try {
            logger.info("Finalizing Test Suite");
            extent.flush();

            // Generate PDF report if configured
            if ("PDF".equalsIgnoreCase(config.getProperty("report.format", "HTML"))) {
                ReportManager.getInstance().generatePDFReport();
            }

            logger.info("Test Suite execution completed");
        } catch (Exception e) {
            logger.error("Failed to finalize test suite: " + e.getMessage(), e);
        }
    }

    // Utility methods for tests
    protected ExtentTest getTest() {
        return test.get();
    }

    protected WebDriver getDriver() {
        return driver.get();
    }

    protected void logInfo(String message) {
        logger.info(message);
        if (test.get() != null) {
            test.get().info(message);
        }
    }

    protected void logError(String message, Throwable throwable) {
        logger.error(message, throwable);
        if (test.get() != null) {
            test.get().fail(message);
        }
    }
}