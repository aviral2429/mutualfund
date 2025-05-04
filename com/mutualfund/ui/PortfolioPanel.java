package com.mutualfund.ui;

import com.mutualfund.dao.InvestmentDAO;
import com.mutualfund.model.Investment;
import com.mutualfund.model.MutualFund;
import com.mutualfund.model.User;
import com.mutualfund.service.MutualFundService;
import com.mutualfund.service.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class PortfolioPanel extends JPanel {

    private InvestmentDAO investmentDAO;
    private UserService userService;
    private MutualFundService fundService;

    private JComboBox<User> userComboBox;
    private JTable investmentTable;
    private DefaultTableModel tableModel;
    private JLabel totalValueLabel;
    private JLabel totalInvestmentLabel;
    private JLabel totalReturnsLabel;
    private JLabel returnsPercentLabel;

    private double totalValue = 0;
    private double totalInvestment = 0;

    public PortfolioPanel() {
        investmentDAO = new InvestmentDAO();
        userService = new UserService();
        fundService = new MutualFundService();

        setLayout(new BorderLayout());

        // Create user selection panel
        JPanel userSelectionPanel = createUserSelectionPanel();

        // Create the table
        createTable();

        // Create summary panel
        JPanel summaryPanel = createSummaryPanel();

        // Create buttons panel
        JPanel buttonsPanel = createButtonsPanel();

        // Add components to panel
        add(userSelectionPanel, BorderLayout.NORTH);
        add(new JScrollPane(investmentTable), BorderLayout.CENTER);
        add(summaryPanel, BorderLayout.EAST);
        add(buttonsPanel, BorderLayout.SOUTH);

        // Load users
        loadUserComboBox();
    }

    private JPanel createUserSelectionPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.LEFT));

        // Create user combo box
        userComboBox = new JComboBox<>();

        JButton viewButton = new JButton("View Portfolio");
        viewButton.addActionListener(e -> {
            User selectedUser = (User) userComboBox.getSelectedItem();
            if (selectedUser != null) {
                loadInvestments(selectedUser.getUserId());
            }
        });

        JButton refreshButton = new JButton("Refresh Users");
        refreshButton.addActionListener(e -> loadUserComboBox());

        panel.add(new JLabel("Select User:"));
        panel.add(userComboBox);
        panel.add(viewButton);
        panel.add(refreshButton);

        return panel;
    }

    private JPanel createSummaryPanel() {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createTitledBorder("Portfolio Summary"));
        panel.setPreferredSize(new Dimension(250, 0));
        panel.setLayout(new GridLayout(10, 1, 5, 10));

        totalValueLabel = new JLabel("Total Value: ₹0.00");
        totalInvestmentLabel = new JLabel("Total Investment: ₹0.00");
        totalReturnsLabel = new JLabel("Total Returns: ₹0.00");
        returnsPercentLabel = new JLabel("Returns %: 0.00%");

        panel.add(new JLabel("<html><b>Portfolio Statistics</b></html>"));
        panel.add(totalValueLabel);
        panel.add(totalInvestmentLabel);
        panel.add(totalReturnsLabel);
        panel.add(returnsPercentLabel);

        // Add some charts/distribution by fund type
        panel.add(new JLabel("<html><b>Asset Allocation</b></html>"));
        panel.add(new JLabel("Equity: 0%"));
        panel.add(new JLabel("Debt: 0%"));
        panel.add(new JLabel("Hybrid: 0%"));

        // Button to show detailed analysis
        JButton analysisButton = new JButton("Show Detailed Analysis");
        analysisButton.addActionListener(e -> showDetailedAnalysis());
        panel.add(analysisButton);

        return panel;
    }

    private void loadUserComboBox() {
        userComboBox.removeAllItems();

        List<User> users = userService.getAllUsers();
        for (User user : users) {
            userComboBox.addItem(user);
        }
    }

    private void createTable() {
        // Define column names
        String[] columnNames = {
                "ID", "Fund Name", "Units", "Purchase Date",
                "Purchase NAV", "Current NAV", "Current Value", "Returns (%)",
                "Fund Category", "Risk Level"
        };

        // Create table model
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex >= 2 && columnIndex <= 7 ? Double.class : Object.class;
            }
        };

        // Create table with the model
        investmentTable = new JTable(tableModel);
        investmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        investmentTable.setRowHeight(25);
        investmentTable.getTableHeader().setReorderingAllowed(false);
    }

    private JPanel createButtonsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.RIGHT));

        JButton addButton = new JButton("Add Investment");
        JButton editButton = new JButton("Edit Investment");
        JButton deleteButton = new JButton("Delete Investment");
        JButton viewSummaryButton = new JButton("View Portfolio Summary");
        JButton exportButton = new JButton("Export to CSV");

        addButton.addActionListener(e -> {
            User selectedUser = (User) userComboBox.getSelectedItem();
            if (selectedUser != null) {
                showAddDialog(selectedUser.getUserId());
            } else {
                JOptionPane.showMessageDialog(this,
                        "Please select a user first.",
                        "No User Selected", JOptionPane.WARNING_MESSAGE);
            }
        });

        editButton.addActionListener(e -> {
            int selectedRow = investmentTable.getSelectedRow();
            if (selectedRow >= 0) {
                int investmentId = (int) investmentTable.getValueAt(selectedRow, 0);
                Investment investment = investmentDAO.getInvestmentById(investmentId);
                if (investment != null) {
                    showEditDialog(investment);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Please select an investment to edit.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        deleteButton.addActionListener(e -> {
            int selectedRow = investmentTable.getSelectedRow();
            if (selectedRow >= 0) {
                int investmentId = (int) investmentTable.getValueAt(selectedRow, 0);
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to delete this investment?",
                        "Confirm Deletion", JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    boolean success = investmentDAO.deleteInvestment(investmentId);
                    if (success) {
                        JOptionPane.showMessageDialog(this,
                                "Investment deleted successfully.",
                                "Success", JOptionPane.INFORMATION_MESSAGE);

                        User selectedUser = (User) userComboBox.getSelectedItem();
                        if (selectedUser != null) {
                            loadInvestments(selectedUser.getUserId());
                        }
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Failed to delete investment.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Please select an investment to delete.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        viewSummaryButton.addActionListener(e -> {
            User selectedUser = (User) userComboBox.getSelectedItem();
            if (selectedUser != null) {
                showPortfolioSummary(selectedUser.getUserId());
            } else {
                JOptionPane.showMessageDialog(this,
                        "Please select a user first.",
                        "No User Selected", JOptionPane.WARNING_MESSAGE);
            }
        });

        exportButton.addActionListener(e -> {
            User selectedUser = (User) userComboBox.getSelectedItem();
            if (selectedUser != null) {
                exportPortfolioToCSV(selectedUser);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Please select a user first.",
                        "No User Selected", JOptionPane.WARNING_MESSAGE);
            }
        });

        panel.add(addButton);
        panel.add(editButton);
        panel.add(deleteButton);
        panel.add(viewSummaryButton);
        panel.add(exportButton);

        return panel;
    }

    private void loadInvestments(int userId) {
        // Clear existing data
        tableModel.setRowCount(0);

        // Reset summary values
        totalValue = 0;
        totalInvestment = 0;

        // Track allocation by category
        double equityValue = 0;
        double debtValue = 0;
        double hybridValue = 0;
        double otherValue = 0;

        // Get investments for user
        List<Investment> investments = investmentDAO.getInvestmentsByUserId(userId);

        // Format for date display
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        // Add investments to table
        for (Investment investment : investments) {
            // Get fund details
            MutualFund fund = fundService.getFundById(investment.getFundId());

            if (fund != null) {
                double currentNav = fund.getNav();
                double returnPercent = investment.calculateReturns(currentNav);

                // Calculate investment values
                double investmentAmount = investment.getUnits() * investment.getPurchaseNav();
                double currentValue = investment.getCurrentValue();

                // Update totals
                totalInvestment += investmentAmount;
                totalValue += currentValue;

                // Update category allocation
                String category = fund.getFundCategory().toLowerCase();
                if (category.contains("equity")) {
                    equityValue += currentValue;
                } else if (category.contains("debt")) {
                    debtValue += currentValue;
                } else if (category.contains("hybrid")) {
                    hybridValue += currentValue;
                } else {
                    otherValue += currentValue;
                }

                Object[] row = {
                        investment.getInvestmentId(),
                        fund.getFundName(),
                        investment.getUnits(),
                        dateFormat.format(investment.getPurchaseDate()),
                        investment.getPurchaseNav(),
                        currentNav,
                        currentValue,
                        returnPercent,
                        fund.getFundCategory(),
                        fund.getRiskLevel()
                };
                tableModel.addRow(row);
            }
        }

        // Update summary labels
        updateSummaryLabels();

        // Update allocation
        double totalAllocation = equityValue + debtValue + hybridValue + otherValue;
        if (totalAllocation > 0) {
            double equityPercent = (equityValue / totalAllocation) * 100;
            double debtPercent = (debtValue / totalAllocation) * 100;
            double hybridPercent = (hybridValue / totalAllocation) * 100;

            // Get the allocation labels and update them
            Component[] components = ((JPanel) totalValueLabel.getParent()).getComponents();
            for (int i = 0; i < components.length; i++) {
                if (components[i] instanceof JLabel) {
                    JLabel label = (JLabel) components[i];
                    String text = label.getText();
                    if (text.contains("Equity:")) {
                        label.setText(String.format("Equity: %.1f%%", equityPercent));
                    } else if (text.contains("Debt:")) {
                        label.setText(String.format("Debt: %.1f%%", debtPercent));
                    } else if (text.contains("Hybrid:")) {
                        label.setText(String.format("Hybrid: %.1f%%", hybridPercent));
                    }
                }
            }
        }
    }

    private void updateSummaryLabels() {
        totalValueLabel.setText(String.format("Total Value: ₹%.2f", totalValue));
        totalInvestmentLabel.setText(String.format("Total Investment: ₹%.2f", totalInvestment));

        double totalReturns = totalValue - totalInvestment;
        totalReturnsLabel.setText(String.format("Total Returns: ₹%.2f", totalReturns));

        double returnsPercent = totalInvestment > 0 ? (totalReturns / totalInvestment) * 100 : 0;
        returnsPercentLabel.setText(String.format("Returns %%: %.2f%%", returnsPercent));
    }

    public void refreshData() {
        User selectedUser = (User) userComboBox.getSelectedItem();
        if (selectedUser != null) {
            loadInvestments(selectedUser.getUserId());
        }
    }

    // Method to select a specific user - useful for integration with other panels
    public void selectUser(int userId) {
        for (int i = 0; i < userComboBox.getItemCount(); i++) {
            User user = userComboBox.getItemAt(i);
            if (user.getUserId() == userId) {
                userComboBox.setSelectedIndex(i);
                loadInvestments(userId);
                break;
            }
        }
    }

    public void showAddDialog(int userId) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Investment", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Get all funds for combo box
        List<MutualFund> funds = fundService.getAllFunds();
        JComboBox<MutualFund> fundComboBox = new JComboBox<>();
        for (MutualFund fund : funds) {
            fundComboBox.addItem(fund);
        }

        JTextField unitsField = new JTextField();
        JTextField dateField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        JTextField navField = new JTextField();

        fundComboBox.addActionListener(e -> {
            MutualFund selectedFund = (MutualFund) fundComboBox.getSelectedItem();
            if (selectedFund != null) {
                navField.setText(String.valueOf(selectedFund.getNav()));
            }
        });

        // Set initial NAV if a fund is selected
        if (fundComboBox.getItemCount() > 0) {
            MutualFund selectedFund = (MutualFund) fundComboBox.getSelectedItem();
            navField.setText(String.valueOf(selectedFund.getNav()));
        }

        panel.add(new JLabel("Fund:"));
        panel.add(fundComboBox);
        panel.add(new JLabel("Units:"));
        panel.add(unitsField);
        panel.add(new JLabel("Purchase Date:"));
        panel.add(dateField);
        panel.add(new JLabel("Purchase NAV:"));
        panel.add(navField);

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        saveButton.addActionListener(e -> {
            try {
                // Validate input
                MutualFund selectedFund = (MutualFund) fundComboBox.getSelectedItem();
                double units = Double.parseDouble(unitsField.getText().trim());
                Date date = new SimpleDateFormat("yyyy-MM-dd").parse(dateField.getText().trim());
                double purchaseNav = Double.parseDouble(navField.getText().trim());

                if (selectedFund == null) {
                    JOptionPane.showMessageDialog(dialog,
                            "Please select a fund.",
                            "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (units <= 0) {
                    JOptionPane.showMessageDialog(dialog,
                            "Units must be greater than zero.",
                            "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (purchaseNav <= 0) {
                    JOptionPane.showMessageDialog(dialog,
                            "NAV must be greater than zero.",
                            "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Create new investment
                Investment investment = new Investment();
                investment.setUserId(userId);
                investment.setFundId(selectedFund.getFundId());
                investment.setUnits(units);
                investment.setPurchaseDate(date);
                investment.setPurchaseNav(purchaseNav);

                // Save investment
                boolean success = investmentDAO.addInvestment(investment);

                if (success) {
                    JOptionPane.showMessageDialog(dialog,
                            "Investment added successfully.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadInvestments(userId);
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Failed to add investment.",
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

    private void showEditDialog(Investment investment) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Investment", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Get current fund
        MutualFund currentFund = fundService.getFundById(investment.getFundId());

        // Get all funds for combo box
        List<MutualFund> funds = fundService.getAllFunds();
        JComboBox<MutualFund> fundComboBox = new JComboBox<>();
        for (MutualFund fund : funds) {
            fundComboBox.addItem(fund);
            if (fund.getFundId() == investment.getFundId()) {
                fundComboBox.setSelectedItem(fund);
            }
        }

        JTextField unitsField = new JTextField(String.valueOf(investment.getUnits()));
        JTextField dateField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(investment.getPurchaseDate()));
        JTextField navField = new JTextField(String.valueOf(investment.getPurchaseNav()));

        panel.add(new JLabel("Fund:"));
        panel.add(fundComboBox);
        panel.add(new JLabel("Units:"));
        panel.add(unitsField);
        panel.add(new JLabel("Purchase Date:"));
        panel.add(dateField);
        panel.add(new JLabel("Purchase NAV:"));
        panel.add(navField);

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        saveButton.addActionListener(e -> {
            try {
                // Validate input
                MutualFund selectedFund = (MutualFund) fundComboBox.getSelectedItem();
                double units = Double.parseDouble(unitsField.getText().trim());
                Date date = new SimpleDateFormat("yyyy-MM-dd").parse(dateField.getText().trim());
                double purchaseNav = Double.parseDouble(navField.getText().trim());

                if (selectedFund == null) {
                    JOptionPane.showMessageDialog(dialog,
                            "Please select a fund.",
                            "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (units <= 0) {
                    JOptionPane.showMessageDialog(dialog,
                            "Units must be greater than zero.",
                            "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (purchaseNav <= 0) {
                    JOptionPane.showMessageDialog(dialog,
                            "NAV must be greater than zero.",
                            "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Update investment
                investment.setFundId(selectedFund.getFundId());
                investment.setUnits(units);
                investment.setPurchaseDate(date);
                investment.setPurchaseNav(purchaseNav);

                // Save changes
                boolean success = investmentDAO.updateInvestment(investment);

                if (success) {
                    JOptionPane.showMessageDialog(dialog,
                            "Investment updated successfully.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadInvestments(investment.getUserId());
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Failed to update investment.",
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

    // Overloaded method without parameters - for toolbar button
    public void showAddDialog() {
        User selectedUser = (User) userComboBox.getSelectedItem();
        if (selectedUser != null) {
            showAddDialog(selectedUser.getUserId());
        } else {
            JOptionPane.showMessageDialog(this,
                    "Please select a user first.",
                    "No User Selected", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showPortfolioSummary(int userId) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Portfolio Summary", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Get user details
        User user = userService.getUserById(userId);

        // Get portfolio summary
        List<Object[]> summaryData = investmentDAO.getPortfolioSummary(userId);

        // Create summary table
        String[] columnNames = {
                "Fund Name", "Category", "Risk Level", "Total Units", "Current NAV", "Current Value"
        };

        DefaultTableModel summaryModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex >= 3 && columnIndex <= 5 ? Double.class : Object.class;
            }
        };

        JTable summaryTable = new JTable(summaryModel);
        summaryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        summaryTable.setRowHeight(25);
        summaryTable.getTableHeader().setReorderingAllowed(false);

        // Calculate total portfolio value
        double totalValue = 0.0;

        // Add summary data to table
        for (Object[] row : summaryData) {
            summaryModel.addRow(row);
            totalValue += (double) row[5]; // Current Value column
        }

        // Create pie chart panel for asset allocation
        JPanel chartPanel = new JPanel();
        chartPanel.setBorder(BorderFactory.createTitledBorder("Asset Allocation"));
        chartPanel.setPreferredSize(new Dimension(0, 250));

        // Create total value label
        JLabel totalLabel = new JLabel("Total Portfolio Value: ₹" + String.format("%.2f", totalValue));
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel.setHorizontalAlignment(JLabel.RIGHT);

        // Create user info panel
        JPanel userInfoPanel = new JPanel();
        userInfoPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        userInfoPanel.add(new JLabel("User: " + user.getName() + " (" + user.getEmail() + ")"));

        // Create close button
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());

        JButton printButton = new JButton("Print Report");
        printButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(dialog,
                    "Print functionality would be implemented here",
                    "Print Report", JOptionPane.INFORMATION_MESSAGE);
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(printButton);
        buttonPanel.add(closeButton);

        panel.add(userInfoPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(summaryTable), BorderLayout.CENTER);
        panel.add(chartPanel, BorderLayout.SOUTH);
        panel.add(totalLabel, BorderLayout.AFTER_LAST_LINE);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showDetailedAnalysis() {
        User selectedUser = (User) userComboBox.getSelectedItem();
        if (selectedUser == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select a user first.",
                    "No User Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Portfolio Analysis for " + selectedUser.getName(), true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(this);

        JTabbedPane tabbedPane = new JTabbedPane();

        // Performance tab
        JPanel performancePanel = new JPanel(new BorderLayout());
        performancePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea performanceText = new JTextArea();
        performanceText.setEditable(false);
        performanceText.setLineWrap(true);
        performanceText.setWrapStyleWord(true);

        // Calculate performance metrics
        double returnPercent = totalInvestment > 0 ?
                ((totalValue - totalInvestment) / totalInvestment) * 100 : 0;

        StringBuilder perfText = new StringBuilder();
        perfText.append("Investment Summary for ").append(selectedUser.getName()).append("\n\n");
        perfText.append("Total Investment: ₹").append(String.format("%.2f", totalInvestment)).append("\n");
        perfText.append("Current Value: ₹").append(String.format("%.2f", totalValue)).append("\n");
        perfText.append("Total Profit/Loss: ₹").append(String.format("%.2f", totalValue - totalInvestment)).append("\n");
        perfText.append("Return Percentage: ").append(String.format("%.2f%%", returnPercent)).append("\n\n");

        // Add some analysis text
        if (returnPercent > 10) {
            perfText.append("Your portfolio is performing well with returns above 10%.");
        } else if (returnPercent > 0) {
            perfText.append("Your portfolio is showing positive returns but could be optimized for better performance.");
        } else {
            perfText.append("Your portfolio is currently showing negative returns. Consider reviewing your investment strategy.");
        }

        performanceText.setText(perfText.toString());
        performancePanel.add(new JScrollPane(performanceText), BorderLayout.CENTER);

        // Risk Analysis tab
        JPanel riskPanel = new JPanel(new BorderLayout());
        riskPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea riskText = new JTextArea();
        riskText.setEditable(false);
        riskText.setLineWrap(true);
        riskText.setWrapStyleWord(true);

        StringBuilder riskTextContent = new StringBuilder();
        riskTextContent.append("Risk Analysis for ").append(selectedUser.getName()).append("\n\n");

        // Count funds by risk level
        int highRisk = 0;
        int mediumRisk = 0;
        int lowRisk = 0;

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String riskLevel = (String) tableModel.getValueAt(i, 9); // Risk level column
            if (riskLevel.equalsIgnoreCase("High")) {
                highRisk++;
            } else if (riskLevel.equalsIgnoreCase("Medium")) {
                mediumRisk++;
            } else if (riskLevel.equalsIgnoreCase("Low")) {
                lowRisk++;
            }
        }

        riskTextContent.append("Risk Distribution:\n");
        riskTextContent.append("High Risk Funds: ").append(highRisk).append("\n");
        riskTextContent.append("Medium Risk Funds: ").append(mediumRisk).append("\n");
        riskTextContent.append("Low Risk Funds: ").append(lowRisk).append("\n\n");

        // Add analysis based on risk profile
        int total = highRisk + mediumRisk + lowRisk;
        if (total > 0) {
            double highPercent = (highRisk * 100.0) / total;
            double mediumPercent = (mediumRisk * 100.0) / total;
            double lowPercent = (lowRisk * 100.0) / total;

            riskTextContent.append("Your portfolio is:\n");
            riskTextContent.append(String.format("%.1f%% High Risk\n", highPercent));
            riskTextContent.append(String.format("%.1f%% Medium Risk\n", mediumPercent));
            riskTextContent.append(String.format("%.1f%% Low Risk\n\n", lowPercent));

            if (highPercent > 60) {
                riskTextContent.append("Your portfolio has a high risk profile. Consider diversifying with some lower risk funds for balance.");
            } else if (lowPercent > 60) {
                riskTextContent.append("Your portfolio has a conservative risk profile. You might want to consider some higher risk investments for potentially higher returns.");
            } else {
                riskTextContent.append("Your portfolio has a balanced risk profile, which is generally recommended for most investors.");
            }
        }

        riskText.setText(riskTextContent.toString());
        riskPanel.add(new JScrollPane(riskText), BorderLayout.CENTER);

        // Add tabs
        tabbedPane.addTab("Performance", performancePanel);
        tabbedPane.addTab("Risk Analysis", riskPanel);

        // Close button
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(closeButton);

        // Add components to dialog
        dialog.setLayout(new BorderLayout());
        dialog.add(tabbedPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void exportPortfolioToCSV(User user) {
        // This would typically save to a file, but for demo we'll just show a message
        JOptionPane.showMessageDialog(this,
                "Portfolio export functionality would save data to a CSV file.\n" +
                        "This would include all investments for " + user.getName() + ".",
                "Export to CSV", JOptionPane.INFORMATION_MESSAGE);
    }
}