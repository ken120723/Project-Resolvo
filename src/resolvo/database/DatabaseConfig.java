package resolvo.database;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public final class DatabaseConfig {

    private static final String CONFIG_FILE = "database.properties";
    private static final Properties PROPERTIES = loadProperties();

    private DatabaseConfig() {
    }

    public static String getUrl() {
        return getRequiredValue("db.url", "RESOLVO_DB_URL");
    }

    public static String getUser() {
        return getRequiredValue("db.user", "RESOLVO_DB_USER");
    }

    public static String getPassword() {
        return getRequiredValue("db.password", "RESOLVO_DB_PASSWORD");
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();

        try (FileInputStream input = new FileInputStream(CONFIG_FILE)) {
            properties.load(input);
        } catch (IOException ignored) {
            // Environment variables can be used instead of a local config file.
        }

        return properties;
    }

    private static String getRequiredValue(String propertyName, String environmentName) {
        String value = System.getProperty(propertyName);

        if (value == null || value.isBlank()) {
            value = System.getenv(environmentName);
        }

        if (value == null || value.isBlank()) {
            value = PROPERTIES.getProperty(propertyName);
        }

        if (value == null) {
            throw new IllegalStateException(
                "Database configuration is missing. Copy "
                + "database.properties.example to database.properties "
                + "or set " + environmentName + "."
            );
        }

        return value;
    }
}
