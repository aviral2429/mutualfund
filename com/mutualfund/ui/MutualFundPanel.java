package com.mutualfund.ui;

import com.mutualfund.model.MutualFund;
import com.mutualfund.service.MutualFundService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class MutualFundPanel extends JPanel {

    private MutualFundService fundService;
    private JTable fundTable;
    private DefaultTableModel tableModel;

    public MutualFundPanel() {
        fundService = new MutualFundService();

        setLayout(new BorderLayout());

        // Create the table
        createTable();

        // Create buttons panel
        JPanel buttonsPanel = createButtonsPanel();

        // Add components to panel
        add(new JScrollPane(fundTable), BorderLayout.CENTER);
        add(buttonsPanel, BorderLayout.SOUTH);

        // Load initial data
        refreshData();
    }

    private void createTable() {
        // Define column names
        String[] columnNames = {
                "ID", "Fund Name", "Category", "Risk Level", "NAV (₹)",
                "Inception Date", "Fund Manager", "Expense Ratio (%)"
        };

        // Create table model
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };

        // Create table with the model
        fundTable = new JTable(tableModel);
        fundTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        fundTable.setRowHeight(25);
        fundTable.getTableHeader().setReorderingAllowed(false);
    }

    private JPanel createButtonsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.RIGHT));

        JButton addButton = new JButton("Add Fund");
        JButton editButton = new JButton("Edit Fund");
        JButton deleteButton = new JButton("Delete Fund");
        JButton viewButton = new JButton("View Details");

        addButton.addActionListener(e -> showAddDialog());

        editButton.addActionListener(e -> {
            int selectedRow = fundTable.getSelectedRow();
            if (selectedRow >= 0) {
                int fundId = (int) fundTable.getValueAt(selectedRow, 0);
                MutualFund fund = fundService.getFundById(fundId);
                if (fund != null) {
                    showEditDialog(fund);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Please select a fund to edit.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        deleteButton.addActionListener(e -> {
            int selectedRow = fundTable.getSelectedRow();
            if (selectedRow >= 0) {
                int fundId = (int) fundTable.getValueAt(selectedRow, 0);
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to delete this fund?",
                        "Confirm Deletion", JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    boolean success = fundService.deleteFund(fundId);
                    if (success) {
                        JOptionPane.showMessageDialog(this,
                                "Fund deleted successfully.",
                                "Success", JOptionPane.INFORMATION_MESSAGE);
                        refreshData();
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Failed to delete fund.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Please select a fund to delete.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        viewButton.addActionListener(e -> {
            int selectedRow = fundTable.getSelectedRow();
            if (selectedRow >= 0) {
                int fundId = (int) fundTable.getValueAt(selectedRow, 0);
                MutualFund fund = fundService.getFundById(fundId);
                if (fund != null) {
                    showFundDetails(fund);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Please select a fund to view.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        panel.add(addButton);
        panel.add(editButton);
        panel.add(deleteButton);
        panel.add(viewButton);

        return panel;
    }

    public void refreshData() {
        // Clear existing data
        tableModel.setRowCount(0);

        // Get all funds from service
        List<MutualFund> funds = fundService.getAllFunds();

        // Format for date display
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        // Add funds to table
        for (MutualFund fund : funds) {
            Object[] row = {
                    fund.getFundId(),
                    fund.getFundName(),
                    fund.getFundCategory(),
                    fund.getRiskLevel(),
                    fund.getNav(),
                    dateFormat.format(fund.getInceptionDate()),
                    fund.getFundManager(),
                    fund.getExpenseRatio()
            };
            tableModel.addRow(row);
        }
    }

    public void showAddDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Fund", true);
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(8, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField();

        String[] categories = {"Equity", "Debt", "Hybrid", "Index", "ELSS", "Liquid"};
        JComboBox<String> categoryCombo = new JComboBox<>(categories);

        String[] riskLevels = {"Low", "Medium", "High", "Very High"};
        JComboBox<String> riskCombo = new JComboBox<>(riskLevels);

        JTextField navField = new JTextField();
        JTextField dateField = new JTextField("yyyy-MM-dd");
        JTextField managerField = new JTextField();
        JTextField expenseField = new JTextField();

        panel.add(new JLabel("Fund Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Category:"));
        panel.add(categoryCombo);
        panel.add(new JLabel("Risk Level:"));
        panel.add(riskCombo);
        panel.add(new JLabel("NAV (₹):"));
        panel.add(navField);
        panel.add(new JLabel("Inception Date:"));
        panel.add(dateField);
        panel.add(new JLabel("Fund Manager:"));
        panel.add(managerField);
        panel.add(new JLabel("Expense Ratio (%):"));
        panel.add(expenseField);

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        saveButton.addActionListener(e -> {
            try {
                // Validate input
                String name = nameField.getText().trim();
                String category = (String) categoryCombo.getSelectedItem();
                String risk = (String) riskCombo.getSelectedItem();
                double nav = Double.parseDouble(navField.getText().trim());
                Date date = new SimpleDateFormat("yyyy-MM-dd").parse(dateField.getText().trim());
                String manager = managerField.getText().trim();
                double expense = Double.parseDouble(expenseField.getText().trim());

                // Create new fund
                MutualFund fund = new MutualFund();
                fund.setFundName(name);
                fund.setFundCategory(category);
                fund.setRiskLevel(risk);
                fund.setNav(nav);
                fund.setInceptionDate(date);
                fund.setFundManager(manager);
                fund.setExpenseRatio(expense);

                // Save fund
                boolean success = fundService.addFund(fund);

                if (success) {
                    JOptionPane.showMessageDialog(dialog,
                            "Fund added successfully.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshData();
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Failed to add fund.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Invalid number format. Please check your input.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (ParseException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Invalid date format. Please use yyyy-MM-dd format.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setLayout(new BorderLayout());
        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showEditDialog(MutualFund fund) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Fund", true);
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(8, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField(fund.getFundName());

        String[] categories = {"Equity", "Debt", "Hybrid", "Index", "ELSS", "Liquid"};
        JComboBox<String> categoryCombo = new JComboBox<>(categories);
        categoryCombo.setSelectedItem(fund.getFundCategory());

        String[] riskLevels = {"Low", "Medium", "High", "Very High"};
        JComboBox<String> riskCombo = new JComboBox<>(riskLevels);
        riskCombo.setSelectedItem(fund.getRiskLevel());

        JTextField navField = new JTextField(String.valueOf(fund.getNav()));
        JTextField dateField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(fund.getInceptionDate()));
        JTextField managerField = new JTextField(fund.getFundManager());
        JTextField expenseField = new JTextField(String.valueOf(fund.getExpenseRatio()));

        panel.add(new JLabel("Fund Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Category:"));
        panel.add(categoryCombo);
        panel.add(new JLabel("Risk Level:"));
        panel.add(riskCombo);
        panel.add(new JLabel("NAV (₹):"));
        panel.add(navField);
        panel.add(new JLabel("Inception Date:"));
        panel.add(dateField);
        panel.add(new JLabel("Fund Manager:"));
        panel.add(managerField);
        panel.add(new JLabel("Expense Ratio (%):"));
        panel.add(expenseField);

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        saveButton.addActionListener(e -> {
            try {
                // Validate input
                String name = nameField.getText().trim();
                String category = (String) categoryCombo.getSelectedItem();
                String risk = (String) riskCombo.getSelectedItem();
                double nav = Double.parseDouble(navField.getText().trim());
                Date date = new SimpleDateFormat("yyyy-MM-dd").parse(dateField.getText().trim());
                String manager = managerField.getText().trim();
                double expense = Double.parseDouble(expenseField.getText().trim());

                // Update fund
                fund.setFundName(name);
                fund.setFundCategory(category);
                fund.setRiskLevel(risk);
                fund.setNav(nav);
                fund.setInceptionDate(date);
                fund.setFundManager(manager);
                fund.setExpenseRatio(expense);

                // Save changes
                boolean success = fundService.updateFund(fund);

                if (success) {
                    JOptionPane.showMessageDialog(dialog,
                            "Fund updated successfully.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshData();
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Failed to update fund.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Invalid number format. Please check your input.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (ParseException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Invalid date format. Please use yyyy-MM-dd format.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setLayout(new BorderLayout());
        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showFundDetails(MutualFund fund) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Fund Details", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create details panel
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new GridLayout(8, 2, 10, 10));

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        detailsPanel.add(new JLabel("Fund ID:"));
        detailsPanel.add(new JLabel(String.valueOf(fund.getFundId())));
        detailsPanel.add(new JLabel("Fund Name:"));
        detailsPanel.add(new JLabel(fund.getFundName()));
        detailsPanel.add(new JLabel("Category:"));
        detailsPanel.add(new JLabel(fund.getFundCategory()));
        detailsPanel.add(new JLabel("Risk Level:"));
        detailsPanel.add(new JLabel(fund.getRiskLevel()));
        detailsPanel.add(new JLabel("NAV (₹):"));
        detailsPanel.add(new JLabel(String.valueOf(fund.getNav())));
        detailsPanel.add(new JLabel("Inception Date:"));
        detailsPanel.add(new JLabel(dateFormat.format(fund.getInceptionDate())));
        detailsPanel.add(new JLabel("Fund Manager:"));
        detailsPanel.add(new JLabel(fund.getFundManager()));
        detailsPanel.add(new JLabel("Expense Ratio (%):"));
        detailsPanel.add(new JLabel(String.valueOf(fund.getExpenseRatio())));

        // Create close button
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(closeButton);

        panel.add(new JLabel("Mutual Fund Details", JLabel.CENTER), BorderLayout.NORTH);
        panel.add(detailsPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }
}