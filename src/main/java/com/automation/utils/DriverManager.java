package com.automation.utils;

import com.automation.exceptions.AutomationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;

import java.net.URL;
import java.time.Duration;

public class DriverManager {

    private static final Logger logger = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    private static ConfigManager config = ConfigManager.getInstance();

    /**
     * Initialize WebDriver based on configuration
     */
    public static WebDriver getDriver() {
        if (driverThreadLocal.get() == null) {
            initializeDriver();
        }
        return driverThreadLocal.get();
    }

    /**
     * Initialize driver based on browser configuration
     */
    private static void initializeDriver() {
        try {
            String browserName = config.getProperty("browser.name", "chrome").toLowerCase();
            boolean isHeadless = Boolean.parseBoolean(config.getProperty("browser.headless", "false"));
            boolean isRemote = Boolean.parseBoolean(config.getProperty("execution.remote", "false"));

            WebDriver driver;

            if (isRemote) {
                driver = createRemoteDriver(browserName, isHeadless);
            } else {
                driver = createLocalDriver(browserName, isHeadless);
            }

            configureDriver(driver);
            driverThreadLocal.set(driver);

            logger.info("WebDriver initialized successfully: {} (Headless: {}, Remote: {})",
                    browserName, isHeadless, isRemote);

        } catch (Exception e) {
            logger.error("Failed to initialize WebDriver", e);
            throw new AutomationException("WebDriver initialization failed", e);
        }
    }

    /**
     * Create local WebDriver instance
     */
    private static WebDriver createLocalDriver(String browserName, boolean isHeadless) {
        switch (browserName) {
            case "chrome":
                return createChromeDriver(isHeadless);
            case "firefox":
                return createFirefoxDriver(isHeadless);
            case "edge":
                return createEdgeDriver(isHeadless);
            case "safari":
                return createSafariDriver();
            default:
                throw new AutomationException("Unsupported browser: " + browserName);
        }
    }

    /**
     * Create remote WebDriver instance
     */
    private static WebDriver createRemoteDriver(String browserName, boolean isHeadless) {
        try {
            String gridUrl = config.getProperty("grid.url", "http://localhost:4444");
            URL hubUrl = new URL(gridUrl);

            switch (browserName) {
                case "chrome":
                    return new RemoteWebDriver(hubUrl, getChromeOptions(isHeadless));
                case "firefox":
                    return new RemoteWebDriver(hubUrl, getFirefoxOptions(isHeadless));
                case "edge":
                    return new RemoteWebDriver(hubUrl, getEdgeOptions(isHeadless));
                default:
                    throw new AutomationException("Unsupported remote browser: " + browserName);
            }
        } catch (Exception e) {
            logger.error("Failed to create remote WebDriver", e);
            throw new AutomationException("Remote WebDriver creation failed", e);
        }
    }

    /**
     * Create Chrome WebDriver
     */
    private static WebDriver createChromeDriver(boolean isHeadless) {
        ChromeOptions options = getChromeOptions(isHeadless);
        return new ChromeDriver(options);
    }

    /**
     * Get Chrome options
     */
    private static ChromeOptions getChromeOptions(boolean isHeadless) {
        ChromeOptions options = new ChromeOptions();

        if (isHeadless) {
            options.addArguments("--headless");
        }

        // Standard Chrome arguments
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-web-security");
        options.addArguments("--allow-running-insecure-content");

        // Additional Chrome arguments from config
        String additionalArgs = config.getProperty("chrome.additional.args");
        if (additionalArgs != null && !additionalArgs.isEmpty()) {
            String[] args = additionalArgs.split(",");
            for (String arg : args) {
                options.addArguments(arg.trim());
            }
        }

        // Chrome preferences
        if (Boolean.parseBoolean(config.getProperty("browser.disable.notifications", "true"))) {
            options.addArguments("--disable-notifications");
        }

        if (Boolean.parseBoolean(config.getProperty("browser.disable.popup.blocking", "true"))) {
            options.addArguments("--disable-popup-blocking");
        }

        // Download directory
        String downloadDir = config.getProperty("download.directory");
        if (downloadDir != null) {
            java.util.Map<String, Object> prefs = new java.util.HashMap<>();
            prefs.put("download.default_directory", downloadDir);
            prefs.put("download.prompt_for_download", false);
            options.setExperimentalOption("prefs", prefs);
        }

        return options;
    }

    /**
     * Create Firefox WebDriver
     */
    private static WebDriver createFirefoxDriver(boolean isHeadless) {
        FirefoxOptions options = getFirefoxOptions(isHeadless);
        return new FirefoxDriver(options);
    }

