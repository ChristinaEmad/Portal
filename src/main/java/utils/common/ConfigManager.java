package utils.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Central configuration manager to handle environment-specific properties
 * This class uses ThreadLocal for thread safety in parallel test execution
 */
public class ConfigManager {
    private static final Logger log = LoggerFactory.getLogger(ConfigManager.class);
    private static final ThreadLocal<Properties> properties = ThreadLocal.withInitial(Properties::new);
    private static final String DEFAULT_CONFIG_PATH = "src/main/resources/config/";
    private static Env environment;
    private static final ThreadLocal<ConfigManager> instance = ThreadLocal.withInitial(ConfigManager::new);

    public ConfigManager() {
        environment = Env.valueOf(System.getProperty("env", Env.test.toString()));
        loadProperties();
    }

    public static ConfigManager getInstance() {
        return instance.get();
    }

    public static String getEnvironment() {
        return environment.toString();
    }

    public void setEnvironment(String env) {
        environment = Env.valueOf(env.toUpperCase());
        loadProperties();
    }

    public String getProperty(String key) {
        return properties.get().getProperty(key);
    }

    public void loadProperties() {
        try {
            // Load base properties
            Properties baseProps = new Properties();
            baseProps.load(new FileInputStream(DEFAULT_CONFIG_PATH + environment + ".properties"));
            properties.get().putAll(baseProps);

            // Load environment-specific properties
            Properties envProps = new Properties();
            String envFile = DEFAULT_CONFIG_PATH + environment.name().toLowerCase() + ".properties";
            envProps.load(new FileInputStream(envFile));

            // Environment-specific properties override base properties
            properties.get().putAll(envProps);

            log.info("Loaded configuration for environment: {}", environment);
        } catch (IOException e) {
            log.error("Failed to load properties: {}", e.getMessage());
            throw new RuntimeException("Failed to load properties", e);
        }
    }

    public String getProperty(String key, String defaultValue) {
        return properties.get().getProperty(key, defaultValue);
    }

    public int getIntProperty(String key, int defaultValue) {
        String value = getProperty(key);
        try {
            return value != null ? Integer.parseInt(value) : defaultValue;
        } catch (NumberFormatException e) {
            log.warn("Invalid integer for property {}: {}", key, value);
            return defaultValue;
        }
    }

    public boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = getProperty(key);
        return value != null ? Boolean.parseBoolean(value) : defaultValue;
    }

    public void cleanup() {
        instance.remove();
        properties.remove();
    }

    public enum Env {prod, staging, dev,test}
} 