package com.studentrecords.controller;

import com.studentrecords.model.AttendanceData;
import com.studentrecords.model.MarkData;
import com.studentrecords.model.StudentData;
import com.studentrecords.model.Mark;
import com.studentrecords.model.Student;
import com.studentrecords.view.AcademicPanel;

import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;

public class AcademicController {

    private final StudentData students;
    private final AttendanceData attendance;
    private final MarkData marks;
    private final AcademicPanel view;

    public AcademicController(StudentData students, AttendanceData attendance,
                              MarkData marks, AcademicPanel view) {
        this.students = students;
        this.attendance = attendance;
        this.marks = marks;
        this.view = view;

        view.refresh.addActionListener(event -> loadStudents());
        view.student.addActionListener(event -> {
            clearAttendanceInputs();
            loadRecords();
        });
        view.saveAttendance.addActionListener(event -> saveAttendance());
        view.saveMark.addActionListener(event -> saveMark());

        DocumentListener previewListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                updatePreview();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                updatePreview();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                updatePreview();
            }
        };
        view.totalClasses.getDocument().addDocumentListener(previewListener);
        view.classesAttended.getDocument().addDocumentListener(previewListener);

        loadStudents();
    }

    public void loadStudents() {
        try {
            view.student.removeAllItems();
            for (Student student : students.findAll()) {
                view.student.addItem(new AcademicPanel.StudentChoice(
                        student.getId(),
                        student.getRollNumber() + " - " + student.getName()));
            }
            loadRecords();
        } catch (Exception error) {
            showError(error);
        }
    }

    private int selectedStudentId() {
        AcademicPanel.StudentChoice choice =
                (AcademicPanel.StudentChoice) view.student.getSelectedItem();
        if (choice == null) {
            throw new IllegalArgumentException("Register a student first.");
        }
        return choice.id;
    }

    private void saveAttendance() {
        try {
            String subject = view.attendanceSubject.getText().trim();
            if (subject.isEmpty()) {
                throw new IllegalArgumentException("Enter the attendance subject.");
            }

            int total = Integer.parseInt(view.totalClasses.getText().trim());
            int attended = Integer.parseInt(view.classesAttended.getText().trim());
            if (total <= 0) {
                throw new IllegalArgumentException(
                        "Total classes held must be greater than zero.");
            }
            if (attended < 0 || attended > total) {
                throw new IllegalArgumentException(
                        "Classes attended must be between 0 and total classes.");
            }

            attendance.save(selectedStudentId(), subject, total, attended);
            loadRecords();
            updatePreview();
            JOptionPane.showMessageDialog(view,
                    "Attendance saved successfully for " + subject + ".");
        } catch (NumberFormatException error) {
            showError(new IllegalArgumentException(
                    "Enter whole numbers for total classes and classes attended."));
        } catch (Exception error) {
            showError(error);
        }
    }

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
            double percentage = total == 0 ? 0 : attended * 100.0 / total;
            boolean eligible = total > 0 && percentage >= 75;

            view.classesAbsentValue.setText(String.valueOf(absent));
            view.attendancePercentageValue.setText(String.format("%.2f%%", percentage));
            view.eligibilityValue.setText(eligible ? "Eligible" : "Not Eligible");
            view.eligibilityValue.setForeground(eligible
                    ? new Color(0, 140, 70)
                    : Color.RED);
        } catch (NumberFormatException error) {
            resetPreview();
        }
    }

    private void resetPreview() {
        view.classesAbsentValue.setText("0");
        view.attendancePercentageValue.setText("0.00%");
        view.eligibilityValue.setText("Not Eligible");
        view.eligibilityValue.setForeground(Color.RED);
    }

    private void clearAttendanceInputs() {
        view.attendanceSubject.setText("");
        view.totalClasses.setText("");
        view.classesAttended.setText("");
        resetPreview();
    }

    private void saveMark() {
        try {
            String subject = view.subject.getText().trim();
            String exam = view.exam.getText().trim();
            if (subject.isEmpty() || exam.isEmpty()) {
                throw new IllegalArgumentException("Subject and exam name are required.");
            }

            double score = Double.parseDouble(view.score.getText().trim());
            double maximum = Double.parseDouble(view.maxScore.getText().trim());
            if (maximum <= 0 || score < 0 || score > maximum) {
                throw new IllegalArgumentException(
                        "Marks must be between 0 and maximum marks.");
            }

            marks.insert(selectedStudentId(), subject, exam, score, maximum);
            loadRecords();
            JOptionPane.showMessageDialog(view,
                    "Marks saved. Grade: " + Mark.gradeForPercentage(score * 100 / maximum));
        } catch (NumberFormatException error) {
            showError(new IllegalArgumentException("Enter valid numeric marks."));
        } catch (Exception error) {
            showError(error);
        }
    }

    public void loadRecords() {
        DefaultTableModel attendanceTable =
                (DefaultTableModel) view.attendanceTable.getModel();
        DefaultTableModel marksTable =
                (DefaultTableModel) view.marksTable.getModel();
        attendanceTable.setRowCount(0);
        marksTable.setRowCount(0);

        Object selected = view.student.getSelectedItem();
        if (!(selected instanceof AcademicPanel.StudentChoice choice)) {
            resetPreview();
            return;
        }

        try {
            for (AttendanceData.AttendanceSummary record :
                    attendance.findByStudent(choice.id)) {
                attendanceTable.addRow(new Object[]{
                        record.subject(),
                        record.totalClasses(),
                        record.classesAttended(),
                        record.classesAbsent(),
                        String.format("%.2f%%", record.percentage()),
                        record.eligible() ? "Eligible" : "Not Eligible"
                });
            }

            for (Mark record : marks.findByStudent(choice.id)) {
                marksTable.addRow(new Object[]{
                        record.getExamName(),
                        record.getSubject(),
                        record.getScore(),
                        record.getMaxScore(),
                        record.getGrade()
                });
            }
        } catch (Exception error) {
            showError(error);
        }
    }

    private void showError(Exception error) {
        JOptionPane.showMessageDialog(view, error.getMessage(),
                "Academic Records Error", JOptionPane.ERROR_MESSAGE);
    }
}
