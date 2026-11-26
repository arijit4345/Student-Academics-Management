package com.studentrecords;

import com.studentrecords.controller.MainController;
import com.studentrecords.util.Database;
import com.studentrecords.view.MainView;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        Database.initialize();
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            MainView view = new MainView();
            new MainController(view);
            view.setVisible(true);
        });
    }
}
