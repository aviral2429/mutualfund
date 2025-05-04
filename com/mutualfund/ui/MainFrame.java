package com.mutualfund.ui;

import com.mutualfund.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Date;
import java.text.SimpleDateFormat;

public class MainFrame extends JFrame {

    private JTabbedPane tabbedPane;
    private MutualFundPanel mutualFundPanel;
    private UserPanel userPanel;
    private PortfolioPanel portfolioPanel;

    private User currentUser;
    private JLabel statusLabel;
    private Timer statusTimer;

    public MainFrame() {
        setTitle("Mutual Fund Management System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);

        // Add window close handler
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int result = JOptionPane.showConfirmDialog(
                        MainFrame.this,
                        "Are you sure you want to exit?",
                        "Exit Confirmation",
                        JOptionPane.YES_NO_OPTION);
                if (result == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });

        // Set up the menu
        setupMenu();

        // Initialize components
        initComponents();

        // Layout
        setupLayout();

        // Setup status update timer
        setupStatusTimer();
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        updateTitle();
    }

    private void setupMenu() {
        JMenuBar menuBar = new JMenuBar();

        // File menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem dashboardItem = new JMenuItem("Dashboard");
        JMenuItem exitItem = new JMenuItem("Exit");

        dashboardItem.addActionListener(e -> showDashboard());
        exitItem.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to exit?",
                    "Exit Confirmation",
                    JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        fileMenu.add(dashboardItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // Fund Management menu
        JMenu fundMenu = new JMenu("Fund Management");
        JMenuItem viewFundsItem = new JMenuItem("View All Funds");
        JMenuItem addFundItem = new JMenuItem("Add New Fund");
        JMenuItem fundReportItem = new JMenuItem("Generate Fund Report");

        viewFundsItem.addActionListener(e -> tabbedPane.setSelectedComponent(mutualFundPanel));
        addFundItem.addActionListener(e -> {
            tabbedPane.setSelectedComponent(mutualFundPanel);
            mutualFundPanel.showAddDialog();
        });
        fundReportItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Fund report functionality would be implemented here.",
                "Fund Report", JOptionPane.INFORMATION_MESSAGE));

        fundMenu.add(viewFundsItem);
        fundMenu.add(addFundItem);
        fundMenu.add(fundReportItem);

        // User Management menu
        JMenu userMenu = new JMenu("User Management");
        JMenuItem viewUsersItem = new JMenuItem("View All Users");
        JMenuItem addUserItem = new JMenuItem("Add New User");
        JMenuItem myAccountItem = new JMenuItem("My Account");

        viewUsersItem.addActionListener(e -> tabbedPane.setSelectedComponent(userPanel));
        addUserItem.addActionListener(e -> {
            tabbedPane.setSelectedComponent(userPanel);
            userPanel.showAddDialog();
        });
        myAccountItem.addActionListener(e -> showMyAccount());

        userMenu.add(viewUsersItem);
        userMenu.add(addUserItem);
        userMenu.addSeparator();
        userMenu.add(myAccountItem);

        // Portfolio menu
        JMenu portfolioMenu = new JMenu("Portfolio");
        JMenuItem viewPortfolioItem = new JMenuItem("View Portfolio");
        JMenuItem addInvestmentItem = new JMenuItem("Add New Investment");
        JMenuItem portfolioAnalysisItem = new JMenuItem("Portfolio Analysis");

