package com.studentrecords.controller;

import com.studentrecords.dao.StudentDAO;
import com.studentrecords.model.Student;
import com.studentrecords.view.StudentPanel;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.*;

public class StudentController {
    private final StudentDAO dao;
    private final StudentPanel view;
    private int selectedId = -1;

    public StudentController(StudentDAO dao, StudentPanel view) {
        this.dao = dao;
        this.view = view;
        view.add.addActionListener(e -> save(false));
        view.update.addActionListener(e -> save(true));
        view.delete.addActionListener(e -> delete());
        view.clear.addActionListener(e -> {
            selectedId = -1;
            view.clearForm();
        });
        view.table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && view.table.getSelectedRow() >= 0)
                loadSelected();
        });
        refresh();
    }

    private Student form() {
        String roll = view.roll.getText().trim(), name = view.name.getText().trim();
        if (roll.isEmpty() || name.isEmpty())
            throw new IllegalArgumentException("Roll number and name are required.");
        return new Student(selectedId, roll, name, (String) view.gender.getSelectedItem(), view.dob.getText().trim(),
                view.email.getText().trim(), view.phone.getText().trim(), view.address.getText().trim(),
                view.course.getText().trim(), view.department.getText().trim());
    }

    private void save(boolean update) {
        try {
            Student s = form();
            if (update) {
                if (selectedId < 0)
                    throw new IllegalArgumentException("Select a student from the table first.");
                dao.update(s);
            } else
                dao.insert(s);
            refresh();
            view.clearForm();
            selectedId = -1;
            JOptionPane.showMessageDialog(view, update ? "Student updated." : "Student registered.");
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void delete() {
        int row = view.table.getSelectedRow();
        if (row < 0) {
            showError(new IllegalArgumentException("Select a student first."));
            return;
        }
        int model = view.table.convertRowIndexToModel(row);
        int id = (int) view.table.getModel().getValueAt(model, 0);
        if (JOptionPane.showConfirmDialog(view, "Delete this student and their academic records?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
            try {
                dao.delete(id);
                selectedId = -1;
                view.clearForm();
                refresh();
            } catch (Exception ex) {
                showError(ex);
            }
    }

    private void loadSelected() {
        int row = view.table.convertRowIndexToModel(view.table.getSelectedRow());
        selectedId = (int) view.table.getModel().getValueAt(row, 0);
        try {
            Student s = dao.findById(selectedId).orElseThrow();
            view.roll.setText(s.getRollNumber());
            view.name.setText(s.getName());
            view.gender.setSelectedItem(s.getGender());
            view.dob.setText(s.getDateOfBirth());
            view.email.setText(s.getEmail());
            view.phone.setText(s.getPhone());
            view.address.setText(s.getAddress());
            view.course.setText(s.getCourse());
            view.department.setText(s.getDepartment());
        } catch (Exception ex) {
            showError(ex);
        }
    }

    public void refresh() {
        try {
            DefaultTableModel m = (DefaultTableModel) view.table.getModel();
            m.setRowCount(0);
            for (Student s : dao.findAll())
                m.addRow(new Object[] { s.getId(), s.getRollNumber(), s.getName(), s.getGender(), s.getDateOfBirth(),
                        s.getEmail(), s.getPhone(), s.getCourse(), s.getDepartment() });
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void showError(Exception e) {
        JOptionPane.showMessageDialog(view, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
