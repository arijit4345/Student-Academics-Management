package com.studentrecords.model;

import com.studentrecords.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AttendanceData {

    public void save(int studentId, String subject, int totalClasses,
                     int classesAttended) throws SQLException {
        if (subject == null || subject.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject cannot be empty.");
        }
        if (totalClasses < 0 || classesAttended < 0 || classesAttended > totalClasses) {
            throw new IllegalArgumentException("Invalid attendance counts.");
        }

        String sql = "INSERT INTO subject_attendance "
                + "(student_id, subject, total_classes, classes_attended) "
                + "VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE total_classes = VALUES(total_classes), "
                + "classes_attended = VALUES(classes_attended)";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            statement.setString(2, subject.trim());
            statement.setInt(3, totalClasses);
            statement.setInt(4, classesAttended);
            statement.executeUpdate();
        }
    }

    public List<AttendanceSummary> findByStudent(int studentId) throws SQLException {
        String sql = "SELECT subject, total_classes, classes_attended "
                + "FROM subject_attendance WHERE student_id = ? ORDER BY subject";
        List<AttendanceSummary> summaries = new ArrayList<>();

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);

            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    summaries.add(new AttendanceSummary(
                            results.getString("subject"),
                            results.getInt("total_classes"),
                            results.getInt("classes_attended")));
                }
            }
        }
        return summaries;
    }

    public double percentage(int studentId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_classes), 0), "
                + "COALESCE(SUM(classes_attended), 0) "
                + "FROM subject_attendance WHERE student_id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);

            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    int total = results.getInt(1);
                    return total == 0 ? 0 : results.getInt(2) * 100.0 / total;
                }
            }
        }
        return 0;
    }

    public record AttendanceSummary(String subject, int totalClasses,
                                    int classesAttended) {
        public int classesAbsent() {
            return totalClasses - classesAttended;
        }

        public double percentage() {
            return totalClasses == 0 ? 0 : classesAttended * 100.0 / totalClasses;
        }

        public boolean eligible() {
            return totalClasses > 0 && percentage() >= 75;
        }
    }
}