        viewPortfolioItem.addActionListener(e -> {
            tabbedPane.setSelectedComponent(portfolioPanel);
            if (currentUser != null) {
                portfolioPanel.selectUser(currentUser.getUserId());
            }
        }
    });

        addInvestmentItem.addActionListener(e -> {
        tabbedPane.setSelectedComponent(portfolioPanel);
        portfolioPanel.showAddDialog();
    });

        portfolioAnalysisItem.addActionListener(e -> {
        // We would typically have a dedicated analysis panel, but for now just show portfolio
        tabbedPane.setSelectedComponent(portfolioPanel);
    });

        portfolioMenu.add(viewPortfolioItem);
        portfolioMenu.add(addInvestmentItem);
        portfolioMenu.add(portfolioAnalysisItem);

    // Help menu
    JMenu helpMenu = new JMenu("Help");
    JMenuItem aboutItem = new JMenuItem("About");
    JMenuItem helpItem = new JMenuItem("Help Contents");

        aboutItem.addActionListener(e -> {
        JOptionPane.showMessageDialog(this,
                "Mutual Fund Management System\nVersion 1.0\n© 2025\n\n" +
                        "A comprehensive system for managing mutual funds and investments.\n" +
                        "Developed for educational purposes.",
                "About", JOptionPane.INFORMATION_MESSAGE);
    });

        helpItem.addActionListener(e -> {
        JOptionPane.showMessageDialog(this,
                "Help documentation would be displayed here.\n" +
                        "This would include user manuals and tutorials.",
                "Help Contents", JOptionPane.INFORMATION_MESSAGE);
    });

        helpMenu.add(helpItem);
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(fundMenu);
        menuBar.add(userMenu);
        menuBar.add(portfolioMenu);
        menuBar.add(helpMenu);
    setJMenuBar(menuBar);
}

private void initComponents() {
    tabbedPane = new JTabbedPane();

    // Initialize panels
    mutualFundPanel = new MutualFundPanel();
    userPanel = new UserPanel();
    portfolioPanel = new PortfolioPanel();

    // Add panels to tabbed pane
    tabbedPane.addTab("Dashboard", createDashboardPanel());
    tabbedPane.addTab("Mutual Funds", new ImageIcon(), mutualFundPanel, "View and manage mutual funds");
    tabbedPane.addTab("Users", new ImageIcon(), userPanel, "View and manage users");
    tabbedPane.addTab("Portfolio", new ImageIcon(), portfolioPanel, "View and manage user portfolios");

    // Status bar label
    statusLabel = new JLabel("Ready");
}

private void setupLayout() {
    setLayout(new BorderLayout());
    add(createToolBar(), BorderLayout.NORTH);
    add(tabbedPane, BorderLayout.CENTER);
    add(createStatusBar(), BorderLayout.SOUTH);
}

