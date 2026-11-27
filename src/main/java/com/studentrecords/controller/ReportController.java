package com.studentrecords.controller;

import com.studentrecords.model.AttendanceData;
import com.studentrecords.model.MarkData;
import com.studentrecords.model.StudentData;
import com.studentrecords.model.Mark;
import com.studentrecords.model.Student;
import com.studentrecords.view.ReportPanel;
import com.studentrecords.view.StudentSearchPanel;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReportController {

    private final StudentData students;
    private final AttendanceData attendance;
    private final MarkData marks;
    private final ReportPanel view;
    private final List<Student> studentList = new ArrayList<>();
    private StudentSearchPanel.StudentChoice selectedStudent;
    private String latestReport = "";

    public ReportController(StudentData students, AttendanceData attendance,
                            MarkData marks, ReportPanel view) {
        this.students = students;
        this.attendance = attendance;
        this.marks = marks;
        this.view = view;

        view.generate.addActionListener(event -> generate());
        view.export.addActionListener(event -> export());
        view.studentSearch.search.addActionListener(event -> searchStudents());
        view.studentSearch.select.addActionListener(event -> selectStudent());
        loadStudents();
    }

    public void loadStudents() {
        try {
            studentList.clear();
            studentList.addAll(students.findAll());
            selectedStudent = null;
            view.studentSearch.clear();
            latestReport = "";
            view.report.setText("");
        } catch (Exception error) {
            showError(error);
        }
    }

    private void searchStudents() {
        selectedStudent = null;
        latestReport = "";
        view.report.setText("");
        String name = view.studentSearch.nameSearch.getText().trim().toLowerCase(Locale.ROOT);
        List<StudentSearchPanel.StudentChoice> matches = new ArrayList<>();
        if (!name.isEmpty()) {
            for (Student student : studentList) {
                if (student.getName().toLowerCase(Locale.ROOT).contains(name)) {
                    matches.add(new StudentSearchPanel.StudentChoice(student.getId(),
                            student.getName() + " - " + student.getRollNumber()));
                }
            }
        }
        view.studentSearch.showResults(matches);
    }

    private void selectStudent() {
        selectedStudent = view.studentSearch.getResultSelection();
        if (selectedStudent == null) {
            showError(new IllegalArgumentException("Search for and select a student first."));
            return;
        }
        view.studentSearch.setSelectedStudent(selectedStudent);
        latestReport = "";
        view.report.setText("");
    }

    private void generate() {
        try {
            if (selectedStudent == null) {
                throw new IllegalArgumentException("Search for and select a student first.");
            }

            Student student = students.findById(selectedStudent.id).orElseThrow();
            StringBuilder report = new StringBuilder();
            appendStudentDetails(report, student);
            report.append("\nATTENDANCE\n----------\n")
                    .append("Attendance percentage: ")
                    .append(String.format("%.2f%%", attendance.percentage(selectedStudent.id)))
                    .append("\n\nEXAMINATION RESULTS\n-------------------\n");

            double totalScore = 0;
            double totalMaximum = 0;
            for (Mark mark : marks.findByStudent(selectedStudent.id)) {
                report.append(String.format(
                        "%-18s %-18s %7.2f / %-7.2f Grade: %s%n",
                        mark.getExamName(), mark.getSubject(), mark.getScore(),
                        mark.getMaxScore(), mark.getGrade()));
                totalScore += mark.getScore();
                totalMaximum += mark.getMaxScore();
            }

            double average = totalMaximum == 0
                    ? 0
                    : totalScore * 100 / totalMaximum;
            report.append("\nOverall Average: ")
                    .append(String.format("%.2f%%", average))
                    .append("\nOverall Grade: ")
                    .append(Mark.gradeForPercentage(average))
                    .append('\n');

            latestReport = report.toString();
            view.report.setText(latestReport);
            view.report.setCaretPosition(0);
        } catch (Exception error) {
            showError(error);
        }
    }

    private void appendStudentDetails(StringBuilder report, Student student) {
        report.append("STUDENT ACADEMIC PERFORMANCE REPORT\n")
                .append("====================================\n\n")
                .append("Name: ").append(student.getName()).append('\n')
                .append("Roll Number: ").append(student.getRollNumber()).append('\n')
                .append("Course: ").append(student.getCourse()).append('\n')
                .append("Department: ").append(student.getDepartment()).append('\n')
                .append("Email: ").append(student.getEmail()).append('\n')
                .append("Phone: ").append(student.getPhone()).append('\n');
    }

    private void export() {
        if (latestReport.isBlank()) {
            showError(new IllegalArgumentException("Generate a report first."));
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("student-performance-report.txt"));
        if (chooser.showSaveDialog(view) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {
            Files.writeString(chooser.getSelectedFile().toPath(), latestReport);
            JOptionPane.showMessageDialog(view, "Report exported successfully.");
        } catch (IOException error) {
            showError(error);
        }
    }

    private void showError(Exception error) {
        JOptionPane.showMessageDialog(view, error.getMessage(), "Report Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
