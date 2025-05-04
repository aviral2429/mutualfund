package com.mutualfund;

import com.mutualfund.model.User;
import com.mutualfund.ui.LoginDialog;
import com.mutualfund.ui.MainFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        // Set Look and Feel to system's look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Failed to set look and feel: " + e.getMessage());
        }

        // Start application on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                // Show login dialog
                LoginDialog loginDialog = new LoginDialog(null);
                loginDialog.setVisible(true);

                // Check if user authenticated
                if (loginDialog.isAuthenticated()) {
                    User authenticatedUser = loginDialog.getAuthenticatedUser();

                    MainFrame mainFrame = new MainFrame();

                    // Set the authenticated user in the MainFrame
                    mainFrame.setCurrentUser(authenticatedUser);

                    mainFrame.setVisible(true);
                } else {
                    // User cancelled login or failed to authenticate
                    System.exit(0);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Error starting application: " + e.getMessage(),
                        "Application Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
                System.exit(1);
            }
        });
    }
}