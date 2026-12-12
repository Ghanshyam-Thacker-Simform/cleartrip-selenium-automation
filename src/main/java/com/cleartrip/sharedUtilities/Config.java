package com.cleartrip.sharedUtilities;

import java.io.*;
import java.util.*;

public final class Config {
    private static final Properties FILE = new Properties();

    static {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            FILE.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load config.properties", e);
        }
    }

    private Config() {}

    // -Dkey wins over the KEY env var, which wins over config.properties
    public static String get(String key) {
        String value = System.getProperty(key);
        if (isSet(value)) return value;
        value = System.getenv(key.replaceAll("([a-z])([A-Z])", "$1_$2").toUpperCase());
        if (isSet(value)) return value;
        return FILE.getProperty(key);
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBool(String key) {
        return Boolean.parseBoolean(get(key));
    }

    // surefire passes "${key}" through as-is when no -D was given
    private static boolean isSet(String value) {
        return value != null && !value.isBlank() && !value.startsWith("${");
    }
}
