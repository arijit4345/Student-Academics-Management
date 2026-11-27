package com.studentrecords.model;

import com.studentrecords.model.Mark;
import com.studentrecords.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MarkData {

    public void insert(int studentId, String subject, String exam,
                       double score, double maximum) throws SQLException {
        String sql = "INSERT INTO marks "
                + "(student_id, subject, exam_name, score, max_score) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            statement.setString(2, subject);
            statement.setString(3, exam);
            statement.setDouble(4, score);
            statement.setDouble(5, maximum);
            statement.executeUpdate();
        }
    }

    public List<Mark> findByStudent(int studentId) throws SQLException {
        String sql = "SELECT id, subject, exam_name, score, max_score "
                + "FROM marks WHERE student_id = ? ORDER BY exam_name, subject";
        List<Mark> marks = new ArrayList<>();

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);

            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    marks.add(new Mark(
                            results.getInt("id"),
                            studentId,
                            results.getString("subject"),
                            results.getString("exam_name"),
                            results.getDouble("score"),
                            results.getDouble("max_score")));
                }
            }
        }
        return marks;
    }
}
