package com.resumescreener.util;

import com.resumescreener.exception.ConfigurationException;

import java.io.*;
import java.util.Properties;

/**
 * Holds global application configuration loaded from config.properties.
 * Demonstrates: Singleton Pattern, Encapsulation
 */
public class AppConfig {

    private static AppConfig instance;
    private final Properties props = new Properties();

    // Default values used when config file is missing
    private static final String DEFAULT_RESUME_DIR  = "data/resumes";
    private static final String DEFAULT_JOBS_DIR    = "data/jobs";
    private static final String DEFAULT_OUTPUT_DIR  = "output";
    private static final double DEFAULT_THRESHOLD   = 50.0;

    private AppConfig() {
        loadDefaults();
        tryLoadFromFile("config.properties");
    }

    /** Thread-safe lazy singleton. */
    public static synchronized AppConfig getInstance() {
        if (instance == null) instance = new AppConfig();
        return instance;
    }

    private void loadDefaults() {
        props.setProperty("resume.dir",          DEFAULT_RESUME_DIR);
        props.setProperty("jobs.dir",            DEFAULT_JOBS_DIR);
        props.setProperty("output.dir",          DEFAULT_OUTPUT_DIR);
        props.setProperty("shortlist.threshold", String.valueOf(DEFAULT_THRESHOLD));
        props.setProperty("app.name",            "AI Resume Screener");
        props.setProperty("app.version",         "1.0.0");
    }

    private void tryLoadFromFile(String path) {
        try (InputStream in = new FileInputStream(path)) {
            props.load(in);
        } catch (FileNotFoundException e) {
            // Config file is optional — defaults are already loaded
        } catch (IOException e) {
            System.err.println("[AppConfig] Warning: could not read config file: " + e.getMessage());
        }
    }

    public String get(String key) {
        String val = props.getProperty(key);
        if (val == null) throw new ConfigurationException("Missing config key: " + key);
        return val.trim();
    }

    public String get(String key, String defaultValue) {
        return props.getProperty(key, defaultValue).trim();
    }

    public int getInt(String key) {
        try {
            return Integer.parseInt(get(key));
        } catch (NumberFormatException e) {
            throw new ConfigurationException("Config key '" + key + "' is not an integer.");
        }
    }

    public double getDouble(String key) {
        try {
            return Double.parseDouble(get(key));
        } catch (NumberFormatException e) {
            throw new ConfigurationException("Config key '" + key + "' is not a double.");
        }
    }

    public void set(String key, String value) {
        props.setProperty(key, value);
    }

    public void reload() {
        loadDefaults();
        tryLoadFromFile("config.properties");
    }
}
