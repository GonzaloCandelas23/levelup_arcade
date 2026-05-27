package config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigLoader {
    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = new Properties();
    private static boolean loaded = false;

    private ConfigLoader() {
    }

    public static void load() {
        if (loaded) {
            return;
        }

        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            PROPERTIES.load(input);
            loaded = true;
        } catch (IOException e) {
            throw new RuntimeException("No se pudo leer el archivo config.properties", e);
        }
    }

    public static String get(String key) {
        if (!loaded) {
            load();
        }
        return PROPERTIES.getProperty(key);
    }

    public static String get(String key, String defaultValue) {
        if (!loaded) {
            load();
        }
        return PROPERTIES.getProperty(key, defaultValue);
    }
}
