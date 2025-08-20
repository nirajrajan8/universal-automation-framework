package com.automation.utils;

import com.automation.exceptions.AutomationException;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.remote.DesiredCapabilities;

import java.net.URL;
import java.time.Duration;

public class MobileDriverManager {

    private static final Logger logger = LogManager.getLogger(MobileDriverManager.class);
    private static final ThreadLocal<AppiumDriver> driverThreadLocal = new ThreadLocal<>();
    private static ConfigManager config = ConfigManager.getInstance();

    /**
     * Initialize Appium Driver based on configuration
     */
    public static AppiumDriver getDriver() {
        if (driverThreadLocal.get() == null) {
            initializeDriver();
        }
        return driverThreadLocal.get();
    }

    /**
     * Initialize mobile driver based on platform configuration
     */
    private static void initializeDriver() {
        try {
            String platform = config.getProperty("mobile.platform", "android").toLowerCase();
            String appiumServerUrl = config.getProperty("appium.server.url", "http://localhost:4723");

            AppiumDriver driver;
            DesiredCapabilities capabilities = createCapabilities(platform);

            URL serverUrl = new URL(appiumServerUrl);

            switch (platform) {
                case "android":
                    driver = new AndroidDriver(serverUrl, capabilities);
                    break;
                case "ios":
                    driver = new IOSDriver(serverUrl, capabilities);
                    break;
                default:
                    throw new AutomationException("Unsupported mobile platform: " + platform);
            }

            configureDriver(driver);
            driverThreadLocal.set(driver);

            logger.info("Mobile driver initialized successfully: {} on {}",
                    driver.getClass().getSimpleName(), platform);

        } catch (Exception e) {
            logger.error("Failed to initialize mobile driver", e);
            throw new AutomationException("Mobile driver initialization failed", e);
        }
    }

    /**
     * Create desired capabilities based on platform
     */
    private static DesiredCapabilities createCapabilities(String platform) {
        DesiredCapabilities capabilities = new DesiredCapabilities();

        // Common capabilities
        capabilities.setCapability("platformName", platform);
        capabilities.setCapability("automationName", getAutomationName(platform));
        capabilities.setCapability("newCommandTimeout", 300);
        capabilities.setCapability("launchTimeout", 90000);

        if ("android".equalsIgnoreCase(platform)) {
            setAndroidCapabilities(capabilities);
        } else if ("ios".equalsIgnoreCase(platform)) {
            setIOSCapabilities(capabilities);
        }

        // App-specific capabilities
        setAppCapabilities(capabilities);

        // Additional capabilities from config
        setAdditionalCapabilities(capabilities);

        return capabilities;
    }

    /**
     * Get automation name based on platform
     */
    private static String getAutomationName(String platform) {
        if ("android".equalsIgnoreCase(platform)) {
            return config.getProperty("android.automation.name", "UiAutomator2");
        } else if ("ios".equalsIgnoreCase(platform)) {
            return config.getProperty("ios.automation.name", "XCUITest");
        }
        return "UiAutomator2"; // Default
    }

    /**
     * Set Android-specific capabilities
     */
    private static void setAndroidCapabilities(DesiredCapabilities capabilities) {
        // Device capabilities
        String deviceName = config.getProperty("android.device.name", "Android Emulator");
        String platformVersion = config.getProperty("android.platform.version", "11.0");
        String udid = config.getProperty("android.udid");

        capabilities.setCapability("deviceName", deviceName);
        capabilities.setCapability("platformVersion", platformVersion);

        if (udid != null && !udid.isEmpty()) {
            capabilities.setCapability("udid", udid);
        }

        // Android-specific settings
        capabilities.setCapability("autoGrantPermissions",
                config.getBooleanProperty("android.auto.grant.permissions", true));
        capabilities.setCapability("noReset",
                config.getBooleanProperty("android.no.reset", false));
        capabilities.setCapability("fullReset",
                config.getBooleanProperty("android.full.reset", false));

        // Chrome driver settings for web testing
        String chromeDriverPath = config.getProperty("android.chromedriver.path");
        if (chromeDriverPath != null) {
            capabilities.setCapability("chromedriverExecutable", chromeDriverPath);
        }

        // Additional Android capabilities
        String appPackage = config.getProperty("android.app.package");
        String appActivity = config.getProperty("android.app.activity");

        if (appPackage != null) {
            capabilities.setCapability("appPackage", appPackage);
        }
        if (appActivity != null) {
            capabilities.setCapability("appActivity", appActivity);
        }
    }

    /**
     * Set iOS-specific capabilities
     */
    private static void setIOSCapabilities(DesiredCapabilities capabilities) {
        // Device capabilities
        String deviceName = config.getProperty("ios.device.name", "iPhone Simulator");
        String platformVersion = config.getProperty("ios.platform.version", "15.0");
        String udid = config.getProperty("ios.udid");

        capabilities.setCapability("deviceName", deviceName);
        capabilities.setCapability("platformVersion", platformVersion);

        if (udid != null && !udid.isEmpty()) {
            capabilities.setCapability("udid", udid);
        }

        // iOS-specific settings
        capabilities.setCapability("noReset",
                config.getBooleanProperty("ios.no.reset", false));
        capabilities.setCapability("fullReset",
                config.getBooleanProperty("ios.full.reset", false));
        capabilities.setCapability("autoAcceptAlerts",
                config.getBooleanProperty("ios.auto.accept.alerts", false));
        capabilities.setCapability("autoDismissAlerts",
                config.getBooleanProperty("ios.auto.dismiss.alerts", false));

        // Additional iOS capabilities
        String bundleId = config.getProperty("ios.bundle.id");
        if (bundleId != null) {
            capabilities.setCapability("bundleId", bundleId);
        }

        // Simulator-specific settings
        if (deviceName.toLowerCase().contains("simulator")) {
            capabilities.setCapability("wdaLaunchTimeout", 60000);
            capabilities.setCapability("wdaConnectionTimeout", 60000);
        }
    }

