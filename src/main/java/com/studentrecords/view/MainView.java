package com.studentrecords.view;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

public class MainView extends JFrame {

    public final JTabbedPane tabs = new JTabbedPane();
    public final StudentPanel studentPanel = new StudentPanel();
    public final AcademicPanel academicPanel = new AcademicPanel();
    public final ReportPanel reportPanel = new ReportPanel();

    public MainView() {
        setTitle("Student Academic Record Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 680);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(245, 248, 252));

        JLabel title = new JLabel(
                "STUDENT ACADEMIC RECORD MANAGEMENT", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(18, 10, 18, 10));

        tabs.addTab("Student Information", studentPanel);
        tabs.addTab("Academic Records", academicPanel);
        tabs.addTab("Performance Reports", reportPanel);
        add(title, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }
}
