package util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnector {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/G15_consign";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";
    private static final Properties FILE_PROPS = loadFileProps();

    public static Connection getConnection() throws SQLException {
        String url = value("db.url", "MYSQL_URL", DEFAULT_URL);
        String user = value("db.user", "MYSQL_USER", DEFAULT_USER);
        String password = value("db.password", "MYSQL_PASSWORD", DEFAULT_PASSWORD);

        if (user == null || user.isBlank()) {
            throw new SQLException("Database user is missing. Set db.user in db.properties or MYSQL_USER.");
        }

        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new SQLException("Cannot connect to database (" + url + " as " + user + "): "
                    + e.getMessage() + ". Check db.properties / MySQL server / demo DB setup.", e);
        }
    }

    private static String value(String fileKey, String envKey, String fallback) {
        String env = System.getenv(envKey);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        String file = FILE_PROPS.getProperty(fileKey);
        if (file != null && !file.isBlank()) {
            return file.trim();
        }
        return fallback;
    }

    private static Properties loadFileProps() {
        Properties props = new Properties();
        Path local = Path.of("db.properties");
        if (Files.exists(local)) {
            try (InputStream in = Files.newInputStream(local)) {
                props.load(in);
                return props;
            } catch (IOException ignored) {
                // fall through to classpath
            }
        }
        try (InputStream in = DBConnector.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException ignored) {
            // defaults/env will be used
        }
        return props;
    }
}
