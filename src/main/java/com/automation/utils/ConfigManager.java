package com.automation.utils;

import com.automation.exceptions.AutomationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigManager {

    private static final Logger logger = LogManager.getLogger(ConfigManager.class);
    private static ConfigManager instance;
    private Properties properties;

    private static final String DEFAULT_CONFIG_FILE = "config.properties";
    private static final String ENV_CONFIG_PREFIX = "config.";

    private ConfigManager() {
        loadProperties();
    }

    public static synchronized ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }

    /**
     * Load properties from multiple sources with priority order:
     * 1. System properties (highest priority)
     * 2. Environment variables
     * 3. Configuration files
     */
    private void loadProperties() {
        properties = new Properties();

        try {
            // Load from default config file
            loadFromConfigFile(DEFAULT_CONFIG_FILE);

            // Load from environment-specific config file if specified
            String environment = System.getProperty("test.environment", System.getenv("TEST_ENVIRONMENT"));
            if (environment != null) {
                String envConfigFile = "config." + environment.toLowerCase() + ".properties";
                loadFromConfigFile(envConfigFile);
            }

            // Load from custom config file if specified
            String customConfigFile = System.getProperty("config.file", System.getenv("CONFIG_FILE"));
            if (customConfigFile != null) {
                loadFromConfigFile(customConfigFile);
            }

            // Override with environment variables
            loadFromEnvironmentVariables();

            // Override with system properties (highest priority)
            loadFromSystemProperties();

            logger.info("Configuration loaded successfully from multiple sources");
            logConfigurationSummary();

        } catch (Exception e) {
            logger.error("Failed to load configuration", e);
            throw new AutomationException("Configuration loading failed", e);
        }
    }

    /**
     * Load properties from a config file
     */
    private void loadFromConfigFile(String fileName) {
        try {
            // Try to load from classpath first
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream(fileName);

            if (inputStream != null) {
                properties.load(inputStream);
                logger.debug("Loaded configuration from classpath: {}", fileName);
                inputStream.close();
                return;
            }

            // Try to load from file system
            try (FileInputStream fileInputStream = new FileInputStream(fileName)) {
                properties.load(fileInputStream);
                logger.debug("Loaded configuration from file system: {}", fileName);
            }

        } catch (IOException e) {
            logger.debug("Configuration file not found or not readable: {}", fileName);
        }
    }

    /**
     * Load configuration from environment variables
     * Environment variables should be prefixed with 'config.'
     */
    private void loadFromEnvironmentVariables() {
        int envCount = 0;
        for (String key : System.getenv().keySet()) {
            if (key.startsWith(ENV_CONFIG_PREFIX)) {
                String propertyKey = key.substring(ENV_CONFIG_PREFIX.length()).toLowerCase().replace('_', '.');
                String propertyValue = System.getenv(key);
                properties.setProperty(propertyKey, propertyValue);
                envCount++;
            }
        }
        if (envCount > 0) {
            logger.debug("Loaded {} configuration properties from environment variables", envCount);
        }
    }

    /**
     * Load configuration from system properties
     */
    private void loadFromSystemProperties() {
        int sysCount = 0;
        for (String key : System.getProperties().stringPropertyNames()) {
            String value = System.getProperty(key);
            properties.setProperty(key, value);
            sysCount++;
        }
        logger.debug("Loaded {} system properties", sysCount);
    }

    /**
     * Get property value as string
     */
    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    /**
     * Get property value with default
     */
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * Get property value as integer
     */
    public int getIntProperty(String key, int defaultValue) {
        try {
            String value = properties.getProperty(key);
            return value != null ? Integer.parseInt(value) : defaultValue;
        } catch (NumberFormatException e) {
            logger.warn("Invalid integer value for property '{}': {}. Using default: {}",
                    key, properties.getProperty(key), defaultValue);
            return defaultValue;
        }
    }

    /**
     * Get property value as boolean
     */
    public boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }

    /**
     * Get property value as long
     */
    public long getLongProperty(String key, long defaultValue) {
        try {
            String value = properties.getProperty(key);
            return value != null ? Long.parseLong(value) : defaultValue;
        } catch (NumberFormatException e) {
            logger.warn("Invalid long value for property '{}': {}. Using default: {}",
                    key, properties.getProperty(key), defaultValue);
            return defaultValue;
        }
    }

    /**
     * Get property value as double
     */
    public double getDoubleProperty(String key, double defaultValue) {
        try {
            String value = properties.getProperty(key);
            return value != null ? Double.parseDouble(value) : defaultValue;
        } catch (NumberFormatException e) {
            logger.warn("Invalid double value for property '{}': {}. Using default: {}",
                    key, properties.getProperty(key), defaultValue);
            return defaultValue;
        }
    }

    /**
     * Set property value
     */
    public void setProperty(String key, String value) {
        properties.setProperty(key, value);
        logger.debug("Property set: {} = {}", key, value);
    }

    /**
     * Check if property exists
     */
    public boolean hasProperty(String key) {
        return properties.containsKey(key);
    }

    /**
     * Get all property keys
     */
    public java.util.Set<String> getAllKeys() {
        return properties.stringPropertyNames();
    }

    /**
     * Get properties with specific prefix
     */
    public Properties getPropertiesWithPrefix(String prefix) {
        Properties filteredProperties = new Properties();
        for (String key : properties.stringPropertyNames()) {
            if (key.startsWith(prefix)) {
                filteredProperties.setProperty(key, properties.getProperty(key));
            }
        }
        return filteredProperties;
    }

    /**
     * Remove property
     */
    public void removeProperty(String key) {
        properties.remove(key);
        logger.debug("Property removed: {}", key);
    }

    /**
     * Clear all properties
     */
    public void clearProperties() {
        properties.clear();
        logger.debug("All properties cleared");
    }

    /**
     * Reload configuration
     */
    public void reload() {
        logger.info("Reloading configuration...");
        properties.clear();
        loadProperties();
    }

    /**
     * Get configuration as Properties object
     */
    public Properties getProperties() {
        return new Properties(properties);
    }

    /**
     * Log configuration summary (without sensitive data)
     */
    private void logConfigurationSummary() {
        if (logger.isDebugEnabled()) {
            logger.debug("Configuration Summary:");
            logger.debug("Total properties loaded: {}", properties.size());

            // Log non-sensitive properties
            for (String key : properties.stringPropertyNames()) {
                if (!isSensitiveProperty(key)) {
                    logger.debug("  {} = {}", key, properties.getProperty(key));
                }
            }
        }
    }

    /**
     * Check if property contains sensitive data
     */
    private boolean isSensitiveProperty(String key) {
        String lowerKey = key.toLowerCase();
        return lowerKey.contains("password") ||
                lowerKey.contains("secret") ||
                lowerKey.contains("token") ||
                lowerKey.contains("key") ||
                lowerKey.contains("credential");
    }

    /**
     * Validate required properties
     */
    public void validateRequiredProperties(String... requiredKeys) {
        java.util.List<String> missingKeys = new java.util.ArrayList<>();

        for (String key : requiredKeys) {
            if (!hasProperty(key) || getProperty(key).trim().isEmpty()) {
                missingKeys.add(key);
            }
        }

        if (!missingKeys.isEmpty()) {
            String message = "Missing required configuration properties: " + missingKeys;
            logger.error(message);
            throw new AutomationException(message);
        }

        logger.info("All required properties are present");
    }

    /**
     * Get configuration value with type conversion
     */
    @SuppressWarnings("unchecked")
    public <T> T getProperty(String key, Class<T> type, T defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            return defaultValue;
        }

        try {
            if (type == String.class) {
                return (T) value;
            } else if (type == Integer.class || type == int.class) {
                return (T) Integer.valueOf(value);
            } else if (type == Boolean.class || type == boolean.class) {
                return (T) Boolean.valueOf(value);
            } else if (type == Long.class || type == long.class) {
                return (T) Long.valueOf(value);
            } else if (type == Double.class || type == double.class) {
                return (T) Double.valueOf(value);
            } else if (type == Float.class || type == float.class) {
                return (T) Float.valueOf(value);
            } else {
                logger.warn("Unsupported type for property conversion: {}. Returning default value.", type);
                return defaultValue;
            }
        } catch (Exception e) {
            logger.warn("Failed to convert property '{}' to type {}. Using default value.", key, type, e);
            return defaultValue;
        }
    }
}