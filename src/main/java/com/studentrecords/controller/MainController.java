package com.studentrecords.controller;

import com.studentrecords.model.AttendanceData;
import com.studentrecords.model.MarkData;
import com.studentrecords.model.StudentData;
import com.studentrecords.view.MainView;

public class MainController {

    private final MainView view;
    private final AcademicController academicController;
    private final ReportController reportController;

    public MainController(MainView view) {
        this.view = view;

        StudentData students = new StudentData();
        AttendanceData attendance = new AttendanceData();
        MarkData marks = new MarkData();

        new StudentController(students, view.studentPanel);
        academicController = new AcademicController(
                students, attendance, marks, view.academicPanel);
        reportController = new ReportController(
                students, attendance, marks, view.reportPanel);

        view.tabs.addChangeListener(event -> refreshSelectedTab());
    }

    private void refreshSelectedTab() {
        if (view.tabs.getSelectedComponent() == view.academicPanel) {
            academicController.loadStudents();
        } else if (view.tabs.getSelectedComponent() == view.reportPanel) {
            reportController.loadStudents();
        }
    }
}