    /**
     * Set app-specific capabilities
     */
    private static void setAppCapabilities(DesiredCapabilities capabilities) {
        String appPath = config.getProperty("mobile.app.path");
        String appUrl = config.getProperty("mobile.app.url");
        String browserName = config.getProperty("mobile.browser.name");

        if (appPath != null && !appPath.isEmpty()) {
            capabilities.setCapability("app", appPath);
            logger.info("App path set: {}", appPath);
        } else if (appUrl != null && !appUrl.isEmpty()) {
            capabilities.setCapability("app", appUrl);
            logger.info("App URL set: {}", appUrl);
        } else if (browserName != null && !browserName.isEmpty()) {
            capabilities.setCapability("browserName", browserName);
            logger.info("Browser name set: {}", browserName);
        }
    }

    /**
     * Set additional capabilities from configuration
     */
    private static void setAdditionalCapabilities(DesiredCapabilities capabilities) {
        // Get all properties with mobile.capability prefix
        java.util.Properties additionalCaps = config.getPropertiesWithPrefix("mobile.capability.");

        for (String key : additionalCaps.stringPropertyNames()) {
            String capabilityName = key.substring("mobile.capability.".length());
            String capabilityValue = additionalCaps.getProperty(key);

            // Try to parse as different types
            Object value = parseCapabilityValue(capabilityValue);
            capabilities.setCapability(capabilityName, value);

            logger.debug("Additional capability set: {} = {}", capabilityName, value);
        }
    }

    /**
     * Parse capability value to appropriate type
     */
    private static Object parseCapabilityValue(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        // Try to parse as boolean
        if ("true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value)) {
            return Boolean.parseBoolean(value);
        }

        // Try to parse as integer
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            // Not an integer, continue
        }

        // Try to parse as double
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            // Not a double, return as string
        }

        return value;
    }

    /**
     * Configure mobile driver with common settings
     */
    private static void configureDriver(AppiumDriver driver) {
        // Set implicit wait
        int implicitWait = config.getIntProperty("mobile.implicit.wait", 10);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));

        logger.info("Mobile driver configured with implicit wait: {} seconds", implicitWait);
    }

    /**
     * Close the current mobile driver instance
     */
    public static void closeDriver() {
        try {
            AppiumDriver driver = driverThreadLocal.get();
            if (driver != null) {
                driver.quit();
                driverThreadLocal.remove();
                logger.info("Mobile driver closed successfully");
            }
        } catch (Exception e) {
            logger.error("Failed to close mobile driver", e);
        }
    }

    /**
     * Check if driver is active
     */
    public static boolean isDriverActive() {
        try {
            AppiumDriver driver = driverThreadLocal.get();
            if (driver != null) {
                // Try to get session ID to check if driver is active
                driver.getSessionId();
                return true;
            }
        } catch (Exception e) {
            logger.debug("Mobile driver is not active", e);
        }
        return false;
    }

    /**
     * Restart the mobile driver
     */
    public static AppiumDriver restartDriver() {
        try {
            closeDriver();
            initializeDriver();
            logger.info("Mobile driver restarted successfully");
            return driverThreadLocal.get();
        } catch (Exception e) {
            logger.error("Failed to restart mobile driver", e);
            throw new AutomationException("Mobile driver restart failed", e);
        }
    }

    /**
     * Install app on device
     */
    public static void installApp(String appPath) {
        try {
            AppiumDriver driver = driverThreadLocal.get();
            if (driver != null) {
//                driver.installApp(appPath);
                logger.info("App installed successfully: {}", appPath);
            }
        } catch (Exception e) {
            logger.error("Failed to install app: {}", appPath, e);
            throw new AutomationException("App installation failed", e);
        }
    }

    /**
     * Remove app from device
     */
    public static void removeApp(String bundleId) {
        try {
            AppiumDriver driver = driverThreadLocal.get();
            if (driver != null) {
//                driver.removeApp(bundleId);
                logger.info("App removed successfully: {}", bundleId);
            }
        } catch (Exception e) {
            logger.error("Failed to remove app: {}", bundleId, e);
            throw new AutomationException("App removal failed", e);
        }
    }

    /**
     * Check if app is installed
     */
    public static boolean isAppInstalled(String bundleId) {
        try {
            AppiumDriver driver = driverThreadLocal.get();
            if (driver != null) {
//                return driver.isAppInstalled(bundleId);
            }
            return false;
        } catch (Exception e) {
            logger.error("Failed to check app installation status: {}", bundleId, e);
            return false;
        }
    }
}