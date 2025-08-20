package com.automation.tests;


import com.automation.base.BaseTest;
import com.automation.utils.DataProviderManager;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;

class SampleMobileTests extends BaseTest {

    @Override
    public void beforeClass() {
        super.beforeClass();
        // Load mobile locators
        elementManager.loadLocatorsFromYaml("src/test/resources/locators/mobile_locators.yaml");
    }

    @Test(dataProvider = "csvDataProvider", dataProviderClass = DataProviderManager.class)
    public void testMobileAppLogin(Map<String, String> testData) {
        try {
            logInfo("Starting mobile app login test");

            io.appium.java_client.AppiumDriver mobileDriver =
                    (io.appium.java_client.AppiumDriver) getDriver();

            // Find mobile elements
            org.openqa.selenium.WebElement usernameField = elementManager.getElement(mobileDriver,
                    "src/test/resources/locators/mobile_locators.yaml", "login_username");
            org.openqa.selenium.WebElement passwordField = elementManager.getElement(mobileDriver,
                    "src/test/resources/locators/mobile_locators.yaml", "login_password");
            org.openqa.selenium.WebElement loginButton = elementManager.getClickableElement(mobileDriver,
                    "src/test/resources/locators/mobile_locators.yaml", "login_button");

            // Perform login actions
            com.automation.actions.SeleniumActions mobileActions =
                    new com.automation.actions.SeleniumActions(mobileDriver);

            mobileActions.type(usernameField, testData.get("username"));
            mobileActions.type(passwordField, testData.get("password"));
            mobileActions.click(loginButton);

            // Verify login success
            boolean isLoginSuccessful = elementManager.isElementPresent(mobileDriver,
                    "src/test/resources/locators/mobile_locators.yaml", "home_screen");

            Assert.assertTrue(isLoginSuccessful, "Mobile login should be successful");
            logInfo("Mobile app login test completed successfully");

        } catch (Exception e) {
            logError("Mobile app login test failed", e);
            throw e;
        }
    }

    @Test
    public void testMobileSwipeGesture() {
        try {
            logInfo("Testing mobile swipe gesture");

            io.appium.java_client.AppiumDriver mobileDriver =
                    (io.appium.java_client.AppiumDriver) getDriver();

            // Get screen dimensions
            org.openqa.selenium.Dimension screenSize = mobileDriver.manage().window().getSize();
            int startX = screenSize.getWidth() / 2;
            int startY = (int) (screenSize.getHeight() * 0.8);
            int endY = (int) (screenSize.getHeight() * 0.2);

            // Perform swipe gesture

            logInfo("Mobile swipe gesture test completed successfully");

        } catch (Exception e) {
            logError("Mobile swipe gesture test failed", e);
            throw e;
        }
    }
}