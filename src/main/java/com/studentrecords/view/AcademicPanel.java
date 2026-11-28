
package com.studentrecords.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

public class AcademicPanel extends JPanel {

    public final StudentSearchPanel studentSearch = new StudentSearchPanel();

    // Subject-wise attendance inputs
    public final JTextField attendanceSubject = new JTextField(15);
    public final JTextField totalClasses = new JTextField(8);
    public final JTextField classesAttended = new JTextField(8);

    // Automatically calculated values
    public final JLabel classesAbsentValue = new JLabel("0");
    public final JLabel attendancePercentageValue = new JLabel("0.00%");

    // Examination inputs
    public final JTextField subject = new JTextField(15);
    public final JTextField exam = new JTextField(15);
    public final JTextField score = new JTextField(8);
    public final JTextField maxScore = new JTextField("100", 8);

    // Buttons
    public final JButton saveAttendance = new JButton("Save Attendance");
    public final JButton saveMark = new JButton("Save Marks");
    public final JButton refresh = new JButton("Refresh Records");

    // Attendance table
    public final JTable attendanceTable =
            new JTable(new DefaultTableModel(
                    new Object[]{
                            "Subject",
                            "Total Classes",
                            "Classes Attended",
                            "Classes Absent",
                            "Percentage"
                    }, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            });

    // Marks table
    public final JTable marksTable =
            new JTable(new DefaultTableModel(
                    new Object[]{
                            "Exam",
                            "Subject",
                            "Score",
                            "Out Of",
                            "Grade"
                    }, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            });

    public AcademicPanel() {

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        // Main form container
        JPanel forms = new JPanel();
        forms.setLayout(new BoxLayout(forms, BoxLayout.Y_AXIS));

        styleButton(refresh);

        JPanel studentPanel = new JPanel(new BorderLayout());
        studentPanel.add(studentSearch, BorderLayout.CENTER);
        studentPanel.add(refresh, BorderLayout.EAST);

        // Attendance form
        JPanel attendancePanel = new JPanel(new GridBagLayout());

        attendancePanel.setBorder(
                BorderFactory.createTitledBorder("Subject-wise Attendance")
        );

        addPair(attendancePanel, "Subject:", attendanceSubject, 0, 0);
        addPair(attendancePanel, "Total Classes Held:", totalClasses, 2, 0);
        addPair(attendancePanel, "Classes Attended:", classesAttended, 0, 1);

        styleButton(saveAttendance);

        GridBagConstraints buttonConstraints = new GridBagConstraints();
        buttonConstraints.gridx = 2;
        buttonConstraints.gridy = 1;
        buttonConstraints.gridwidth = 2;
        buttonConstraints.insets = new Insets(8, 10, 8, 10);
        buttonConstraints.fill = GridBagConstraints.HORIZONTAL;
        buttonConstraints.anchor = GridBagConstraints.WEST;

        attendancePanel.add(saveAttendance, buttonConstraints);

        // Attendance summary cards
        JPanel summary = new JPanel(new GridLayout(1, 2, 12, 8));

        summary.setBorder(
                BorderFactory.createTitledBorder("Attendance Summary")
        );

        summary.add(createSummaryCard("Classes Absent", classesAbsentValue));

        summary.add(createSummaryCard(
                "Attendance Percentage",
                attendancePercentageValue
        ));

        

        // Examination marks form
        JPanel marksPanel = new JPanel(new GridLayout(0, 4, 10, 10));

        marksPanel.setBorder(
                BorderFactory.createTitledBorder("Examination Marks")
        );

        // First row
        marksPanel.add(new JLabel("Subject:"));
        marksPanel.add(subject);
        marksPanel.add(new JLabel("Exam Name:"));
        marksPanel.add(exam);

        // Second row
        marksPanel.add(new JLabel("Marks Obtained:"));
        marksPanel.add(score);
        marksPanel.add(new JLabel("Maximum Marks:"));
        marksPanel.add(maxScore);

        // Third row
        marksPanel.add(saveMark);
        marksPanel.add(new JLabel(""));
        marksPanel.add(new JLabel(""));
        marksPanel.add(new JLabel(""));

        styleButton(saveMark);

        // Combine all forms
        forms.add(studentPanel);
        forms.add(Box.createVerticalStrut(8));
        forms.add(attendancePanel);
        forms.add(Box.createVerticalStrut(8));
        forms.add(summary);
        forms.add(Box.createVerticalStrut(8));
        forms.add(marksPanel);

        // Scrollable forms section
        JScrollPane formsScroll = new JScrollPane(forms);

        formsScroll.setPreferredSize(new Dimension(1100, 280));

        formsScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        formsScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        // Remove vertical scrollbar arrows
        removeScrollArrows(formsScroll);

        // Tables section
        JTabbedPane tables = new JTabbedPane();

        JScrollPane attendanceScroll = new JScrollPane(attendanceTable);
        JScrollPane marksScroll = new JScrollPane(marksTable);

        // Remove vertical scrollbar arrows from tables
        removeScrollArrows(attendanceScroll);
        removeScrollArrows(marksScroll);

        tables.addTab(
                "Subject-wise Attendance",
                attendanceScroll
        );

        tables.addTab(
                "Examination Marks",
                marksScroll
        );

        // Make the upper and lower sections resizable
        JSplitPane mainSplit = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                formsScroll,
                tables
        );

