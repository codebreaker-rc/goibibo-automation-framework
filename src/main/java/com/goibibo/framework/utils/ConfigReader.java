package com.goibibo.framework.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static final String DEFAULT_CONFIG = "config/config.properties";
    private static final Properties properties = new Properties();
    private static boolean loaded = false;

    public static void loadProperties() {
        loadProperties(DEFAULT_CONFIG);
    }

    public static void loadProperties(String fileName) {
        if (loaded && fileName.equals(DEFAULT_CONFIG)) {
            return;
        }
        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream(fileName)) {
            if (input == null) {
                throw new IOException("Configuration file not found: " + fileName);
            }
            properties.clear();
            properties.load(input);
            loaded = true;
            log.info("Loaded configuration from {}", fileName);
        } catch (IOException e) {
            log.error("Failed to load configuration from {}", fileName, e);
            throw new RuntimeException(e);
        }
    }

    public static String getProperty(String key) {
        String env = System.getenv(key);
        if (env != null && !env.isEmpty()) {
            return env;
        }
        return properties.getProperty(key);
    }

    public static String getProperty(String key, String defaultValue) {
        String value = getProperty(key);
        return (value != null && !value.trim().isEmpty()) ? value : defaultValue;
    }

    public static int getIntProperty(String key, int defaultValue) {
        try {
            return Integer.parseInt(getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = getProperty(key);
        return value != null ? Boolean.parseBoolean(value) : defaultValue;
    }
}
