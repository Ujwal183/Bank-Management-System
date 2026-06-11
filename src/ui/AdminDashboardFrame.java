package ui;

import models.Admin;
import models.Account;
import models.Customer;
import models.Transaction;
import services.AccountService;
import services.CustomerService;
import services.TransactionService;
import utilities.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * AdminDashboardFrame - Main dashboard for admin users.
 * Provides customer management, account management, and transaction views.
 * 
 * @author Ujwal
 * @version 1.0
 */
public class AdminDashboardFrame extends JFrame {

    private final Admin currentAdmin;
    private final CustomerService customerService;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    public AdminDashboardFrame(Admin admin) {
        this.currentAdmin = admin;
        this.customerService = new CustomerService();
        this.accountService = new AccountService();
        this.transactionService = new TransactionService();
        initializeFrame();
        buildUI();
        setVisible(true);
    }

    private void initializeFrame() {
        setTitle("Bank Management System - Admin Dashboard");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 650));
    }

    private void buildUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIUtils.PRIMARY);

        // Top bar
        mainPanel.add(createTopBar(), BorderLayout.NORTH);

        // Sidebar
        mainPanel.add(createSidebar(), BorderLayout.WEST);

        // Content area with CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UIUtils.PRIMARY);

        contentPanel.add(createDashboardPanel(), "dashboard");
        contentPanel.add(createCustomerPanel(), "customers");
        contentPanel.add(createAccountPanel(), "accounts");
        contentPanel.add(createTransactionPanel(), "transactions");
        contentPanel.add(createNewAccountPanel(), "new_account");

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);
    }

    // ==================== Top Bar ====================
    private JPanel createTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UIUtils.PRIMARY_LIGHT);
        bar.setBorder(new EmptyBorder(12, 20, 12, 20));
        bar.setPreferredSize(new Dimension(0, 55));

        JLabel title = new JLabel("\uD83C\uDFE6  Bank Management System");
        title.setFont(UIUtils.FONT_HEADING);
        title.setForeground(UIUtils.GOLD);
        bar.add(title, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPanel.setOpaque(false);

        JLabel adminLabel = new JLabel("Admin: " + currentAdmin.getFullName());
        adminLabel.setFont(UIUtils.FONT_BODY);
        adminLabel.setForeground(UIUtils.TEXT_PRIMARY);
        rightPanel.add(adminLabel);

        JButton logoutBtn = UIUtils.createButton("Logout", UIUtils.DANGER);
        logoutBtn.setPreferredSize(new Dimension(100, 35));
        logoutBtn.addActionListener(e -> logout());
        rightPanel.add(logoutBtn);

        bar.add(rightPanel, BorderLayout.EAST);
        return bar;
    }

    // ==================== Sidebar ====================
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIUtils.PRIMARY_LIGHT);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(new EmptyBorder(20, 10, 20, 10));

        String[][] menuItems = {
            {"📊", "Dashboard", "dashboard"},
            {"👥", "Customers", "customers"},
            {"🏦", "Accounts", "accounts"},
            {"💳", "Transactions", "transactions"},
            {"➕", "New Account", "new_account"}
        };

        for (String[] item : menuItems) {
            JButton btn = createSidebarButton(item[0] + "  " + item[1], item[2]);
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(5));
        }

        return sidebar;
    }

    private JButton createSidebarButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setFont(UIUtils.FONT_BODY);
        btn.setForeground(UIUtils.TEXT_SECONDARY);
        btn.setBackground(UIUtils.PRIMARY_LIGHT);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(200, 45));
        btn.setPreferredSize(new Dimension(200, 45));
        btn.setBorder(new EmptyBorder(0, 15, 0, 0));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(UIUtils.SECONDARY);
                btn.setForeground(UIUtils.TEXT_PRIMARY);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(UIUtils.PRIMARY_LIGHT);
                btn.setForeground(UIUtils.TEXT_SECONDARY);
            }
        });

        btn.addActionListener(e -> {
            cardLayout.show(contentPanel, cardName);
            refreshPanel(cardName);
        });

        return btn;
    }

    // ==================== Dashboard Panel ====================
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(UIUtils.PRIMARY);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel heading = UIUtils.createHeading("📊 Dashboard Overview");
        panel.add(heading, BorderLayout.NORTH);

        // Stats cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setOpaque(false);
        statsPanel.setPreferredSize(new Dimension(0, 130));

        statsPanel.add(UIUtils.createStatCard("Total Customers", String.valueOf(customerService.getCustomerCount()), UIUtils.ACCENT));
        statsPanel.add(UIUtils.createStatCard("Active Accounts", String.valueOf(accountService.getAccountCount()), UIUtils.SUCCESS));
        statsPanel.add(UIUtils.createStatCard("Total Transactions", String.valueOf(transactionService.getTransactionCount()), UIUtils.WARNING));
        statsPanel.add(UIUtils.createStatCard("Total Balance", "₹" + String.format("%,.0f", accountService.getTotalBalance()), UIUtils.GOLD));

        panel.add(statsPanel, BorderLayout.CENTER);

        // Recent transactions
        JPanel recentPanel = UIUtils.createCard();
        recentPanel.setLayout(new BorderLayout(0, 10));
        JLabel recentLabel = UIUtils.createHeading("Recent Transactions");
        recentPanel.add(recentLabel, BorderLayout.NORTH);

        List<Transaction> recent = transactionService.getAllTransactions();
        String[] cols = {"ID", "Account", "Type", "Amount", "Balance After", "Date"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");
        int count = 0;
        for (Transaction t : recent) {
            if (count++ >= 10) break;
            model.addRow(new Object[]{
                t.getTransactionId(), t.getAccountNumber(), t.getTransactionType(),
                String.format("₹ %,.2f", t.getAmount()), String.format("₹ %,.2f", t.getBalanceAfter()),
                sdf.format(t.getTransactionDate())
            });
        }

        JTable table = new JTable(model);
        UIUtils.styleTable(table);
        recentPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(recentPanel, BorderLayout.SOUTH);

        return panel;
    }

    // ==================== Customer Management Panel ====================
    private JPanel createCustomerPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(UIUtils.PRIMARY);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header with search
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel heading = UIUtils.createHeading("👥 Customer Management");
        headerPanel.add(heading, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setOpaque(false);

        JTextField searchField = UIUtils.createTextField();
        searchField.setPreferredSize(new Dimension(200, 38));
        searchField.setToolTipText("Search by name, email or phone");
        searchPanel.add(searchField);

        JButton searchBtn = UIUtils.createButton("Search", UIUtils.ACCENT);
        searchBtn.setPreferredSize(new Dimension(100, 38));
        searchPanel.add(searchBtn);

        headerPanel.add(searchPanel, BorderLayout.EAST);
        panel.add(headerPanel, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "First Name", "Last Name", "Email", "Phone", "City", "Gender"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        UIUtils.styleTable(table);
        loadCustomerData(model);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(UIUtils.PRIMARY);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Action buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionPanel.setOpaque(false);

        JButton editBtn = UIUtils.createButton("Edit Selected", UIUtils.WARNING);
        JButton deleteBtn = UIUtils.createButton("Delete Selected", UIUtils.DANGER);
        JButton refreshBtn = UIUtils.createButton("Refresh", UIUtils.SECONDARY);

        editBtn.addActionListener(e -> editCustomer(table, model));
        deleteBtn.addActionListener(e -> deleteCustomer(table, model));
        refreshBtn.addActionListener(e -> loadCustomerData(model));

        searchBtn.addActionListener(e -> {
            String term = searchField.getText().trim();
            if (term.isEmpty()) {
                loadCustomerData(model);
            } else {
                model.setRowCount(0);
                List<Customer> results = customerService.searchCustomers(term);
                for (Customer c : results) {
                    model.addRow(new Object[]{c.getCustomerId(), c.getFirstName(), c.getLastName(),
                            c.getEmail(), c.getPhone(), c.getCity(), c.getGender()});
                }
            }
        });

        actionPanel.add(editBtn);
        actionPanel.add(deleteBtn);
        actionPanel.add(refreshBtn);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadCustomerData(DefaultTableModel model) {
        model.setRowCount(0);
        List<Customer> customers = customerService.getAllCustomers();
        for (Customer c : customers) {
            model.addRow(new Object[]{c.getCustomerId(), c.getFirstName(), c.getLastName(),
                    c.getEmail(), c.getPhone(), c.getCity(), c.getGender()});
        }
    }

    private void editCustomer(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row < 0) { UIUtils.showError(this, "Select a customer to edit."); return; }

        int customerId = (int) model.getValueAt(row, 0);
        Customer customer = customerService.getCustomerById(customerId);
        if (customer == null) return;

        // Edit dialog
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        JTextField fnField = new JTextField(customer.getFirstName());
        JTextField lnField = new JTextField(customer.getLastName());
        JTextField emailField = new JTextField(customer.getEmail());
        JTextField phoneField = new JTextField(customer.getPhone());
        JTextField cityField = new JTextField(customer.getCity());
        JTextField addressField = new JTextField(customer.getAddress());

        formPanel.add(new JLabel("First Name:")); formPanel.add(fnField);
        formPanel.add(new JLabel("Last Name:")); formPanel.add(lnField);
        formPanel.add(new JLabel("Email:")); formPanel.add(emailField);
        formPanel.add(new JLabel("Phone:")); formPanel.add(phoneField);
        formPanel.add(new JLabel("City:")); formPanel.add(cityField);
        formPanel.add(new JLabel("Address:")); formPanel.add(addressField);

        int result = JOptionPane.showConfirmDialog(this, formPanel, "Edit Customer", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            customer.setFirstName(fnField.getText().trim());
            customer.setLastName(lnField.getText().trim());
            customer.setEmail(emailField.getText().trim());
            customer.setPhone(phoneField.getText().trim());
            customer.setCity(cityField.getText().trim());
            customer.setAddress(addressField.getText().trim());

            if (customerService.updateCustomer(customer)) {
                UIUtils.showSuccess(this, "Customer updated successfully!");
                loadCustomerData(model);
            } else {
                UIUtils.showError(this, "Failed to update customer.");
            }
        }
    }

    private void deleteCustomer(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row < 0) { UIUtils.showError(this, "Select a customer to delete."); return; }

        int customerId = (int) model.getValueAt(row, 0);
        String name = model.getValueAt(row, 1) + " " + model.getValueAt(row, 2);

        if (UIUtils.showConfirm(this, "Delete customer '" + name + "'?\nThis will also delete all associated accounts.")) {
            if (customerService.deleteCustomer(customerId)) {
                UIUtils.showSuccess(this, "Customer deleted successfully!");
                loadCustomerData(model);
            } else {
                UIUtils.showError(this, "Failed to delete customer.");
            }
        }
    }

    // ==================== Account Panel ====================
    private JPanel createAccountPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(UIUtils.PRIMARY);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.add(UIUtils.createHeading("🏦 Account Management"), BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setOpaque(false);
        JTextField searchField = UIUtils.createTextField();
        searchField.setPreferredSize(new Dimension(200, 38));
        JButton searchBtn = UIUtils.createButton("Search", UIUtils.ACCENT);
        searchBtn.setPreferredSize(new Dimension(100, 38));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        headerPanel.add(searchPanel, BorderLayout.EAST);
        panel.add(headerPanel, BorderLayout.NORTH);

        String[] cols = {"Account No", "Customer", "Type", "Balance", "Status", "Created"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        UIUtils.styleTable(table);
        loadAccountData(model);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(UIUtils.PRIMARY);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionPanel.setOpaque(false);

        JButton deactivateBtn = UIUtils.createButton("Deactivate", UIUtils.WARNING);
        JButton deleteBtn = UIUtils.createButton("Delete", UIUtils.DANGER);
        JButton refreshBtn = UIUtils.createButton("Refresh", UIUtils.SECONDARY);

        deactivateBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { UIUtils.showError(this, "Select an account."); return; }
            String accNo = (String) model.getValueAt(row, 0);
            if (UIUtils.showConfirm(this, "Deactivate account " + accNo + "?")) {
                accountService.updateAccountStatus(accNo, "Inactive");
                loadAccountData(model);
                UIUtils.showSuccess(this, "Account deactivated.");
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { UIUtils.showError(this, "Select an account."); return; }
            String accNo = (String) model.getValueAt(row, 0);
            if (UIUtils.showConfirm(this, "Permanently delete account " + accNo + "?")) {
                accountService.deleteAccount(accNo);
                loadAccountData(model);
                UIUtils.showSuccess(this, "Account deleted.");
            }
        });

        refreshBtn.addActionListener(e -> loadAccountData(model));

        searchBtn.addActionListener(e -> {
            String term = searchField.getText().trim();
            if (term.isEmpty()) { loadAccountData(model); return; }
            model.setRowCount(0);
            Account acc = accountService.getAccountByNumber(term);
            if (acc != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
                model.addRow(new Object[]{acc.getAccountNumber(), acc.getCustomerName(),
                        acc.getAccountType(), acc.getFormattedBalance(), acc.getStatus(),
                        sdf.format(acc.getCreatedAt())});
            } else {
                UIUtils.showError(this, "Account not found.");
            }
        });

        actionPanel.add(deactivateBtn);
        actionPanel.add(deleteBtn);
        actionPanel.add(refreshBtn);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadAccountData(DefaultTableModel model) {
        model.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
        for (Account a : accountService.getAllAccounts()) {
            model.addRow(new Object[]{a.getAccountNumber(), a.getCustomerName(),
                    a.getAccountType(), a.getFormattedBalance(), a.getStatus(),
                    sdf.format(a.getCreatedAt())});
        }
    }

    // ==================== Transaction Panel ====================
    private JPanel createTransactionPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(UIUtils.PRIMARY);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        panel.add(UIUtils.createHeading("💳 Transaction History"), BorderLayout.NORTH);

        String[] cols = {"ID", "Account", "Type", "Amount", "Balance After", "Recipient", "Description", "Date"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        UIUtils.styleTable(table);
        loadTransactionData(model);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(UIUtils.PRIMARY);
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton refreshBtn = UIUtils.createButton("Refresh", UIUtils.ACCENT);
        refreshBtn.addActionListener(e -> loadTransactionData(model));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setOpaque(false);
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadTransactionData(DefaultTableModel model) {
        model.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");
        for (Transaction t : transactionService.getAllTransactions()) {
            model.addRow(new Object[]{t.getTransactionId(), t.getAccountNumber(),
                    t.getTransactionType(), String.format("₹ %,.2f", t.getAmount()),
                    String.format("₹ %,.2f", t.getBalanceAfter()),
                    t.getRecipientAccount() != null ? t.getRecipientAccount() : "-",
                    t.getDescription(), sdf.format(t.getTransactionDate())});
        }
    }

    // ==================== New Account Panel ====================
    private JPanel createNewAccountPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIUtils.PRIMARY);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        panel.add(UIUtils.createHeading("➕ Create New Account"), BorderLayout.NORTH);

        JPanel formCard = UIUtils.createCard();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);

        // Customer info fields
        JTextField fnField = UIUtils.createTextField();
        JTextField lnField = UIUtils.createTextField();
        JTextField emailField = UIUtils.createTextField();
        JTextField phoneField = UIUtils.createTextField();
        JTextField cityField = UIUtils.createTextField();
        JTextField addressField = UIUtils.createTextField();
        JComboBox<String> genderBox = UIUtils.createComboBox(new String[]{"Male", "Female", "Other"});
        JComboBox<String> accTypeBox = UIUtils.createComboBox(new String[]{"Savings", "Current", "Fixed Deposit"});
        JTextField depositField = UIUtils.createTextField();
        JPasswordField pinField = UIUtils.createPasswordField();

        String[][] fields = {
            {"First Name *", "fn"}, {"Last Name *", "ln"}, {"Email", "email"},
            {"Phone *", "phone"}, {"City", "city"}, {"Address", "address"}
        };

        JTextField[] textFields = {fnField, lnField, emailField, phoneField, cityField, addressField};
        int row = 0;
        for (int i = 0; i < fields.length; i++) {
            gbc.gridx = (i % 2) * 2;
            gbc.gridy = row;
            formCard.add(UIUtils.createLabel(fields[i][0]), gbc);
            gbc.gridx = (i % 2) * 2 + 1;
            formCard.add(textFields[i], gbc);
            if (i % 2 == 1) row++;
        }

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formCard.add(UIUtils.createLabel("Gender"), gbc);
        gbc.gridx = 1;
        formCard.add(genderBox, gbc);
        gbc.gridx = 2;
        formCard.add(UIUtils.createLabel("Account Type *"), gbc);
        gbc.gridx = 3;
        formCard.add(accTypeBox, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formCard.add(UIUtils.createLabel("Initial Deposit *"), gbc);
        gbc.gridx = 1;
        formCard.add(depositField, gbc);
        gbc.gridx = 2;
        formCard.add(UIUtils.createLabel("PIN (4 digits) *"), gbc);
        gbc.gridx = 3;
        formCard.add(pinField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 4;
        JButton createBtn = UIUtils.createButton("Create Account", UIUtils.SUCCESS);
        createBtn.setPreferredSize(new Dimension(200, 45));
        formCard.add(createBtn, gbc);

        createBtn.addActionListener(e -> {
            String fn = fnField.getText().trim();
            String ln = lnField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String pin = new String(pinField.getPassword()).trim();
            String depositStr = depositField.getText().trim();

            // Validation
            if (fn.isEmpty() || ln.isEmpty() || phone.isEmpty()) {
                UIUtils.showError(this, "Please fill all required fields (*).");
                return;
            }
            if (!Validator.isValidPhone(phone)) {
                UIUtils.showError(this, "Invalid phone number.");
                return;
            }
            if (!Validator.isValidPin(pin)) {
                UIUtils.showError(this, "PIN must be exactly 4 digits.");
                return;
            }
            if (!Validator.isValidAmountString(depositStr)) {
                UIUtils.showError(this, "Enter a valid deposit amount.");
                return;
            }

            double deposit = Double.parseDouble(depositStr);
            if (deposit < 500) {
                UIUtils.showError(this, "Minimum initial deposit is ₹500.");
                return;
            }

            // Create customer first
            Customer customer = new Customer();
            customer.setFirstName(fn);
            customer.setLastName(ln);
            customer.setEmail(email);
            customer.setPhone(phone);
            customer.setCity(cityField.getText().trim());
            customer.setAddress(addressField.getText().trim());
            customer.setGender((String) genderBox.getSelectedItem());

            int customerId = customerService.createCustomer(customer);
            if (customerId > 0) {
                String accType = (String) accTypeBox.getSelectedItem();
                String accountNumber = accountService.createAccount(customerId, accType, deposit, pin);

                if (accountNumber != null) {
                    UIUtils.showSuccess(this, "Account created successfully!\n\nAccount Number: " + accountNumber +
                            "\nType: " + accType + "\nBalance: ₹" + String.format("%,.2f", deposit));
                    // Clear form
                    for (JTextField f : textFields) f.setText("");
                    depositField.setText("");
                    pinField.setText("");
                } else {
                    UIUtils.showError(this, "Failed to create account.");
                }
            } else {
                UIUtils.showError(this, "Failed to create customer record.");
            }
        });

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrapper.setOpaque(false);
        wrapper.add(formCard);
        panel.add(wrapper, BorderLayout.CENTER);

        return panel;
    }

    private void refreshPanel(String cardName) {
        // Rebuild panels to refresh data
        contentPanel.removeAll();
        contentPanel.add(createDashboardPanel(), "dashboard");
        contentPanel.add(createCustomerPanel(), "customers");
        contentPanel.add(createAccountPanel(), "accounts");
        contentPanel.add(createTransactionPanel(), "transactions");
        contentPanel.add(createNewAccountPanel(), "new_account");
        cardLayout.show(contentPanel, cardName);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void logout() {
        if (UIUtils.showConfirm(this, "Are you sure you want to logout?")) {
            dispose();
            new LoginFrame();
        }
    }
}
