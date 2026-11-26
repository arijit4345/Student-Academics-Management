package com.studentrecords.dao;

import com.studentrecords.model.Mark;
import com.studentrecords.util.Database;
import java.sql.*;
import java.util.*;

public class MarkDAO {
    public void insert(int sid, String subject, String exam, double score, double max) throws SQLException {
        try (Connection c = Database.getConnection();
                PreparedStatement p = c.prepareStatement(
                        "INSERT INTO marks(student_id,subject,exam_name,score,max_score) VALUES(?,?,?,?,?)")) {
            p.setInt(1, sid);
            p.setString(2, subject);
            p.setString(3, exam);
            p.setDouble(4, score);
            p.setDouble(5, max);
            p.executeUpdate();
        }
    }

    public List<Mark> findByStudent(int sid) throws SQLException {
        List<Mark> a = new ArrayList<>();
        try (Connection c = Database.getConnection();
                PreparedStatement p = c
                        .prepareStatement("SELECT * FROM marks WHERE student_id=? ORDER BY exam_name,subject")) {
            p.setInt(1, sid);
            try (ResultSet r = p.executeQuery()) {
                while (r.next())
                    a.add(new Mark(r.getInt("id"), sid, r.getString("subject"), r.getString("exam_name"),
                            r.getDouble("score"), r.getDouble("max_score")));
            }
        }
        return a;
    }

    public double averagePercentage(int sid) throws SQLException {
        try (Connection c = Database.getConnection();
                PreparedStatement p = c
                        .prepareStatement("SELECT SUM(score),SUM(max_score) FROM marks WHERE student_id=?")) {
            p.setInt(1, sid);
            try (ResultSet r = p.executeQuery()) {
                if (r.next() && r.getDouble(2) > 0)
                    return r.getDouble(1) * 100 / r.getDouble(2);
            }
        }
        return 0;
    }
}
