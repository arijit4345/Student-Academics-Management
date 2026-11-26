package com.studentrecords.controller;

import com.studentrecords.dao.*;
import com.studentrecords.view.*;

public class MainController {
    private final MainView view;
    private final StudentController studentController;
    private final AcademicController academicController;
    private final ReportController reportController;

    public MainController(MainView view) {
        this.view = view;
        StudentDAO sd = new StudentDAO();
        AttendanceDAO ad = new AttendanceDAO();
        MarkDAO md = new MarkDAO();
        studentController = new StudentController(sd, view.studentPanel);
        academicController = new AcademicController(sd, ad, md, view.academicPanel);
        reportController = new ReportController(sd, ad, md, view.reportPanel);
        view.tabs.addChangeListener(e -> {
            if (view.tabs.getSelectedComponent() == view.academicPanel)
                academicController.loadStudents();
            if (view.tabs.getSelectedComponent() == view.reportPanel)
                reportController.loadStudents();
        });
    }
}
