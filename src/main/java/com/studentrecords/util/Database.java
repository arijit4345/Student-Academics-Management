
package com.studentrecords.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/** Central MySQL connection and schema initialization. */
public final class Database {

    private static final Properties CONFIG = new Properties();

    private static String url;
    private static String username;
    private static String password;

    static {
        try (InputStream input = Database.class.getClassLoader()
                .getResourceAsStream("database.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "database.properties not found in src/main/resources");
            }

            CONFIG.load(input);

            url = CONFIG.getProperty("db.url").trim();
            username = CONFIG.getProperty("db.username").trim();
            password = CONFIG.getProperty("db.password", "");

            Class.forName("com.mysql.cj.jdbc.Driver");

        } catch (Exception e) {
            throw new ExceptionInInitializerError(
                    "Unable to load MySQL configuration: " + e.getMessage());
        }
    }

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /** Creates application tables. The database itself must exist first. */
    public static void initialize() {

        String[] statements = {

                // Student information
                "CREATE TABLE IF NOT EXISTS students (" +
                        "id INT PRIMARY KEY AUTO_INCREMENT, " +
                        "roll_number VARCHAR(30) NOT NULL UNIQUE, " +
                        "name VARCHAR(120) NOT NULL, " +
                        "gender VARCHAR(20), " +
                        "dob VARCHAR(20), " +
                        "email VARCHAR(120), " +
                        "phone VARCHAR(30), " +
                        "address VARCHAR(500), " +
                        "course VARCHAR(100), " +
                        "department VARCHAR(100)" +
                        ") ENGINE=InnoDB",

                // Existing daily attendance table (preserved)
                "CREATE TABLE IF NOT EXISTS attendance (" +
                        "id INT PRIMARY KEY AUTO_INCREMENT, " +
                        "student_id INT NOT NULL, " +
                        "attendance_date DATE NOT NULL, " +
                        "status ENUM('Present','Absent','Late') NOT NULL, " +
                        "UNIQUE KEY uq_student_date(student_id, attendance_date), " +
                        "CONSTRAINT fk_attendance_student " +
                        "FOREIGN KEY(student_id) REFERENCES students(id) " +
                        "ON DELETE CASCADE" +
                        ") ENGINE=InnoDB",

                // New subject-wise attendance summary table
                "CREATE TABLE IF NOT EXISTS subject_attendance (" +
                        "id INT PRIMARY KEY AUTO_INCREMENT, " +
                        "student_id INT NOT NULL, " +
                        "subject VARCHAR(100) NOT NULL, " +
                        "total_classes INT NOT NULL DEFAULT 0, " +
                        "classes_attended INT NOT NULL DEFAULT 0, " +
                        "UNIQUE KEY uq_student_subject(student_id, subject), " +
                        "CONSTRAINT fk_subject_attendance_student " +
                        "FOREIGN KEY(student_id) REFERENCES students(id) " +
                        "ON DELETE CASCADE, " +
                        "CONSTRAINT chk_subject_attendance_counts " +
                        "CHECK (total_classes >= 0 " +
                        "AND classes_attended >= 0 " +
                        "AND classes_attended <= total_classes)" +
                        ") ENGINE=InnoDB",

                // Examination marks
                "CREATE TABLE IF NOT EXISTS marks (" +
                        "id INT PRIMARY KEY AUTO_INCREMENT, " +
                        "student_id INT NOT NULL, " +
                        "subject VARCHAR(100) NOT NULL, " +
                        "exam_name VARCHAR(100) NOT NULL, " +
                        "score DECIMAL(7,2) NOT NULL, " +
                        "max_score DECIMAL(7,2) NOT NULL, " +
                        "CONSTRAINT fk_marks_student " +
                        "FOREIGN KEY(student_id) REFERENCES students(id) " +
                        "ON DELETE CASCADE" +
                        ") ENGINE=InnoDB"
        };

        try (Connection connection = getConnection();
                Statement statement = connection.createStatement()) {

            for (String sql : statements) {
                statement.executeUpdate(sql);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "MySQL initialization failed. Check database name, " +
                            "username, password and that MySQL Server is running. " +
                            "Details: " + e.getMessage(),
                    e);
        }
    }
}
