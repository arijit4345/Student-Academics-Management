package com.studentrecords;

import com.studentrecords.controller.MainController;
import com.studentrecords.util.Database;
import com.studentrecords.view.MainView;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        Database.checkConnection();

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Keep Swing's default look and feel if the system one is unavailable.
            }

            MainView view = new MainView();
            new MainController(view);
            view.setVisible(true);
        });
    }
}
