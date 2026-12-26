package com.iamshaibaz.api.config;

import java.io.InputStream;
import java.util.Properties;

/**
 * Central, read-only access to configuration.
 *
 * <p>Resolution order for any key (highest priority first):
 * <ol>
 *   <li>JVM system property — e.g. {@code -Dbase.uri=...}</li>
 *   <li>Environment variable — the key in UPPER_SNAKE_CASE, e.g. {@code BASE_URI}</li>
 *   <li>{@code config.properties} on the test classpath</li>
 * </ol>
 *
 * This makes the base URI (and everything else) configurable per the assignment
 * requirement without recompiling — handy for pointing the suite at a different
 * environment in CI.
 */
public final class ConfigManager {

    private static final Properties FILE_PROPS = load();

    private ConfigManager() {
    }

    private static Properties load() {
        Properties props = new Properties();
        try (InputStream in = ConfigManager.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Unable to load config.properties", e);
        }
        return props;
    }

    /** Returns the value for {@code key}, or throws if it is not defined anywhere. */
    public static String get(String key) {
        String value = resolve(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required configuration: " + key);
        }
        return value.trim();
    }

    /** Returns the value for {@code key}, or {@code defaultValue} when unset. */
    public static String get(String key, String defaultValue) {
        String value = resolve(key);
        return (value == null || value.isBlank()) ? defaultValue : value.trim();
    }

    public static int getInt(String key, int defaultValue) {
        String value = resolve(key);
        return (value == null || value.isBlank()) ? defaultValue : Integer.parseInt(value.trim());
    }

    private static String resolve(String key) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isBlank()) {
            return sysProp;
        }
        String env = System.getenv(toEnvKey(key));
        if (env != null && !env.isBlank()) {
            return env;
        }
        return FILE_PROPS.getProperty(key);
    }

    private static String toEnvKey(String key) {
        return key.toUpperCase().replace('.', '_');
    }

    // Convenience accessors used across the suite -----------------------------

    public static String baseUri() {
        return get("base.uri");
    }

    public static String authUsername() {
        return get("auth.username");
    }

    public static String authPassword() {
        return get("auth.password");
    }

    public static int httpTimeoutMs() {
        return getInt("http.timeout.ms", 30000);
    }
}
