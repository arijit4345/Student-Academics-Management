package com.studentrecords.controller;

import com.studentrecords.dao.*;
import com.studentrecords.model.*;
import com.studentrecords.view.*;
import javax.swing.*;
import java.io.*;
import java.nio.file.*;

public class ReportController {
    private final StudentDAO students;
    private final AttendanceDAO attendance;
    private final MarkDAO marks;
    private final ReportPanel view;
    private String latest = "";

    public ReportController(StudentDAO s, AttendanceDAO a, MarkDAO m, ReportPanel v) {
        students = s;
        attendance = a;
        marks = m;
        view = v;
        view.generate.addActionListener(e -> generate());
        view.export.addActionListener(e -> export());
        loadStudents();
    }

    public void loadStudents() {
        try {
            view.student.removeAllItems();
            for (Student s : students.findAll())
                view.student
                        .addItem(new AcademicPanel.StudentChoice(s.getId(), s.getRollNumber() + " - " + s.getName()));
        } catch (Exception e) {
            error(e);
        }
    }

    private void generate() {
        try {
            AcademicPanel.StudentChoice c = (AcademicPanel.StudentChoice) view.student.getSelectedItem();
            if (c == null)
                throw new IllegalArgumentException("No student selected.");
            Student s = students.findById(c.id).orElseThrow();
            StringBuilder b = new StringBuilder();
            b.append("STUDENT ACADEMIC PERFORMANCE REPORT\n====================================\n\n").append("Name: ")
                    .append(s.getName()).append("\nRoll Number: ").append(s.getRollNumber()).append("\nCourse: ")
                    .append(s.getCourse()).append("\nDepartment: ").append(s.getDepartment()).append("\nEmail: ")
                    .append(s.getEmail()).append("\nPhone: ").append(s.getPhone())
                    .append("\n\nATTENDANCE\n----------\nAttendance percentage: ")
                    .append(String.format("%.2f%%", attendance.percentage(c.id)))
                    .append("\n\nEXAMINATION RESULTS\n-------------------\n");
            double total = 0, max = 0;
            for (Mark m : marks.findByStudent(c.id)) {
                b.append(String.format("%-18s %-18s %7.2f / %-7.2f Grade: %s%n", m.getExamName(), m.getSubject(),
                        m.getScore(), m.getMaxScore(), m.getGrade()));
                total += m.getScore();
                max += m.getMaxScore();
            }
            double avg = max == 0 ? 0 : 100 * total / max;
            b.append("\nOverall Average: ").append(String.format("%.2f%%", avg)).append("\nOverall Grade: ")
                    .append(grade(avg)).append("\n");
            latest = b.toString();
            view.report.setText(latest);
            view.report.setCaretPosition(0);
        } catch (Exception e) {
            error(e);
        }
    }

    private String grade(double p) {
        return p >= 90 ? "A+" : p >= 80 ? "A" : p >= 70 ? "B" : p >= 60 ? "C" : p >= 50 ? "D" : "F";
    }

    private void export() {
        if (latest.isBlank()) {
            error(new IllegalArgumentException("Generate a report first."));
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("student-performance-report.txt"));
        if (chooser.showSaveDialog(view) == JFileChooser.APPROVE_OPTION)
            try {
                Files.writeString(chooser.getSelectedFile().toPath(), latest);
                JOptionPane.showMessageDialog(view, "Report exported successfully.");
            } catch (IOException e) {
                error(e);
            }
    }

    private void error(Exception e) {
        JOptionPane.showMessageDialog(view, e.getMessage(), "Report Error", JOptionPane.ERROR_MESSAGE);
    }
}
