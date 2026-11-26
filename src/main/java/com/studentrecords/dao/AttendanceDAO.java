
package com.studentrecords.dao;

import com.studentrecords.util.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    // Save or update subject-wise attendance
    public void save(int sid, String subject, int totalClasses,
            int classesAttended) throws SQLException {

        if (subject == null || subject.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject cannot be empty.");
        }

        if (totalClasses < 0 || classesAttended < 0
                || classesAttended > totalClasses) {
            throw new IllegalArgumentException(
                    "Invalid attendance counts. Classes attended cannot exceed total classes.");
        }

        String q = "INSERT INTO subject_attendance " +
                "(student_id, subject, total_classes, classes_attended) " +
                "VALUES (?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "total_classes = VALUES(total_classes), " +
                "classes_attended = VALUES(classes_attended)";

        try (Connection c = Database.getConnection();
                PreparedStatement p = c.prepareStatement(q)) {

            p.setInt(1, sid);
            p.setString(2, subject.trim());
            p.setInt(3, totalClasses);
            p.setInt(4, classesAttended);

            p.executeUpdate();
        }
    }

    // Retrieve attendance for every subject of a student
    public List<AttendanceSummary> findByStudent(int sid)
            throws SQLException {

        List<AttendanceSummary> summaries = new ArrayList<>();

        String q = "SELECT subject, total_classes, classes_attended " +
                "FROM subject_attendance " +
                "WHERE student_id = ? ORDER BY subject";

        try (Connection c = Database.getConnection();
                PreparedStatement p = c.prepareStatement(q)) {

            p.setInt(1, sid);

            try (ResultSet r = p.executeQuery()) {

                while (r.next()) {

                    int total = r.getInt("total_classes");
                    int attended = r.getInt("classes_attended");
                    int absent = total - attended;

                    double percentage = total == 0
                            ? 0.0
                            : attended * 100.0 / total;

                    boolean eligible = total > 0 && percentage >= 75.0;

                    summaries.add(new AttendanceSummary(
                            r.getString("subject"),
                            total,
                            attended,
                            absent,
                            percentage,
                            eligible));
                }
            }
        }

        return summaries;
    }

    // Retrieve attendance for one particular subject
    public AttendanceSummary getAttendanceSummary(int sid, String subject)
            throws SQLException {

        String q = "SELECT subject, total_classes, classes_attended " +
                "FROM subject_attendance " +
                "WHERE student_id = ? AND subject = ?";

        try (Connection c = Database.getConnection();
                PreparedStatement p = c.prepareStatement(q)) {

            p.setInt(1, sid);
            p.setString(2, subject);

            try (ResultSet r = p.executeQuery()) {

                if (r.next()) {

                    int total = r.getInt("total_classes");
                    int attended = r.getInt("classes_attended");
                    int absent = total - attended;

                    double percentage = total == 0
                            ? 0.0
                            : attended * 100.0 / total;

                    boolean eligible = total > 0 && percentage >= 75.0;

                    return new AttendanceSummary(
                            r.getString("subject"),
                            total,
                            attended,
                            absent,
                            percentage,
                            eligible);
                }
            }
        }

        return new AttendanceSummary(
                subject, 0, 0, 0, 0.0, false);
    }

    // Calculate overall attendance percentage across all subjects
    public double percentage(int sid) throws SQLException {

        String q = "SELECT " +
                "COALESCE(SUM(total_classes), 0) AS total, " +
                "COALESCE(SUM(classes_attended), 0) AS attended " +
                "FROM subject_attendance WHERE student_id = ?";

        try (Connection c = Database.getConnection();
                PreparedStatement p = c.prepareStatement(q)) {

            p.setInt(1, sid);

            try (ResultSet r = p.executeQuery()) {

                if (r.next()) {

                    int total = r.getInt("total");
                    int attended = r.getInt("attended");

                    if (total == 0) {
                        return 0.0;
                    }

                    return attended * 100.0 / total;
                }
            }
        }

        return 0.0;
    }

    // Attendance summary model
    public static class AttendanceSummary {

        private final String subject;
        private final int totalClasses;
        private final int classesAttended;
        private final int classesAbsent;
        private final double percentage;
        private final boolean eligible;

        public AttendanceSummary(String subject, int totalClasses,
                int classesAttended, int classesAbsent,
                double percentage, boolean eligible) {

            this.subject = subject;
            this.totalClasses = totalClasses;
            this.classesAttended = classesAttended;
            this.classesAbsent = classesAbsent;
            this.percentage = percentage;
            this.eligible = eligible;
        }

        public String getSubject() {
            return subject;
        }

        public int getTotalClasses() {
            return totalClasses;
        }

        public int getClassesAttended() {
            return classesAttended;
        }

        public int getClassesAbsent() {
            return classesAbsent;
        }

        public double getPercentage() {
            return percentage;
        }

        public boolean isEligible() {
            return eligible;
        }
    }
}
