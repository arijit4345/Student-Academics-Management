package com.studentrecords.view;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public class StudentSearchPanel extends JPanel {

    public final JTextField nameSearch = new JTextField(20);
    public final JButton search = new JButton("Search");
    public final JButton select = new JButton("Select Student");
    public final JLabel status = new JLabel("Search by student name.");

    private final DefaultListModel<StudentChoice> results = new DefaultListModel<>();
    public final JList<StudentChoice> resultList = new JList<>(results);

    public StudentSearchPanel() {
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createTitledBorder("Find Student"));

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchRow.add(new JLabel("Student name:"));
        searchRow.add(nameSearch);
        searchRow.add(search);
        add(searchRow, BorderLayout.NORTH);

        resultList.setVisibleRowCount(3);
        add(new JScrollPane(resultList), BorderLayout.CENTER);

        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomRow.add(select);
        bottomRow.add(status);
        add(bottomRow, BorderLayout.SOUTH);
    }

    public void showResults(List<StudentChoice> students) {
        results.clear();
        for (StudentChoice student : students) {
            results.addElement(student);
        }
        status.setText(students.isEmpty()
                ? "No students found."
                : students.size() + " student(s) found. Select one.");
    }

    public StudentChoice getResultSelection() {
        return resultList.getSelectedValue();
    }

    public void setSelectedStudent(StudentChoice student) {
        status.setText("Selected: " + student.label);
    }

    public void clear() {
        results.clear();
        resultList.clearSelection();
        nameSearch.setText("");
        status.setText("Search by student name.");
    }

    public static class StudentChoice {
        public final int id;
        public final String label;

        public StudentChoice(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
