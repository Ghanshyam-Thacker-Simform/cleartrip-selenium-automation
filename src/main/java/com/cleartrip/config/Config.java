package com.cleartrip.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Resolution order: -D system property, environment variable, config.properties. */
public final class Config {
    private static final Properties FILE = new Properties();

    static {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) FILE.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load config.properties", e);
        }
    }

    private Config() {}

    public static String get(String key) {
        String v = System.getProperty(key);
        if (isSet(v)) return v;
        v = System.getenv(key.replaceAll("([a-z])([A-Z])", "$1_$2").replace('.', '_').toUpperCase());
        if (isSet(v)) return v;
        return FILE.getProperty(key);
    }

    public static int getInt(String key) { return Integer.parseInt(get(key)); }

    public static boolean getBool(String key) { return Boolean.parseBoolean(get(key)); }

    // Surefire passes unresolved "${x}" literals when the -D is absent; treat those as unset.
    private static boolean isSet(String v) { return v != null && !v.isBlank() && !v.startsWith("${"); }
}
