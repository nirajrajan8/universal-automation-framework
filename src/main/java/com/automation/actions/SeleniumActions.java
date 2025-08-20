package com.automation.actions;

import com.automation.exceptions.AutomationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class SeleniumActions {

    private static final Logger logger = LogManager.getLogger(SeleniumActions.class);
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final Actions actions;

    private static final int DEFAULT_WAIT_TIME = 10;

    public SeleniumActions(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_WAIT_TIME));
        this.actions = new Actions(driver);
    }

    /**
     * Click on element with proper exception handling and logging
     */
    public void click(WebElement element) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(element));
            element.click();
            logger.debug("Successfully clicked on element: " + getElementDescription(element));
        } catch (ElementClickInterceptedException e) {
            logger.warn("Element click intercepted, trying JavaScript click");
            clickWithJavaScript(element);
        } catch (Exception e) {
            logger.error("Failed to click element: " + getElementDescription(element), e);
            throw new AutomationException("Click operation failed", e);
        }
    }

    /**
     * Click using JavaScript executor
     */
    public void clickWithJavaScript(WebElement element) {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].click();", element);
            logger.debug("Successfully clicked element using JavaScript: " + getElementDescription(element));
        } catch (Exception e) {
            logger.error("Failed to click element with JavaScript: " + getElementDescription(element), e);
            throw new AutomationException("JavaScript click failed", e);
        }
    }

    /**
     * Double click on element
     */
    public void doubleClick(WebElement element) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(element));
            actions.doubleClick(element).perform();
            logger.debug("Successfully double-clicked element: " + getElementDescription(element));
        } catch (Exception e) {
            logger.error("Failed to double-click element: " + getElementDescription(element), e);
            throw new AutomationException("Double-click operation failed", e);
        }
    }

    /**
     * Right click on element
     */
    public void rightClick(WebElement element) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(element));
            actions.contextClick(element).perform();
            logger.debug("Successfully right-clicked element: " + getElementDescription(element));
        } catch (Exception e) {
            logger.error("Failed to right-click element: " + getElementDescription(element), e);
            throw new AutomationException("Right-click operation failed", e);
        }
    }

    /**
     * Type text in element with clear before typing
     */
    public void type(WebElement element, String text) {
        type(element, text, true);
    }

    /**
     * Type text in element with option to clear or append
     */
    public void type(WebElement element, String text, boolean clearFirst) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(element));
            if (clearFirst) {
                element.clear();
            }
            element.sendKeys(text);
            logger.debug("Successfully typed text '{}' in element: {}", text, getElementDescription(element));
        } catch (Exception e) {
            logger.error("Failed to type text in element: " + getElementDescription(element), e);
            throw new AutomationException("Type operation failed", e);
        }
    }

    /**
     * Get text from element
     */
    public String getText(WebElement element) {
        try {
            wait.until(ExpectedConditions.visibilityOf(element));
            String text = element.getText();
            logger.debug("Retrieved text '{}' from element: {}", text, getElementDescription(element));
            return text;
        } catch (Exception e) {
            logger.error("Failed to get text from element: " + getElementDescription(element), e);
            throw new AutomationException("Get text operation failed", e);
        }
    }

    /**
     * Get attribute value from element
     */
    public String getAttribute(WebElement element, String attributeName) {
        try {
            wait.until(ExpectedConditions.visibilityOf(element));
            String attributeValue = element.getAttribute(attributeName);
            logger.debug("Retrieved attribute '{}' value '{}' from element: {}",
                    attributeName, attributeValue, getElementDescription(element));
            return attributeValue;
        } catch (Exception e) {
            logger.error("Failed to get attribute '{}' from element: {}",
                    attributeName, getElementDescription(element), e);
            throw new AutomationException("Get attribute operation failed", e);
        }
    }

    /**
     * Select dropdown option by visible text
     */
    public void selectByVisibleText(WebElement dropdownElement, String text) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(dropdownElement));
            Select select = new Select(dropdownElement);
            select.selectByVisibleText(text);
            logger.debug("Successfully selected option '{}' from dropdown: {}",
                    text, getElementDescription(dropdownElement));
        } catch (Exception e) {
            logger.error("Failed to select option '{}' from dropdown: {}",
                    text, getElementDescription(dropdownElement), e);
            throw new AutomationException("Select operation failed", e);
        }
    }

    /**
     * Select dropdown option by value
     */
    public void selectByValue(WebElement dropdownElement, String value) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(dropdownElement));
            Select select = new Select(dropdownElement);
            select.selectByValue(value);
            logger.debug("Successfully selected value '{}' from dropdown: {}",
                    value, getElementDescription(dropdownElement));
        } catch (Exception e) {
            logger.error("Failed to select value '{}' from dropdown: {}",
                    value, getElementDescription(dropdownElement), e);
            throw new AutomationException("Select by value operation failed", e);
        }
    }

    /**
     * Select dropdown option by index
     */
    public void selectByIndex(WebElement dropdownElement, int index) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(dropdownElement));
            Select select = new Select(dropdownElement);
            select.selectByIndex(index);
            logger.debug("Successfully selected index '{}' from dropdown: {}",
                    index, getElementDescription(dropdownElement));
        } catch (Exception e) {
            logger.error("Failed to select index '{}' from dropdown: {}",
                    index, getElementDescription(dropdownElement), e);
            throw new AutomationException("Select by index operation failed", e);
        }
    }

    /**
     * Get all options from dropdown
     */
    public List<WebElement> getAllDropdownOptions(WebElement dropdownElement) {
        try {
            wait.until(ExpectedConditions.visibilityOf(dropdownElement));
            Select select = new Select(dropdownElement);
            List<WebElement> options = select.getOptions();
            logger.debug("Retrieved {} options from dropdown: {}",
                    options.size(), getElementDescription(dropdownElement));
            return options;
        } catch (Exception e) {
            logger.error("Failed to get dropdown options from: {}",
                    getElementDescription(dropdownElement), e);
            throw new AutomationException("Get dropdown options failed", e);
        }
    }

    /**
     * Scroll to element
     */
    public void scrollToElement(WebElement element) {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].scrollIntoView(true);", element);
            logger.debug("Successfully scrolled to element: " + getElementDescription(element));
        } catch (Exception e) {
            logger.error("Failed to scroll to element: " + getElementDescription(element), e);
            throw new AutomationException("Scroll operation failed", e);
        }
    }

    /**
     * Hover over element
     */
    public void hover(WebElement element) {
        try {
            wait.until(ExpectedConditions.visibilityOf(element));
            actions.moveToElement(element).perform();
            logger.debug("Successfully hovered over element: " + getElementDescription(element));
        } catch (Exception e) {
            logger.error("Failed to hover over element: " + getElementDescription(element), e);
            throw new AutomationException("Hover operation failed", e);
        }
    }

    /**
     * Drag and drop from source to target element
     */
    public void dragAndDrop(WebElement sourceElement, WebElement targetElement) {
        try {
            wait.until(ExpectedConditions.visibilityOf(sourceElement));
            wait.until(ExpectedConditions.visibilityOf(targetElement));
            actions.dragAndDrop(sourceElement, targetElement).perform();
            logger.debug("Successfully dragged element {} to {}",
                    getElementDescription(sourceElement), getElementDescription(targetElement));
        } catch (Exception e) {
            logger.error("Failed to drag and drop from {} to {}",
                    getElementDescription(sourceElement), getElementDescription(targetElement), e);
            throw new AutomationException("Drag and drop operation failed", e);
        }
    }

    /**
     * Check if element is displayed
     */
    public boolean isDisplayed(WebElement element) {
        try {
            boolean displayed = element.isDisplayed();
            logger.debug("Element display status: {} for {}", displayed, getElementDescription(element));
            return displayed;
        } catch (Exception e) {
            logger.debug("Element not displayed or not found: " + getElementDescription(element));
            return false;
        }
    }

    /**
     * Check if element is enabled
     */
    public boolean isEnabled(WebElement element) {
        try {
            boolean enabled = element.isEnabled();
            logger.debug("Element enabled status: {} for {}", enabled, getElementDescription(element));
            return enabled;
        } catch (Exception e) {
            logger.debug("Element not enabled or not found: " + getElementDescription(element));
            return false;
        }
    }

    /**
     * Check if element is selected (for checkboxes, radio buttons)
     */
    public boolean isSelected(WebElement element) {
        try {
            boolean selected = element.isSelected();
            logger.debug("Element selected status: {} for {}", selected, getElementDescription(element));
            return selected;
        } catch (Exception e) {
            logger.debug("Element not selected or not found: " + getElementDescription(element));
            return false;
        }
    }

    /**
     * Wait for element to be visible
     */
    public WebElement waitForVisibility(WebElement element, int timeoutInSeconds) {
        try {
            WebDriverWait customWait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));
            WebElement visibleElement = customWait.until(ExpectedConditions.visibilityOf(element));
            logger.debug("Element became visible: " + getElementDescription(element));
            return visibleElement;
        } catch (Exception e) {
            logger.error("Element did not become visible within {} seconds: {}",
                    timeoutInSeconds, getElementDescription(element), e);
            throw new AutomationException("Element visibility timeout", e);
        }
    }

    /**
     * Wait for element to be clickable
     */
    public WebElement waitForClickable(WebElement element, int timeoutInSeconds) {
        try {
            WebDriverWait customWait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));
            WebElement clickableElement = customWait.until(ExpectedConditions.elementToBeClickable(element));
            logger.debug("Element became clickable: " + getElementDescription(element));
            return clickableElement;
        } catch (Exception e) {
            logger.error("Element did not become clickable within {} seconds: {}",
                    timeoutInSeconds, getElementDescription(element), e);
            throw new AutomationException("Element clickability timeout", e);
        }
    }

    /**
     * Take screenshot of specific element
     */
    public byte[] takeElementScreenshot(WebElement element) {
        try {
            byte[] screenshot = element.getScreenshotAs(OutputType.BYTES);
            logger.debug("Successfully captured screenshot of element: " + getElementDescription(element));
            return screenshot;
        } catch (Exception e) {
            logger.error("Failed to capture screenshot of element: " + getElementDescription(element), e);
            throw new AutomationException("Element screenshot failed", e);
        }
    }

    /**
     * Execute JavaScript on element
     */
    public Object executeJavaScript(String script, WebElement element) {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            Object result = js.executeScript(script, element);
            logger.debug("Successfully executed JavaScript on element: " + getElementDescription(element));
            return result;
        } catch (Exception e) {
            logger.error("Failed to execute JavaScript on element: " + getElementDescription(element), e);
            throw new AutomationException("JavaScript execution failed", e);
        }
    }

    /**
     * Get CSS value from element
     */
    public String getCssValue(WebElement element, String propertyName) {
        try {
            String cssValue = element.getCssValue(propertyName);
            logger.debug("Retrieved CSS property '{}' value '{}' from element: {}",
                    propertyName, cssValue, getElementDescription(element));
            return cssValue;
        } catch (Exception e) {
            logger.error("Failed to get CSS value '{}' from element: {}",
                    propertyName, getElementDescription(element), e);
            throw new AutomationException("Get CSS value operation failed", e);
        }
    }

    /**
     * Send keys to element (including special keys)
     */
    public void sendKeys(WebElement element, CharSequence... keys) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(element));
            element.sendKeys(keys);
            logger.debug("Successfully sent keys to element: " + getElementDescription(element));
        } catch (Exception e) {
            logger.error("Failed to send keys to element: " + getElementDescription(element), e);
            throw new AutomationException("Send keys operation failed", e);
        }
    }

    /**
     * Get element description for logging
     */
    private String getElementDescription(WebElement element) {
        try {
            String tagName = element.getTagName();
            String id = element.getAttribute("id");
            String className = element.getAttribute("class");

            StringBuilder description = new StringBuilder(tagName);
            if (id != null && !id.isEmpty()) {
                description.append("[id='").append(id).append("']");
            }
            if (className != null && !className.isEmpty()) {
                description.append("[class='").append(className).append("']");
            }
            return description.toString();
        } catch (Exception e) {
            return "WebElement";
        }
    }
}