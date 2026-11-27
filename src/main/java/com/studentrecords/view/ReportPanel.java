package com.studentrecords.view;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Insets;

public class ReportPanel extends JPanel {

    public final StudentSearchPanel studentSearch = new StudentSearchPanel();
    public final JButton generate = new JButton("Generate Report");
    public final JButton export = new JButton("Export TXT");
    public final JTextArea report = new JTextArea();

    public ReportPanel() {
        setLayout(new BorderLayout(10, 10));

        JPanel controls = new JPanel(new BorderLayout(8, 8));
        controls.add(studentSearch, BorderLayout.CENTER);
        JPanel buttons = new JPanel();
        buttons.add(generate);
        buttons.add(export);
        controls.add(buttons, BorderLayout.EAST);
        add(controls, BorderLayout.NORTH);

        report.setEditable(false);
        report.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        report.setMargin(new Insets(12, 12, 12, 12));
        add(new JScrollPane(report), BorderLayout.CENTER);
    }
}
