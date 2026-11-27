package com.studentrecords.controller;

import com.studentrecords.model.Student;
import com.studentrecords.model.StudentData;
import com.studentrecords.view.StudentPanel;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;

public class StudentController {

    private final StudentData students;
    private final StudentPanel view;
    private int selectedId = -1;

    public StudentController(StudentData students, StudentPanel view) {
        this.students = students;
        this.view = view;

        view.add.addActionListener(event -> save(false));
        view.update.addActionListener(event -> save(true));
        view.delete.addActionListener(event -> delete());
        view.clear.addActionListener(event -> clearForm());
        view.table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && view.table.getSelectedRow() >= 0) {
                loadSelected();
            }
        });

        refresh();
    }

    private Student readForm() {
        String rollNumber = view.roll.getText().trim();
        String name = view.name.getText().trim();

        if (rollNumber.isEmpty() || name.isEmpty()) {
            throw new IllegalArgumentException("Roll number and name are required.");
        }

        return new Student(
                selectedId,
                rollNumber,
                name,
                (String) view.gender.getSelectedItem(),
                view.dob.getText().trim(),
                view.email.getText().trim(),
                view.phone.getText().trim(),
                view.address.getText().trim(),
                view.course.getText().trim(),
                view.department.getText().trim());
    }

    private void save(boolean update) {
        try {
            Student student = readForm();
            if (update) {
                if (selectedId < 0) {
                    throw new IllegalArgumentException("Select a student from the table first.");
                }
                students.update(student);
            } else {
                students.insert(student);
            }

            clearForm();
            refresh();
            JOptionPane.showMessageDialog(view,
                    update ? "Student updated." : "Student registered.");
        } catch (Exception error) {
            showError(error);
        }
    }

    private void delete() {
        int row = view.table.getSelectedRow();
        if (row < 0) {
            showError(new IllegalArgumentException("Select a student first."));
            return;
        }

        int modelRow = view.table.convertRowIndexToModel(row);
        int id = (int) view.table.getModel().getValueAt(modelRow, 0);
        int choice = JOptionPane.showConfirmDialog(
                view,
                "Delete this student and their academic records?",
                "Confirm",
                JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            students.delete(id);
            clearForm();
            refresh();
        } catch (Exception error) {
            showError(error);
        }
    }

    private void loadSelected() {
        int row = view.table.convertRowIndexToModel(view.table.getSelectedRow());
        selectedId = (int) view.table.getModel().getValueAt(row, 0);

        try {
            Student student = students.findById(selectedId).orElseThrow();
            view.roll.setText(student.getRollNumber());
            view.name.setText(student.getName());
            view.gender.setSelectedItem(student.getGender());
            view.dob.setText(student.getDateOfBirth());
            view.email.setText(student.getEmail());
            view.phone.setText(student.getPhone());
            view.address.setText(student.getAddress());
            view.course.setText(student.getCourse());
            view.department.setText(student.getDepartment());
        } catch (Exception error) {
            showError(error);
        }
    }

    private void clearForm() {
        selectedId = -1;
        view.clearForm();
    }

    public void refresh() {
        try {
            DefaultTableModel model = (DefaultTableModel) view.table.getModel();
            model.setRowCount(0);

            for (Student student : students.findAll()) {
                model.addRow(new Object[]{
                        student.getId(),
                        student.getRollNumber(),
                        student.getName(),
                        student.getGender(),
                        student.getDateOfBirth(),
                        student.getEmail(),
                        student.getPhone(),
                        student.getCourse(),
                        student.getDepartment()
                });
            }
        } catch (SQLException error) {
            showError(error);
        }
    }

    private void showError(Exception error) {
        JOptionPane.showMessageDialog(view, error.getMessage(), "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
