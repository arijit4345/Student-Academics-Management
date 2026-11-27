package com.studentrecords.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public final class Database {

    private static final Properties CONFIG = loadConfiguration();
    private static final String URL = requiredProperty("db.url");
    private static final String USERNAME = requiredProperty("db.username");
    private static final String PASSWORD = CONFIG.getProperty("db.password", "");

    private static final String[] CREATE_TABLES = {
            """
            CREATE TABLE IF NOT EXISTS students (
                id INT PRIMARY KEY AUTO_INCREMENT,
                roll_number VARCHAR(30) NOT NULL UNIQUE,
                name VARCHAR(120) NOT NULL,
                gender VARCHAR(20),
                dob VARCHAR(20),
                email VARCHAR(120),
                phone VARCHAR(30),
                address VARCHAR(500),
                course VARCHAR(100),
                department VARCHAR(100)
            ) ENGINE=InnoDB
            """,
            """
            CREATE TABLE IF NOT EXISTS subject_attendance (
                id INT PRIMARY KEY AUTO_INCREMENT,
                student_id INT NOT NULL,
                subject VARCHAR(100) NOT NULL,
                total_classes INT NOT NULL DEFAULT 0,
                classes_attended INT NOT NULL DEFAULT 0,
                UNIQUE KEY uq_student_subject(student_id, subject),
                CONSTRAINT fk_subject_attendance_student
                    FOREIGN KEY(student_id) REFERENCES students(id) ON DELETE CASCADE,
                CONSTRAINT chk_subject_attendance_counts
                    CHECK (total_classes >= 0 AND classes_attended >= 0
                           AND classes_attended <= total_classes)
            ) ENGINE=InnoDB
            """,
            """
            CREATE TABLE IF NOT EXISTS marks (
                id INT PRIMARY KEY AUTO_INCREMENT,
                student_id INT NOT NULL,
                subject VARCHAR(100) NOT NULL,
                exam_name VARCHAR(100) NOT NULL,
                score DECIMAL(7,2) NOT NULL,
                max_score DECIMAL(7,2) NOT NULL,
                CONSTRAINT fk_marks_student
                    FOREIGN KEY(student_id) REFERENCES students(id) ON DELETE CASCADE
            ) ENGINE=InnoDB
            """
    };

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public static void initialize() {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            for (String sql : CREATE_TABLES) {
                statement.executeUpdate(sql);
            }
        } catch (SQLException error) {
            throw new RuntimeException(
                    "MySQL initialization failed. Check the database name, "
                            + "credentials and server status. Details: " + error.getMessage(),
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
