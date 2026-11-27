package com.studentrecords.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Database {

    private static final Properties CONFIG = loadConfiguration();
    private static final String URL = requiredProperty("db.url");
    private static final String USERNAME = requiredProperty("db.username");
    private static final String PASSWORD = CONFIG.getProperty("db.password", "");

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public static void checkConnection() {
        try (Connection connection = getConnection()) {
            // A successful connection confirms that MySQL is ready.
        } catch (SQLException error) {
            throw new RuntimeException(
                    "Cannot connect to MySQL. Check the server and database.properties.",
                    error);
        }
    }

    private static Properties loadConfiguration() {
        Properties config = new Properties();
        try (InputStream input = openConfiguration()) {
            if (input == null) {
                throw new IllegalStateException(
                        "database.properties was not found on the classpath or in "
                                + "src/main/resources.");
            }
            config.load(input);
            return config;
        } catch (IOException error) {
            throw new ExceptionInInitializerError(error);
        }
    }

    private static InputStream openConfiguration() throws IOException {
        InputStream input = Database.class.getClassLoader()
                .getResourceAsStream("database.properties");
        if (input != null) {
            return input;
        }

        Path sourceFile = Path.of("src", "main", "resources", "database.properties");
        return Files.exists(sourceFile) ? Files.newInputStream(sourceFile) : null;
    }

    private static String requiredProperty(String key) {
        String value = CONFIG.getProperty(key, "").trim();
        if (value.isEmpty()) {
            throw new IllegalStateException("Set " + key + " in database.properties.");
        }
        return value;
    }
}
