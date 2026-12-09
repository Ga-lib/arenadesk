package dev.galib.arenadesk.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Currency;
import java.util.Locale;
import java.util.Properties;

/**
 * Settings read from {@code arenadesk.properties} in the working folder (optional).
 * Any value can be overridden with a JVM flag, e.g. {@code -Darenadesk.storage=mysql}.
 */
public final class AppConfig {
    public enum Storage { DEMO, MYSQL }

    private final Properties props = new Properties();

    private AppConfig() {
    }

    public static AppConfig load() {
        AppConfig cfg = new AppConfig();
        Path file = Path.of("arenadesk.properties");
        if (Files.exists(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                cfg.props.load(in);
            } catch (IOException ex) {
                System.err.println("Could not read arenadesk.properties: " + ex.getMessage());
            }
        }
        return cfg;
    }

    private String get(String key, String def) {
        return System.getProperty("arenadesk." + key, props.getProperty(key, def));
    }

    public Storage storage() {
        return "mysql".equalsIgnoreCase(get("storage", "demo")) ? Storage.MYSQL : Storage.DEMO;
    }

    public String dbUrl() {
        return get("db.url", "jdbc:mariadb://localhost:3306/arenadesk?createDatabaseIfNotExist=true");
    }

    public String dbUser() {
        return get("db.user", "root");
    }

    public String dbPassword() {
        return get("db.password", "");
    }

    public String venueName() {
        return get("venue.name", "ArenaDesk Sports Centre");
    }

    public Currency currency() {
        try {
            return Currency.getInstance(get("currency", "USD").toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return Currency.getInstance("USD");
        }
    }

    public boolean darkTheme() {
        return Boolean.parseBoolean(get("theme.dark", "false"));
    }
}