        mainSplit.setResizeWeight(0.45);
        mainSplit.setDividerSize(8);
        mainSplit.setOneTouchExpandable(false);
        mainSplit.setContinuousLayout(true);

        // Set initial divider position
        mainSplit.setDividerLocation(0.45);

        add(mainSplit, BorderLayout.CENTER);

        // Table appearance
        attendanceTable.setRowHeight(37);
        marksTable.setRowHeight(37);

        attendanceTable.setFillsViewportHeight(true);
        marksTable.setFillsViewportHeight(true);

        // Automatically adjust columns to available width
        attendanceTable.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS
        );

        marksTable.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS
        );

        attendanceTable.getTableHeader().setReorderingAllowed(false);
        marksTable.getTableHeader().setReorderingAllowed(false);
    }

    // Remove up/down arrow buttons from vertical scrollbars
    private void removeScrollArrows(JScrollPane scrollPane) {

        JScrollBar verticalBar = scrollPane.getVerticalScrollBar();

        verticalBar.setUI(new BasicScrollBarUI() {

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createEmptyButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createEmptyButton();
            }

            private JButton createEmptyButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                button.setBorder(null);
                button.setVisible(false);
                return button;
            }
        });

        verticalBar.setPreferredSize(new Dimension(8, 0));
    }

    // Add a label and input field using GridBagLayout
    private void addPair(
            JPanel panel,
            String label,
            JComponent component,
            int x,
            int y
    ) {

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = x;
        gbc.gridy = y;
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;

        panel.add(new JLabel(label), gbc);

        gbc.gridx = x + 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        component.setPreferredSize(new Dimension(180, 32));

        panel.add(component, gbc);
    }

    // Style buttons consistently
    private void styleButton(JButton button) {

        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setBackground(new Color(35, 105, 160));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(165, 34));
    }

    // Create attendance summary cards
    private JPanel createSummaryCard(String title, JLabel value) {

        JPanel card = new JPanel(new BorderLayout(5, 10));

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                        BorderFactory.createEmptyBorder(12, 8, 12, 8)
                )
        );

        JLabel heading = new JLabel(title, SwingConstants.CENTER);

        heading.setFont(new Font("SansSerif", Font.BOLD, 13));

        value.setHorizontalAlignment(SwingConstants.CENTER);
        value.setFont(new Font("SansSerif", Font.BOLD, 20));

        card.add(heading, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }
}
