
package com.studentrecords.controller;

import com.studentrecords.dao.*;
import com.studentrecords.model.*;
import com.studentrecords.view.*;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;

public class AcademicController {

    private final StudentDAO students;
    private final AttendanceDAO attendance;
    private final MarkDAO marks;
    private final AcademicPanel view;

    public AcademicController(StudentDAO s, AttendanceDAO a,
            MarkDAO m, AcademicPanel v) {

        students = s;
        attendance = a;
        marks = m;
        view = v;

        view.refresh.addActionListener(e -> loadStudents());

        view.student.addActionListener(e -> {
            clearAttendanceInputs();
            loadRecords();
        });

        view.saveAttendance.addActionListener(e -> saveAttendance());
        view.saveMark.addActionListener(e -> saveMark());

        // Calculate attendance automatically while typing
        DocumentListener attendanceListener = new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                updatePreview();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updatePreview();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updatePreview();
            }
        };

        view.totalClasses.getDocument().addDocumentListener(attendanceListener);
        view.classesAttended.getDocument().addDocumentListener(attendanceListener);

        loadStudents();
    }

    // Load registered students
    public void loadStudents() {

        try {
            view.student.removeAllItems();

            for (Student s : students.findAll()) {

                view.student.addItem(
                        new AcademicPanel.StudentChoice(
                                s.getId(),
                                s.getRollNumber() + " - " + s.getName()));
            }

            loadRecords();

        } catch (Exception e) {
            error(e);
        }
    }

    // Get selected student ID
    private int sid() {

        AcademicPanel.StudentChoice x = (AcademicPanel.StudentChoice) view.student.getSelectedItem();

        if (x == null) {
            throw new IllegalArgumentException("Register a student first.");
        }

        return x.id;
    }

    // Save subject-wise attendance
    private void saveAttendance() {

        try {

            String sub = view.attendanceSubject.getText().trim();

            if (sub.isEmpty()) {
                throw new IllegalArgumentException(
                        "Enter the attendance subject.");
            }

            int total = Integer.parseInt(
                    view.totalClasses.getText().trim());

            int attended = Integer.parseInt(
                    view.classesAttended.getText().trim());

            if (total <= 0) {
                throw new IllegalArgumentException(
                        "Total classes held must be greater than zero.");
            }

            if (attended < 0 || attended > total) {
                throw new IllegalArgumentException(
                        "Classes attended must be between 0 and total classes.");
            }

            attendance.save(sid(), sub, total, attended);

            loadRecords();
            updatePreview();

            JOptionPane.showMessageDialog(
                    view,
                    "Attendance saved successfully for " + sub + ".");

        } catch (NumberFormatException e) {

            error(new IllegalArgumentException(
                    "Enter valid whole numbers for total classes and classes attended."));

        } catch (Exception e) {
            error(e);
        }
    }

    // Load previously saved attendance for the entered subject

    // Calculate absent classes, percentage and eligibility while typing
    private void updatePreview() {

        try {

            String totalText = view.totalClasses.getText().trim();
            String attendedText = view.classesAttended.getText().trim();

            if (totalText.isEmpty() || attendedText.isEmpty()) {
                resetPreview();
                return;
            }

            int total = Integer.parseInt(totalText);
            int attended = Integer.parseInt(attendedText);

            if (total < 0 || attended < 0 || attended > total) {
                resetPreview();
                return;
            }

            int absent = total - attended;

            double percentage = total == 0
                    ? 0.0
                    : attended * 100.0 / total;

            boolean eligible = total > 0 && percentage >= 75.0;

            view.classesAbsentValue.setText(
                    String.valueOf(absent));

            view.attendancePercentageValue.setText(
                    String.format("%.2f%%", percentage));

            if (eligible) {

                view.eligibilityValue.setText("Eligible");
                view.eligibilityValue.setForeground(
                        new Color(0, 140, 70));

            } else {

                view.eligibilityValue.setText("Not Eligible");
                view.eligibilityValue.setForeground(Color.RED);
            }

        } catch (NumberFormatException e) {
            resetPreview();
        }
    }

    // Reset calculated values
    private void resetPreview() {

        view.classesAbsentValue.setText("0");
        view.attendancePercentageValue.setText("0.00%");
        view.eligibilityValue.setText("Not Eligible");
        view.eligibilityValue.setForeground(Color.RED);
    }

    // Clear attendance inputs when changing students
    private void clearAttendanceInputs() {

        view.attendanceSubject.setText("");
        view.totalClasses.setText("");
        view.classesAttended.setText("");

        resetPreview();
    }

    // Save examination marks
    private void saveMark() {

        try {

            String sub = view.subject.getText().trim();
            String exam = view.exam.getText().trim();

            if (sub.isEmpty() || exam.isEmpty()) {
                throw new IllegalArgumentException(
                        "Subject and exam name are required.");
            }

            double sc = Double.parseDouble(
                    view.score.getText().trim());

            double mx = Double.parseDouble(
                    view.maxScore.getText().trim());

            if (mx <= 0 || sc < 0 || sc > mx) {
                throw new IllegalArgumentException(
                        "Marks must be between 0 and maximum marks.");
            }

            marks.insert(sid(), sub, exam, sc, mx);

            loadRecords();

            JOptionPane.showMessageDialog(
                    view,
                    "Marks saved. Grade: " +
                            new Mark(0, 0, sub, exam, sc, mx).getGrade());

        } catch (NumberFormatException e) {

            error(new IllegalArgumentException(
                    "Enter valid numeric marks."));

        } catch (Exception e) {
            error(e);
        }
    }

    // Load attendance and marks tables
    public void loadRecords() {

        Object selected = view.student.getSelectedItem();

        DefaultTableModel a = (DefaultTableModel) view.attendanceTable.getModel();

        DefaultTableModel m = (DefaultTableModel) view.marksTable.getModel();

        a.setRowCount(0);
        m.setRowCount(0);

        if (!(selected instanceof AcademicPanel.StudentChoice x)) {
            resetPreview();
            return;
        }

        try {

            // Load subject-wise attendance
            for (AttendanceDAO.AttendanceSummary r : attendance.findByStudent(x.id)) {

                a.addRow(new Object[] {
                        r.getSubject(),
                        r.getTotalClasses(),
                        r.getClassesAttended(),
                        r.getClassesAbsent(),
                        String.format("%.2f%%", r.getPercentage()),
                        r.isEligible() ? "Eligible" : "Not Eligible"
                });
            }

            // Load examination marks
            for (Mark r : marks.findByStudent(x.id)) {

                m.addRow(new Object[] {
                        r.getExamName(),
                        r.getSubject(),
                        r.getScore(),
                        r.getMaxScore(),
                        r.getGrade()
                });
            }

        } catch (Exception e) {
            error(e);
        }
    }

    // Display errors
    private void error(Exception e) {

        JOptionPane.showMessageDialog(
                view,
                e.getMessage(),
                "Academic Records Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
