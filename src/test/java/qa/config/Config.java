package qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class Config {
    private static final Properties DEFAULTS = new Properties();
    static {
        try (InputStream stream = Config.class.getResourceAsStream("/config.properties")) {
            if (stream == null) throw new IllegalStateException("config.properties not found");
            DEFAULTS.load(stream);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }
    private Config() {}
    public static String get(String key) {
        return System.getProperty(key, DEFAULTS.getProperty(key, "")).trim();
    }
    public static int seconds(String key) {
        int value = Integer.parseInt(get(key));
        if (value <= 0) throw new IllegalArgumentException(key + " must be positive");
        return value;
    }
    public static boolean flag(String key) {
        return Boolean.parseBoolean(get(key));
    }
}
