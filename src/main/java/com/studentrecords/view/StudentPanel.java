package com.studentrecords.view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

public class StudentPanel extends JPanel {

    public final JTextField roll = new JTextField();
    public final JTextField name = new JTextField();
    public final JTextField dob = new JTextField();
    public final JTextField email = new JTextField();
    public final JTextField phone = new JTextField();
    public final JTextField address = new JTextField();
    public final JTextField course = new JTextField();
    public final JTextField department = new JTextField();
    public final JComboBox<String> gender =
            new JComboBox<>(new String[]{"Select", "Female", "Male", "Other"});

    public final JButton add = new JButton("Register");
    public final JButton update = new JButton("Update");
    public final JButton delete = new JButton("Delete");
    public final JButton clear = new JButton("Clear");

    public final JTable table = new JTable(new DefaultTableModel(
            new Object[]{"ID", "Roll No.", "Name", "Gender", "DOB", "Email",
                    "Phone", "Course", "Department"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    });

    public StudentPanel() {
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(0, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder(
                "Student Details (DOB: YYYY-MM-DD)"));
        addField(form, "Roll Number", roll);
        addField(form, "Full Name", name);
        addField(form, "Gender", gender);
        addField(form, "Date of Birth", dob);
        addField(form, "Email", email);
        addField(form, "Phone", phone);
        addField(form, "Course", course);
        addField(form, "Department", department);
        addField(form, "Address", address);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void addField(JPanel panel, String label, JComponent component) {
        panel.add(new JLabel(label));
        panel.add(component);
    }

    public void clearForm() {
        roll.setText("");
        name.setText("");
        gender.setSelectedIndex(0);
        dob.setText("");
        email.setText("");
        phone.setText("");
        address.setText("");
        course.setText("");
        department.setText("");
        table.clearSelection();
    }
}
