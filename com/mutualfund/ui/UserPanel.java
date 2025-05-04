package com.mutualfund.ui;

import com.mutualfund.model.User;
import com.mutualfund.service.AuthService;
import com.mutualfund.service.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class UserPanel extends JPanel {

    private UserService userService;
    private AuthService authService;
    private JTable userTable;
    private DefaultTableModel tableModel;

    public UserPanel() {
        userService = new UserService();
        authService = new AuthService();

        setLayout(new BorderLayout());

        // Create the table
        createTable();

        // Create buttons panel
        JPanel buttonsPanel = createButtonsPanel();

        // Add components to panel
        add(new JScrollPane(userTable), BorderLayout.CENTER);
        add(buttonsPanel, BorderLayout.SOUTH);

        // Load initial data
        refreshData();
    }

    private void createTable() {
        // Define column names - Added role and status
        String[] columnNames = {
                "ID", "Name", "Email", "Phone", "Role", "Status", "Created Date", "Last Login"
        };

        // Create table model
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };

        // Create table with the model
        userTable = new JTable(tableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userTable.setRowHeight(25);
        userTable.getTableHeader().setReorderingAllowed(false);
    }

    private JPanel createButtonsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.RIGHT));

        JButton addButton = new JButton("Add User");
        JButton editButton = new JButton("Edit User");
        JButton deleteButton = new JButton("Delete User");
        JButton viewButton = new JButton("View Details");
        JButton resetPasswordButton = new JButton("Reset Password");
        JButton toggleStatusButton = new JButton("Toggle Status");

        addButton.addActionListener(e -> showAddDialog());

        editButton.addActionListener(e -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow >= 0) {
                int userId = (int) userTable.getValueAt(selectedRow, 0);
                User user = userService.getUserById(userId);
                if (user != null) {
                    showEditDialog(user);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Please select a user to edit.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        deleteButton.addActionListener(e -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow >= 0) {
                int userId = (int) userTable.getValueAt(selectedRow, 0);
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to delete this user?",
                        "Confirm Deletion", JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    boolean success = userService.deleteUser(userId);
                    if (success) {
                        JOptionPane.showMessageDialog(this,
                                "User deleted successfully.",
                                "Success", JOptionPane.INFORMATION_MESSAGE);
                        refreshData();
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Failed to delete user.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Please select a user to delete.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        viewButton.addActionListener(e -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow >= 0) {
                int userId = (int) userTable.getValueAt(selectedRow, 0);
                User user = userService.getUserById(userId);
                if (user != null) {
                    showUserDetails(user);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Please select a user to view.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        resetPasswordButton.addActionListener(e -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow >= 0) {
                int userId = (int) userTable.getValueAt(selectedRow, 0);
                try {
                    String newPassword = authService.resetPassword(userId);
                    if (newPassword != null) {
                        JOptionPane.showMessageDialog(this,
                                "Password reset successful. New password: " + newPassword,
                                "Password Reset", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Failed to reset password.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                            "Error resetting password: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Please select a user.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        toggleStatusButton.addActionListener(e -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow >= 0) {
                int userId = (int) userTable.getValueAt(selectedRow, 0);
                User user = userService.getUserById(userId);
                if (user != null) {
                    boolean newStatus = !user.isActive();
                    String statusText = newStatus ? "activate" : "deactivate";

                    int confirm = JOptionPane.showConfirmDialog(this,
                            "Are you sure you want to " + statusText + " this user?",
                            "Confirm Status Change", JOptionPane.YES_NO_OPTION);

                    if (confirm == JOptionPane.YES_OPTION) {
                        user.setActive(newStatus);
                        boolean success = userService.updateUser(user);
                        if (success) {
                            JOptionPane.showMessageDialog(this,
                                    "User status updated successfully.",
                                    "Success", JOptionPane.INFORMATION_MESSAGE);
                            refreshData();
                        } else {
                            JOptionPane.showMessageDialog(this,
                                    "Failed to update user status.",
                                    "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Please select a user.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        panel.add(addButton);
        panel.add(editButton);
        panel.add(deleteButton);
        panel.add(viewButton);
        panel.add(resetPasswordButton);
        panel.add(toggleStatusButton);

        return panel;
    }

    public void refreshData() {
        // Clear existing data
        tableModel.setRowCount(0);

        // Get all users from service
        List<User> users = userService.getAllUsers();

        // Format for date display
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        // Add users to table
        for (User user : users) {
            Object[] row = {
                    user.getUserId(),
                    user.getName(),
                    user.getEmail(),
                    user.getPhone(),
                    user.getRole(),
                    user.isActive() ? "Active" : "Inactive",
                    user.getCreatedAt() != null ? dateFormat.format(user.getCreatedAt()) : "",
                    user.getLastLogin() != null ? dateFormat.format(user.getLastLogin()) : "Never"
            };
            tableModel.addRow(row);
        }
    }

    public void showAddDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New User", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();

        String[] roles = {"USER", "ADMIN"};
        JComboBox<String> roleComboBox = new JComboBox<>(roles);

        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Confirm Password:"));
        panel.add(confirmPasswordField);
        panel.add(new JLabel("Role:"));
        panel.add(roleComboBox);

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        saveButton.addActionListener(e -> {
            // Validate input
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            String role = (String) roleComboBox.getSelectedItem();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "Name, Email, and Password are required fields.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(dialog,
                        "Passwords do not match.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Create new user
            User user = new User();
            user.setName(name);
            user.setEmail(email);
            user.setPhone(phone);
            user.setRole(role);
            user.setActive(true);

            // Register user with password
            try {
                boolean success = authService.registerUser(user, password);
                if (success) {
                    JOptionPane.showMessageDialog(dialog,
                            "User added successfully.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshData();
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Failed to add user.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Error adding user: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setLayout(new BorderLayout());
        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showEditDialog(User user) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit User", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField(user.getName());
        JTextField emailField = new JTextField(user.getEmail());
        JTextField phoneField = new JTextField(user.getPhone() != null ? user.getPhone() : "");

        String[] roles = {"USER", "ADMIN"};
        JComboBox<String> roleComboBox = new JComboBox<>(roles);
        roleComboBox.setSelectedItem(user.getRole());

        JCheckBox activeCheckBox = new JCheckBox("Active", user.isActive());

        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);
        panel.add(new JLabel("Role:"));
        panel.add(roleComboBox);
        panel.add(new JLabel("Status:"));
        panel.add(activeCheckBox);

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        JButton changePasswordButton = new JButton("Change Password");

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(changePasswordButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        saveButton.addActionListener(e -> {
            // Validate input
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String role = (String) roleComboBox.getSelectedItem();
            boolean isActive = activeCheckBox.isSelected();

            if (name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "Name and Email are required fields.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Update user
            user.setName(name);
            user.setEmail(email);
            user.setPhone(phone);
            user.setRole(role);
            user.setActive(isActive);

            // Save changes
            boolean success = userService.updateUser(user);

            if (success) {
                JOptionPane.showMessageDialog(dialog,
                        "User updated successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refreshData();
            } else {
                JOptionPane.showMessageDialog(dialog,
                        "Failed to update user.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        changePasswordButton.addActionListener(e -> {
            showChangePasswordDialog(user);
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setLayout(new BorderLayout());
        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showChangePasswordDialog(User user) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Change Password", true);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPasswordField currentPasswordField = new JPasswordField();
        JPasswordField newPasswordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();

        panel.add(new JLabel("Current Password:"));
        panel.add(currentPasswordField);
        panel.add(new JLabel("New Password:"));
        panel.add(newPasswordField);
        panel.add(new JLabel("Confirm New Password:"));
        panel.add(confirmPasswordField);

        JButton saveButton = new JButton("Change Password");
        JButton cancelButton = new JButton("Cancel");

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        saveButton.addActionListener(e -> {
            String currentPassword = new String(currentPasswordField.getPassword());
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "All password fields are required.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(dialog,
                        "New passwords do not match.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                boolean success = authService.changePassword(user.getUserId(), currentPassword, newPassword);
                if (success) {
                    JOptionPane.showMessageDialog(dialog,
                            "Password changed successfully.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Failed to change password. Check your current password.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Error changing password: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setLayout(new BorderLayout());
        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showUserDetails(User user) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "User Details", true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create details panel
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new GridLayout(8, 2, 10, 10));

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        detailsPanel.add(new JLabel("User ID:"));
        detailsPanel.add(new JLabel(String.valueOf(user.getUserId())));
        detailsPanel.add(new JLabel("Name:"));
        detailsPanel.add(new JLabel(user.getName()));
        detailsPanel.add(new JLabel("Email:"));
        detailsPanel.add(new JLabel(user.getEmail()));
        detailsPanel.add(new JLabel("Phone:"));
        detailsPanel.add(new JLabel(user.getPhone() != null ? user.getPhone() : ""));
        detailsPanel.add(new JLabel("Role:"));
        detailsPanel.add(new JLabel(user.getRole()));
        detailsPanel.add(new JLabel("Status:"));
        detailsPanel.add(new JLabel(user.isActive() ? "Active" : "Inactive"));
        detailsPanel.add(new JLabel("Created Date:"));
        detailsPanel.add(new JLabel(user.getCreatedAt() != null ? dateFormat.format(user.getCreatedAt()) : ""));
        detailsPanel.add(new JLabel("Last Login:"));
        detailsPanel.add(new JLabel(user.getLastLogin() != null ? dateFormat.format(user.getLastLogin()) : "Never"));

        // Create close button
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());

        JButton viewPortfolioButton = new JButton("View Portfolio");
        viewPortfolioButton.addActionListener(e -> {
            dialog.dispose();
            // Show portfolio for this user
            // This would typically open the portfolio panel with this user selected
            showUserPortfolio(user);
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(viewPortfolioButton);
        buttonPanel.add(closeButton);

        panel.add(new JLabel("User Details", JLabel.CENTER), BorderLayout.NORTH);
        panel.add(detailsPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showUserPortfolio(User user) {
        // Create a temporary frame to show the portfolio
        JFrame portfolioFrame = new JFrame("Portfolio for " + user.getName());
        portfolioFrame.setSize(800, 600);
        portfolioFrame.setLocationRelativeTo(null);

        // Create a portfolio panel specifically for this user
        PortfolioPanel portfolioPanel = new PortfolioPanel();

        // Set the user selection to our user
        portfolioPanel.selectUser(user.getUserId());

        portfolioFrame.add(portfolioPanel);
        portfolioFrame.setVisible(true);
    }
}