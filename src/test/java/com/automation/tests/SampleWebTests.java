package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.utils.DataProviderManager;
import com.automation.utils.ElementManager;
import com.automation.actions.SeleniumActions;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;

/**
 * Sample test class demonstrating framework usage
 */
public class SampleWebTests extends BaseTest {

    private ElementManager elementManager;
    private SeleniumActions seleniumActions;

    @Override
    public void beforeClass() {
        super.beforeClass();
        elementManager = new ElementManager();
        seleniumActions = new SeleniumActions(getDriver());

        // Load locators
        elementManager.loadLocatorsFromJson("src/test/resources/locators/web_locators.json");
    }

    /**
     * Sample test using Excel data provider
     */
    @Test(dataProvider = "excelDataProvider", dataProviderClass = DataProviderManager.class)
    public void testLoginWithExcelData(Map<String, String> testData) {
        try {
            logInfo("Starting login test with data: " + testData.get("username"));

            // Navigate to login page
            getDriver().get(testData.get("url"));

            // Find elements using Element Manager
            WebElement usernameField = elementManager.getElement(getDriver(),
                    "src/test/resources/locators/web_locators.json", "username_field");
            WebElement passwordField = elementManager.getElement(getDriver(),
                    "src/test/resources/locators/web_locators.json", "password_field");
            WebElement loginButton = elementManager.getClickableElement(getDriver(),
                    "src/test/resources/locators/web_locators.json", "login_button");

            // Perform login actions
            seleniumActions.type(usernameField, testData.get("username"));
            seleniumActions.type(passwordField, testData.get("password"));
            seleniumActions.click(loginButton);

            // Verify login success
            boolean isLoginSuccessful = elementManager.isElementPresent(getDriver(),
                    "src/test/resources/locators/web_locators.json", "dashboard_element");

            Assert.assertTrue(isLoginSuccessful, "Login should be successful");
            logInfo("Login test completed successfully");

        } catch (Exception e) {
            logError("Login test failed", e);
            throw e;
        }
    }

    /**
     * Sample test using CSV data provider
     */
    @Test(dataProvider = "csvDataProvider", dataProviderClass = DataProviderManager.class)
    public void testFormSubmissionWithCsvData(Map<String, String> testData) {
        try {
            logInfo("Starting form submission test");

            getDriver().get(testData.get("form_url"));

            // Fill form fields
            WebElement nameField = elementManager.getElement(getDriver(),
                    "src/test/resources/locators/web_locators.json", "name_field");
            WebElement emailField = elementManager.getElement(getDriver(),
                    "src/test/resources/locators/web_locators.json", "email_field");
            WebElement submitButton = elementManager.getClickableElement(getDriver(),
                    "src/test/resources/locators/web_locators.json", "submit_button");

            seleniumActions.type(nameField, testData.get("name"));
            seleniumActions.type(emailField, testData.get("email"));
            seleniumActions.click(submitButton);

            // Verify submission
            WebElement successMessage = elementManager.getElement(getDriver(),
                    "src/test/resources/locators/web_locators.json", "success_message");
            String messageText = seleniumActions.getText(successMessage);

            Assert.assertTrue(messageText.contains("Success"), "Form submission should be successful");
            logInfo("Form submission test completed successfully");

        } catch (Exception e) {
            logError("Form submission test failed", e);
            throw e;
        }
    }

    /**
     * Sample test using JSON data provider
     */
    @Test(dataProvider = "jsonDataProvider", dataProviderClass = DataProviderManager.class)
    public void testSearchWithJsonData(Map<String, Object> testData) {
        try {
            logInfo("Starting search test with keyword: " + testData.get("search_keyword"));

            getDriver().get((String) testData.get("search_url"));

            // Perform search
            WebElement searchBox = elementManager.getElement(getDriver(),
                    "src/test/resources/locators/web_locators.json", "search_box");
            WebElement searchButton = elementManager.getClickableElement(getDriver(),
                    "src/test/resources/locators/web_locators.json", "search_button");

            seleniumActions.type(searchBox, (String) testData.get("search_keyword"));
            seleniumActions.click(searchButton);

            // Verify search results
            boolean hasResults = elementManager.isElementPresent(getDriver(),
                    "src/test/resources/locators/web_locators.json", "search_results");

            Assert.assertTrue(hasResults, "Search results should be displayed");
            logInfo("Search test completed successfully");

        } catch (Exception e) {
            logError("Search test failed", e);
            throw e;
        }
    }
}

/**
 * Sample API test class
 */


/**
 * Sample mobile test class
 */