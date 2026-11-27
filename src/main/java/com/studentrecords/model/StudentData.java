package com.studentrecords.model;

import com.studentrecords.model.Student;
import com.studentrecords.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentData {

    private static final String COLUMNS =
            "id, roll_number, name, gender, dob, email, phone, address, course, department";

    public List<Student> findAll() throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT " + COLUMNS + " FROM students ORDER BY name";

        try (Connection connection = Database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(sql)) {
            while (results.next()) {
                students.add(readStudent(results));
            }
        }
        return students;
    }

    public Optional<Student> findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM students WHERE id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            try (ResultSet results = statement.executeQuery()) {
                return results.next()
                        ? Optional.of(readStudent(results))
                        : Optional.empty();
            }
        }
    }

    public void insert(Student student) throws SQLException {
        String sql = "INSERT INTO students "
                + "(roll_number, name, gender, dob, email, phone, address, course, department) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            fillStudent(statement, student);
            statement.executeUpdate();
        }
    }

    public void update(Student student) throws SQLException {
        String sql = "UPDATE students SET roll_number = ?, name = ?, gender = ?, dob = ?, "
                + "email = ?, phone = ?, address = ?, course = ?, department = ? WHERE id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            fillStudent(statement, student);
            statement.setInt(10, student.getId());
            statement.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM students WHERE id = ?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    private Student readStudent(ResultSet results) throws SQLException {
        return new Student(
                results.getInt("id"),
                results.getString("roll_number"),
                results.getString("name"),
                results.getString("gender"),
                results.getString("dob"),
                results.getString("email"),
                results.getString("phone"),
                results.getString("address"),
                results.getString("course"),
                results.getString("department"));
    }

    private void fillStudent(PreparedStatement statement, Student student)
            throws SQLException {
        statement.setString(1, student.getRollNumber());
        statement.setString(2, student.getName());
        statement.setString(3, student.getGender());
        statement.setString(4, student.getDateOfBirth());
        statement.setString(5, student.getEmail());
        statement.setString(6, student.getPhone());
        statement.setString(7, student.getAddress());
        statement.setString(8, student.getCourse());
        statement.setString(9, student.getDepartment());
    }
}