private JToolBar createToolBar() {
    JToolBar toolBar = new JToolBar();
    toolBar.setFloatable(false);

    JButton refreshButton = new JButton("Refresh");
    refreshButton.setIcon(UIManager.getIcon("FileView.refreshIcon"));
    refreshButton.setToolTipText("Refresh current view");

    JButton addButton = new JButton("Add New");
    addButton.setIcon(UIManager.getIcon("FileView.fileIcon"));
    addButton.setToolTipText("Add new item");

    JButton searchButton = new JButton("Search");
    searchButton.setIcon(UIManager.getIcon("FileView.directoryIcon"));
    searchButton.setToolTipText("Search");

    JButton reportButton = new JButton("Reports");
    reportButton.setIcon(UIManager.getIcon("FileView.computerIcon"));
    reportButton.setToolTipText("Generate reports");

    refreshButton.addActionListener(e -> {
        int selectedIndex = tabbedPane.getSelectedIndex();
        if (selectedIndex == 1) {
            mutualFundPanel.refreshData();
            updateStatus("Mutual fund data refreshed");
        } else if (selectedIndex == 2) {
            userPanel.refreshData();
            updateStatus("User data refreshed");
        } else if (selectedIndex == 3) {
            portfolioPanel.refreshData();
            updateStatus("Portfolio data refreshed");
        } else {
            refreshDashboard();
            updateStatus("Dashboard refreshed");
        }
    });

    addButton.addActionListener(e -> {
        int selectedIndex = tabbedPane.getSelectedIndex();
        if (selectedIndex == 1) {
            mutualFundPanel.showAddDialog();
            updateStatus("Adding new mutual fund");
        } else if (selectedIndex == 2) {
            userPanel.showAddDialog();
            updateStatus("Adding new user");
        } else if (selectedIndex == 3) {
            portfolioPanel.showAddDialog();
            updateStatus("Adding new investment");
        }
    });

    searchButton.addActionListener(e -> {
        String searchTerm = JOptionPane.showInputDialog(this,
                "Enter search term:",
                "Search",
                JOptionPane.QUESTION_MESSAGE);

        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            updateStatus("Searching for: " + searchTerm);
            JOptionPane.showMessageDialog(this,
                    "Search functionality would be implemented here.\n" +
                            "This would search across funds, users, and investments.",
                    "Search Results",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    });

    reportButton.addActionListener(e -> {
        showReportsDialog();
    });

    toolBar.add(refreshButton);
    toolBar.addSeparator();
    toolBar.add(addButton);
    toolBar.addSeparator();
    toolBar.add(searchButton);
    toolBar.addSeparator();
    toolBar.add(reportButton);

    return toolBar;
}

private JPanel createStatusBar() {
    JPanel statusBar = new JPanel();
    statusBar.setBorder(BorderFactory.createLoweredBevelBorder());
    statusBar.setLayout(new BorderLayout());

    statusBar.add(statusLabel, BorderLayout.WEST);

    // Add date/time to the right
    JLabel dateTimeLabel = new JLabel();
    updateDateTime(dateTimeLabel);
    statusBar.add(dateTimeLabel, BorderLayout.EAST);

    return statusBar;
}

private void updateStatus(String status) {
    statusLabel.setText(status);

    // Reset status after 3 seconds
    if (statusTimer != null && statusTimer.isRunning()) {
        statusTimer.restart();
    }
}

private void setupStatusTimer() {
    statusTimer = new Timer(3000, (ActionEvent e) -> {
        statusLabel.setText("Ready");
    });
    statusTimer.setRepeats(false);
}

private void updateDateTime(JLabel label) {
    SimpleDateFormat sdf = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss");
    label.setText(sdf.format(new Date()) + " ");

    // Update every second
    Timer timer = new Timer(1000, (ActionEvent e) -> {
        label.setText(sdf.format(new Date()) + " ");
    });
    timer.start();
}

private void updateTitle() {
    if (currentUser != null) {
        setTitle("Mutual Fund Management System - " + currentUser.getName() +
                (currentUser.isAdmin() ? " (Admin)" : ""));
    } else {
        setTitle("Mutual Fund Management System");
    }
}

private JPanel createDashboardPanel() {
    JPanel dashboardPanel = new JPanel(new BorderLayout());

    // Welcome panel
    JPanel welcomePanel = new JPanel();
    welcomePanel.setLayout(new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));
    welcomePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

    JLabel welcomeLabel = new JLabel("Welcome to Mutual Fund Management System");
    welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
    welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel subLabel = new JLabel("Manage your mutual funds and investments");
    subLabel.setFont(new Font("Arial", Font.PLAIN, 16));
    subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

    welcomePanel.add(welcomeLabel);
    welcomePanel.add(Box.createRigidArea(new Dimension(0, 10)));
    welcomePanel.add(subLabel);

    // Quick access panel with buttons
    JPanel quickAccessPanel = new JPanel(new GridLayout(2, 3, 10, 10));
    quickAccessPanel.setBorder(BorderFactory.createTitledBorder("Quick Access"));

    // Create buttons for quick access
    JButton viewFundsButton = new JButton("View Mutual Funds");
    JButton addFundButton = new JButton("Add New Fund");
    JButton viewUsersButton = new JButton("View Users");
    JButton addUserButton = new JButton("Add New User");
    JButton viewPortfolioButton = new JButton("View Portfolio");
    JButton addInvestmentButton = new JButton("Add Investment");

    // Add action listeners
    viewFundsButton.addActionListener(e -> tabbedPane.setSelectedComponent(mutualFundPanel));
    addFundButton.addActionListener(e -> {
        tabbedPane.setSelectedComponent(mutualFundPanel);
        mutualFundPanel.showAddDialog();
    });
    viewUsersButton.addActionListener(e -> tabbedPane.setSelectedComponent(userPanel));
    addUserButton.addActionListener(e -> {
        tabbedPane.setSelectedComponent(userPanel);
        userPanel.showAddDialog();
    });
    viewPortfolioButton.addActionListener(e -> tabbedPane.setSelectedComponent(portfolioPanel));
    addInvestmentButton.addActionListener(e -> {
        tabbedPane.setSelectedComponent(portfolioPanel);
        portfolioPanel.showAddDialog();
    });

    // Add buttons to panel
    quickAccessPanel.add(viewFundsButton);
    quickAccessPanel.add(addFundButton);
    quickAccessPanel.add(viewUsersButton);
    quickAccessPanel.add(addUserButton);
    quickAccessPanel.add(viewPortfolioButton);
    quickAccessPanel.add(addInvestmentButton);

    // Stats panel
    JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 10));
    statsPanel.setBorder(BorderFactory.createTitledBorder("System Statistics"));

    // Fund stats
    JPanel fundStatsPanel = new JPanel();
    fundStatsPanel.setLayout(new BoxLayout(fundStatsPanel, BoxLayout.Y_AXIS));
    fundStatsPanel.setBorder(BorderFactory.createTitledBorder("Mutual Funds"));

    JLabel totalFundsLabel = new JLabel("Total Funds: 3");
    JLabel equityFundsLabel = new JLabel("Equity Funds: 1");
    JLabel debtFundsLabel = new JLabel("Debt Funds: 1");
    JLabel hybridFundsLabel = new JLabel("Hybrid Funds: 1");

    fundStatsPanel.add(totalFundsLabel);
    fundStatsPanel.add(equityFundsLabel);
    fundStatsPanel.add(debtFundsLabel);
    fundStatsPanel.add(hybridFundsLabel);

    // User stats
    JPanel userStatsPanel = new JPanel();
    userStatsPanel.setLayout(new BoxLayout(userStatsPanel, BoxLayout.Y_AXIS));
    userStatsPanel.setBorder(BorderFactory.createTitledBorder("Users"));

    JLabel totalUsersLabel = new JLabel("Total Users: 2");
    JLabel adminUsersLabel = new JLabel("Admin Users: 1");
    JLabel regularUsersLabel = new JLabel("Regular Users: 1");
    JLabel activeUsersLabel = new JLabel("Active Users: 2");

    userStatsPanel.add(totalUsersLabel);
    userStatsPanel.add(adminUsersLabel);
    userStatsPanel.add(regularUsersLabel);
    userStatsPanel.add(activeUsersLabel);

    // Investment stats
    JPanel investmentStatsPanel = new JPanel();
    investmentStatsPanel.setLayout(new BoxLayout(investmentStatsPanel, BoxLayout.Y_AXIS));
    investmentStatsPanel.setBorder(BorderFactory.createTitledBorder("Investments"));

    JLabel totalInvestmentsLabel = new JLabel("Total Investments: 0");
    JLabel totalValueLabel = new JLabel("Total Value: ₹0.00");
    JLabel avgReturnLabel = new JLabel("Average Return: 0.00%");
    JLabel lastInvestmentLabel = new JLabel("Last Investment: None");

    investmentStatsPanel.add(totalInvestmentsLabel);
    investmentStatsPanel.add(totalValueLabel);
    investmentStatsPanel.add(avgReturnLabel);
    investmentStatsPanel.add(lastInvestmentLabel);

    // Add all stats panels
    statsPanel.add(fundStatsPanel);
    statsPanel.add(userStatsPanel);
    statsPanel.add(investmentStatsPanel);

    // Main dashboard panel
    JPanel mainDashboardPanel = new JPanel(new BorderLayout());
    mainDashboardPanel.add(welcomePanel, BorderLayout.NORTH);
    mainDashboardPanel.add(quickAccessPanel, BorderLayout.CENTER);
    mainDashboardPanel.add(statsPanel, BorderLayout.SOUTH);

    // Add to scroll pane in case screen is small
    JScrollPane scrollPane = new JScrollPane(mainDashboardPanel);
    dashboardPanel.add(scrollPane, BorderLayout.CENTER);

    return dashboardPanel;
}

