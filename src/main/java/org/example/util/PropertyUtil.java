package org.example.util;

import java.io.InputStream;
import java.util.Properties;

public class PropertyUtil {

    private static final Properties properties = new Properties();

    static {
        try (InputStream input = PropertyUtil.class
                .getClassLoader()
                .getResourceAsStream("db.properties")) {

            if (input == null) {
                throw new RuntimeException("db.properties file not found");
            }

            properties.load(input);

        } catch (Exception e) {
            throw new RuntimeException("Unable to load database properties", e);
        }
    }

    public static String getPropertyString(String key) {
        return properties.getProperty(key);
    }
}