    /**
     * Get Firefox options
     */
    private static FirefoxOptions getFirefoxOptions(boolean isHeadless) {
        FirefoxOptions options = new FirefoxOptions();

        if (isHeadless) {
            options.addArguments("--headless");
        }

        // Standard Firefox arguments
        options.addArguments("--width=1920");
        options.addArguments("--height=1080");

        // Additional Firefox arguments from config
        String additionalArgs = config.getProperty("firefox.additional.args");
        if (additionalArgs != null && !additionalArgs.isEmpty()) {
            String[] args = additionalArgs.split(",");
            for (String arg : args) {
                options.addArguments(arg.trim());
            }
        }

        // Firefox preferences
        if (Boolean.parseBoolean(config.getProperty("browser.disable.notifications", "true"))) {
            options.addPreference("dom.webnotifications.enabled", false);
        }

        // Download directory
        String downloadDir = config.getProperty("download.directory");
        if (downloadDir != null) {
            options.addPreference("browser.download.folderList", 2);
            options.addPreference("browser.download.dir", downloadDir);
            options.addPreference("browser.download.useDownloadDir", true);
            options.addPreference("browser.helperApps.neverAsk.saveToDisk",
                    "application/pdf,application/octet-stream,text/csv,application/vnd.ms-excel");
        }

        return options;
    }

    /**
     * Create Edge WebDriver
     */
    private static WebDriver createEdgeDriver(boolean isHeadless) {
        EdgeOptions options = getEdgeOptions(isHeadless);
        return new EdgeDriver(options);
    }

    /**
     * Get Edge options
     */
    private static EdgeOptions getEdgeOptions(boolean isHeadless) {
        EdgeOptions options = new EdgeOptions();

        if (isHeadless) {
            options.addArguments("--headless");
        }

        // Standard Edge arguments (similar to Chrome)
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--disable-extensions");

        // Additional Edge arguments from config
        String additionalArgs = config.getProperty("edge.additional.args");
        if (additionalArgs != null && !additionalArgs.isEmpty()) {
            String[] args = additionalArgs.split(",");
            for (String arg : args) {
                options.addArguments(arg.trim());
            }
        }

        return options;
    }

    /**
     * Create Safari WebDriver
     */
    private static WebDriver createSafariDriver() {
        if (!System.getProperty("os.name").toLowerCase().contains("mac")) {
            throw new AutomationException("Safari driver is only supported on macOS");
        }
        return new SafariDriver();
    }

    /**
     * Configure WebDriver with common settings
     */
    private static void configureDriver(WebDriver driver) {
        // Set implicit wait
        int implicitWait = Integer.parseInt(config.getProperty("implicit.wait", "10"));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));

        // Set page load timeout
        int pageLoadTimeout = Integer.parseInt(config.getProperty("page.load.timeout", "30"));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeout));

        // Set script timeout
        int scriptTimeout = Integer.parseInt(config.getProperty("script.timeout", "30"));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(scriptTimeout));

        // Maximize window if not headless
        boolean isHeadless = Boolean.parseBoolean(config.getProperty("browser.headless", "false"));
        if (!isHeadless && Boolean.parseBoolean(config.getProperty("browser.maximize", "true"))) {
            driver.manage().window().maximize();
        }

        // Navigate to base URL if provided
        String baseUrl = config.getProperty("base.url");
        if (baseUrl != null && !baseUrl.isEmpty()) {
            driver.get(baseUrl);
            logger.info("Navigated to base URL: {}", baseUrl);
        }
    }

    /**
     * Close the current WebDriver instance
     */
    public static void closeDriver() {
        try {
            WebDriver driver = driverThreadLocal.get();
            if (driver != null) {
                driver.quit();
                driverThreadLocal.remove();
                logger.info("WebDriver closed successfully");
            }
        } catch (Exception e) {
            logger.error("Failed to close WebDriver", e);
        }
    }

    /**
     * Get current driver status
     */
    public static boolean isDriverActive() {
        try {
            WebDriver driver = driverThreadLocal.get();
            if (driver != null) {
                // Try to get current URL to check if driver is active
                driver.getCurrentUrl();
                return true;
            }
        } catch (Exception e) {
            logger.debug("Driver is not active", e);
        }
        return false;
    }

    /**
     * Restart the WebDriver
     */
    public static WebDriver restartDriver() {
        try {
            closeDriver();
            initializeDriver();
            logger.info("WebDriver restarted successfully");
            return driverThreadLocal.get();
        } catch (Exception e) {
            logger.error("Failed to restart WebDriver", e);
            throw new AutomationException("WebDriver restart failed", e);
        }
    }
}