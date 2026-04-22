package com.quizapp;

import com.quizapp.util.DatabaseManager;
import com.quizapp.view.LoginView;

import javax.swing.*;

/**
 * Main entry point for the Quiz & Exam Management System.
 */
public class Main {
    public static void main(String[] args) {
        // Initialize the database (Singleton pattern used inside)
        DatabaseManager.getInstance().initializeDatabase();

        // Launch the Login screen on the Event Dispatch Thread (Swing best practice)
        SwingUtilities.invokeLater(() -> {
            LoginView loginView = new LoginView();
            loginView.setVisible(true);
        });
    }
}
