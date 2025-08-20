package com.automation.utils;

import com.automation.exceptions.AutomationException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import io.appium.java_client.AppiumBy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ElementManager {

    private static final Logger logger = LogManager.getLogger(ElementManager.class);
    private final ObjectMapper jsonMapper = new ObjectMapper();
    private final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());
    private final Map<String, JsonNode> cachedLocators = new HashMap<>();

    private final int DEFAULT_WAIT_TIME = 10;

    /**
     * Load locators from JSON file
     */
    public void loadLocatorsFromJson(String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                throw new AutomationException("Locator file not found: " + filePath);
            }

            JsonNode locators = jsonMapper.readTree(file);
            cachedLocators.put(filePath, locators);
            logger.info("Successfully loaded locators from JSON: " + filePath);

        } catch (IOException e) {
            logger.error("Failed to load JSON locators from: " + filePath, e);
            throw new AutomationException("Failed to load JSON locators", e);
        }
    }

    /**
     * Load locators from YAML file
     */
    public void loadLocatorsFromYaml(String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                throw new AutomationException("Locator file not found: " + filePath);
            }

            JsonNode locators = yamlMapper.readTree(file);
            cachedLocators.put(filePath, locators);
            logger.info("Successfully loaded locators from YAML: " + filePath);

        } catch (IOException e) {
            logger.error("Failed to load YAML locators from: " + filePath, e);
            throw new AutomationException("Failed to load YAML locators", e);
        }
    }

    /**
     * Get WebElement using locator from loaded file
     */
    public WebElement getElement(WebDriver driver, String filePath, String elementKey) {
        return getElement(driver, filePath, elementKey, DEFAULT_WAIT_TIME);
    }

    /**
     * Get WebElement with custom wait time
     */
    public WebElement getElement(WebDriver driver, String filePath, String elementKey, int waitTimeInSeconds) {
        try {
            By locator = getLocator(filePath, elementKey);
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(waitTimeInSeconds));

            WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
            logger.debug("Successfully found element: " + elementKey);
            return element;

        } catch (Exception e) {
            logger.error("Failed to find element: " + elementKey, e);
            throw new AutomationException("Element not found: " + elementKey, e);
        }
    }

    /**
     * Get multiple WebElements
     */
    public List<WebElement> getElements(WebDriver driver, String filePath, String elementKey) {
        return getElements(driver, filePath, elementKey, DEFAULT_WAIT_TIME);
    }

    /**
     * Get multiple WebElements with custom wait time
     */
    public List<WebElement> getElements(WebDriver driver, String filePath, String elementKey, int waitTimeInSeconds) {
        try {
            By locator = getLocator(filePath, elementKey);
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(waitTimeInSeconds));

            List<WebElement> elements = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
            logger.debug("Successfully found " + elements.size() + " elements for: " + elementKey);
            return elements;

        } catch (Exception e) {
            logger.error("Failed to find elements: " + elementKey, e);
            throw new AutomationException("Elements not found: " + elementKey, e);
        }
    }

    /**
     * Get clickable WebElement
     */
    public WebElement getClickableElement(WebDriver driver, String filePath, String elementKey) {
        return getClickableElement(driver, filePath, elementKey, DEFAULT_WAIT_TIME);
    }

    /**
     * Get clickable WebElement with custom wait time
     */
    public WebElement getClickableElement(WebDriver driver, String filePath, String elementKey, int waitTimeInSeconds) {
        try {
            By locator = getLocator(filePath, elementKey);
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(waitTimeInSeconds));

            WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
            logger.debug("Successfully found clickable element: " + elementKey);
            return element;

        } catch (Exception e) {
            logger.error("Failed to find clickable element: " + elementKey, e);
            throw new AutomationException("Clickable element not found: " + elementKey, e);
        }
    }

    /**
     * Check if element is present
     */
    public boolean isElementPresent(WebDriver driver, String filePath, String elementKey) {
        return isElementPresent(driver, filePath, elementKey, 5);
    }

    /**
     * Check if element is present with custom wait time
     */
    public boolean isElementPresent(WebDriver driver, String filePath, String elementKey, int waitTimeInSeconds) {
        try {
            getElement(driver, filePath, elementKey, waitTimeInSeconds);
            return true;
        } catch (Exception e) {
            logger.debug("Element not present: " + elementKey);
            return false;
        }
    }

    /**
     * Convert locator information to Selenium By object
     */
    private By getLocator(String filePath, String elementKey) {
        try {
            if (!cachedLocators.containsKey(filePath)) {
                // Try to load the file based on extension
                if (filePath.endsWith(".json")) {
                    loadLocatorsFromJson(filePath);
                } else if (filePath.endsWith(".yaml") || filePath.endsWith(".yml")) {
                    loadLocatorsFromYaml(filePath);
                } else {
                    throw new AutomationException("Unsupported file format: " + filePath);
                }
            }

            JsonNode locators = cachedLocators.get(filePath);
            JsonNode elementNode = locators.get(elementKey);

            if (elementNode == null) {
                throw new AutomationException("Element key not found: " + elementKey);
            }

            String locatorType = elementNode.get("type").asText().toLowerCase();
            String locatorValue = elementNode.get("value").asText();

            return createByLocator(locatorType, locatorValue);

        } catch (Exception e) {
            logger.error("Failed to create locator for: " + elementKey, e);
            throw new AutomationException("Failed to create locator", e);
        }
    }

    /**
     * Create By locator based on type and value
     */
    private By createByLocator(String locatorType, String locatorValue) {
        switch (locatorType) {
            case "id":
                return By.id(locatorValue);
            case "name":
                return By.name(locatorValue);
            case "class":
            case "classname":
                return By.className(locatorValue);
            case "tag":
            case "tagname":
                return By.tagName(locatorValue);
            case "xpath":
                return By.xpath(locatorValue);
            case "css":
            case "cssselector":
                return By.cssSelector(locatorValue);
            case "linktext":
                return By.linkText(locatorValue);
            case "partiallinktext":
                return By.partialLinkText(locatorValue);

            // Appium-specific locators
            case "accessibilityid":
                return AppiumBy.accessibilityId(locatorValue);
            case "androiduiautomator":
                return AppiumBy.androidUIAutomator(locatorValue);
            case "iosuiautomation":
                return AppiumBy.iOSNsPredicateString(locatorValue);
            case "iosclasschain":
                return AppiumBy.iOSClassChain(locatorValue);

            default:
                throw new AutomationException("Unsupported locator type: " + locatorType);
        }
    }

    /**
     * Clear cached locators
     */
    public void clearCache() {
        cachedLocators.clear();
        logger.info("Locator cache cleared");
    }

    /**
     * Get all loaded locator files
     */
    public String[] getLoadedFiles() {
        return cachedLocators.keySet().toArray(new String[0]);
    }
}