private void refreshDashboard() {
    // This would fetch updated statistics and refresh the dashboard
    // For now just show a message
    JOptionPane.showMessageDialog(this,
            "Dashboard would be refreshed with latest statistics.",
            "Refresh Dashboard", JOptionPane.INFORMATION_MESSAGE);
}

private void showDashboard() {
    tabbedPane.setSelectedIndex(0); // Dashboard is the first tab
}

private void showMyAccount() {
    if (currentUser != null) {
        JDialog dialog = new JDialog(this, "My Account", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // User details panel
        JPanel detailsPanel = new JPanel(new GridLayout(5, 2, 10, 10));

        detailsPanel.add(new JLabel("Name:"));
        detailsPanel.add(new JLabel(currentUser.getName()));

        detailsPanel.add(new JLabel("Email:"));
        detailsPanel.add(new JLabel(currentUser.getEmail()));

        detailsPanel.add(new JLabel("Role:"));
        detailsPanel.add(new JLabel(currentUser.getRole()));

        detailsPanel.add(new JLabel("Status:"));
        detailsPanel.add(new JLabel(currentUser.isActive() ? "Active" : "Inactive"));

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        detailsPanel.add(new JLabel("Last Login:"));
        detailsPanel.add(new JLabel(currentUser.getLastLogin() != null ?
                sdf.format(currentUser.getLastLogin()) : "Never"));

        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton changePasswordButton = new JButton("Change Password");
        JButton closeButton = new JButton("Close");

        changePasswordButton.addActionListener(e -> {
            // Show change password dialog
            JOptionPane.showMessageDialog(dialog,
                    "Change password functionality would be implemented here.",
                    "Change Password", JOptionPane.INFORMATION_MESSAGE);
        });

        closeButton.addActionListener(e -> dialog.dispose());

        buttonsPanel.add(changePasswordButton);
        buttonsPanel.add(closeButton);

        // Add to main panel
        panel.add(new JLabel("My Account", JLabel.CENTER), BorderLayout.NORTH);
        panel.add(detailsPanel, BorderLayout.CENTER);
        panel.add(buttonsPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    } else {
        JOptionPane.showMessageDialog(this,
                "No user is currently logged in.",
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}

private void showReportsDialog() {
    JDialog dialog = new JDialog(this, "Reports", true);
    dialog.setSize(400, 300);
    dialog.setLocationRelativeTo(this);

    JPanel panel = new JPanel(new BorderLayout());
    panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    // Create reports list
    DefaultListModel<String> listModel = new DefaultListModel<>();
    listModel.addElement("Mutual Fund Performance Report");
    listModel.addElement("User Activity Report");
    listModel.addElement("Portfolio Valuation Report");
    listModel.addElement("Investment Returns Report");
    listModel.addElement("Risk Analysis Report");

    JList<String> reportsList = new JList<>(listModel);
    reportsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    reportsList.setSelectedIndex(0);

    // Buttons panel
    JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

    JButton generateButton = new JButton("Generate Report");
    JButton closeButton = new JButton("Close");

    generateButton.addActionListener(e -> {
        String selectedReport = reportsList.getSelectedValue();
        if (selectedReport != null) {
            JOptionPane.showMessageDialog(dialog,
                    "Generating report: " + selectedReport + "\n" +
                            "This would generate a PDF or Excel report.",
                    "Generate Report", JOptionPane.INFORMATION_MESSAGE);
        }
    });

    closeButton.addActionListener(e -> dialog.dispose());

    buttonsPanel.add(generateButton);
    buttonsPanel.add(closeButton);

    // Add to main panel
    panel.add(new JLabel("Select Report to Generate:", JLabel.CENTER), BorderLayout.NORTH);
    panel.add(new JScrollPane(reportsList), BorderLayout.CENTER);
    panel.add(buttonsPanel, BorderLayout.SOUTH);

    dialog.add(panel);
    dialog.setVisible(true);
}
}