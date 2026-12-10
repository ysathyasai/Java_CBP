package yieldgrid.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** An immutable, explicit connection target for the opt-in database verification process. */
public final class DisposableDatabaseConfig {
    private static final Pattern ENDPOINT =
            Pattern.compile("jdbc:mysql://127[.]0[.]0[.]1:([1-9][0-9]{0,4})/yieldgrid_test");

    private final String url;
    private final String username;
    private final String password;

    private DisposableDatabaseConfig(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    /** Reads a dedicated test file without using any application defaults or opening a connection. */
    public static DisposableDatabaseConfig load(Path path) throws IOException {
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
        }
        String url = required(properties, "db.url");
        Matcher match = ENDPOINT.matcher(url);
        if (!match.matches() || Integer.parseInt(match.group(1)) > 65535) {
            throw new IllegalArgumentException("Expected a single 127.0.0.1 endpoint with an explicit port and yieldgrid_test schema.");
        }
        return new DisposableDatabaseConfig(url, required(properties, "db.username"), required(properties, "db.password"));
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing verification property: " + key);
        }
        return value;
    }

    public String getUrl() {
        return url;
    }

    Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}
