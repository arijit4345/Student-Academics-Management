package com.studentrecords.dao;

import com.studentrecords.model.Student;
import com.studentrecords.util.Database;
import java.sql.*;
import java.util.*;

public class StudentDAO {
    private Student map(ResultSet r) throws SQLException {
        return new Student(r.getInt("id"), r.getString("roll_number"), r.getString("name"), r.getString("gender"),
                r.getString("dob"), r.getString("email"), r.getString("phone"), r.getString("address"),
                r.getString("course"), r.getString("department"));
    }

    public List<Student> findAll() throws SQLException {
        List<Student> a = new ArrayList<>();
        try (Connection c = Database.getConnection();
                Statement s = c.createStatement();
                ResultSet r = s.executeQuery("SELECT * FROM students ORDER BY name")) {
            while (r.next())
                a.add(map(r));
        }
        return a;
    }

    public Optional<Student> findById(int id) throws SQLException {
        try (Connection c = Database.getConnection();
                PreparedStatement p = c.prepareStatement("SELECT * FROM students WHERE id=?")) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? Optional.of(map(r)) : Optional.empty();
            }
        }
    }

    public void insert(Student x) throws SQLException {
        String q = "INSERT INTO students(roll_number,name,gender,dob,email,phone,address,course,department) VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(q)) {
            fill(p, x);
            p.executeUpdate();
        }
    }

    public void update(Student x) throws SQLException {
        String q = "UPDATE students SET roll_number=?,name=?,gender=?,dob=?,email=?,phone=?,address=?,course=?,department=? WHERE id=?";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(q)) {
            fill(p, x);
            p.setInt(10, x.getId());
            p.executeUpdate();
        }
    }

    private void fill(PreparedStatement p, Student x) throws SQLException {
        p.setString(1, x.getRollNumber());
        p.setString(2, x.getName());
        p.setString(3, x.getGender());
        p.setString(4, x.getDateOfBirth());
        p.setString(5, x.getEmail());
        p.setString(6, x.getPhone());
        p.setString(7, x.getAddress());
        p.setString(8, x.getCourse());
        p.setString(9, x.getDepartment());
    }

    public void delete(int id) throws SQLException {
        try (Connection c = Database.getConnection();
                PreparedStatement p = c.prepareStatement("DELETE FROM students WHERE id=?")) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }
}
