package ui;

import models.Account;
import models.Transaction;
import services.AccountService;
import services.TransactionService;
import utilities.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * CustomerDashboardFrame - Dashboard for customer (account holder) users.
 * Provides balance inquiry, deposit, withdrawal, transfer, and mini statement.
 * 
 * @author Ujwal
 * @version 1.0
 */
public class CustomerDashboardFrame extends JFrame {

    private Account currentAccount;
    private final TransactionService transactionService;
    private final AccountService accountService;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JLabel balanceLabel;

    public CustomerDashboardFrame(Account account) {
        this.currentAccount = account;
        this.transactionService = new TransactionService();
        this.accountService = new AccountService();
        initializeFrame();
        buildUI();
        setVisible(true);
    }

    private void initializeFrame() {
        setTitle("Bank Management System - Welcome, " + currentAccount.getCustomerName());
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));
    }

    private void buildUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIUtils.PRIMARY);

        mainPanel.add(createTopBar(), BorderLayout.NORTH);
        mainPanel.add(createSidebar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UIUtils.PRIMARY);

        contentPanel.add(createHomePanel(), "home");
        contentPanel.add(createDepositPanel(), "deposit");
        contentPanel.add(createWithdrawPanel(), "withdraw");
        contentPanel.add(createTransferPanel(), "transfer");
        contentPanel.add(createStatementPanel(), "statement");

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);
    }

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

        JLabel nameLabel = new JLabel("Welcome, " + currentAccount.getCustomerName());
        nameLabel.setFont(UIUtils.FONT_BODY);
        nameLabel.setForeground(UIUtils.TEXT_PRIMARY);
        rightPanel.add(nameLabel);

        JButton logoutBtn = UIUtils.createButton("Logout", UIUtils.DANGER);
        logoutBtn.setPreferredSize(new Dimension(100, 35));
        logoutBtn.addActionListener(e -> {
            if (UIUtils.showConfirm(this, "Are you sure you want to logout?")) {
                dispose();
                new LoginFrame();
            }
        });
        rightPanel.add(logoutBtn);

        bar.add(rightPanel, BorderLayout.EAST);
        return bar;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIUtils.PRIMARY_LIGHT);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(new EmptyBorder(20, 10, 20, 10));

        String[][] items = {
            {"🏠", "Home", "home"},
            {"💰", "Deposit", "deposit"},
            {"💸", "Withdraw", "withdraw"},
            {"🔄", "Transfer", "transfer"},
            {"📄", "Statement", "statement"}
        };

        for (String[] item : items) {
            JButton btn = createNavButton(item[0] + "  " + item[1], item[2]);
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(5));
        }

        return sidebar;
    }

    private JButton createNavButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setFont(UIUtils.FONT_BODY);
        btn.setForeground(UIUtils.TEXT_SECONDARY);
        btn.setBackground(UIUtils.PRIMARY_LIGHT);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(180, 45));
        btn.setPreferredSize(new Dimension(180, 45));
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
            refreshAccountData();
            refreshPanel(cardName);
        });
        return btn;
    }

    // ==================== Home Panel ====================
    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(UIUtils.PRIMARY);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel heading = UIUtils.createHeading("🏠 Account Overview");
        panel.add(heading, BorderLayout.NORTH);

        // Stats
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        statsPanel.setOpaque(false);
        statsPanel.setPreferredSize(new Dimension(0, 130));

        balanceLabel = new JLabel(currentAccount.getFormattedBalance());

        statsPanel.add(UIUtils.createStatCard("Account Number", currentAccount.getAccountNumber(), UIUtils.ACCENT));
        statsPanel.add(UIUtils.createStatCard("Current Balance", currentAccount.getFormattedBalance(), UIUtils.SUCCESS));
        statsPanel.add(UIUtils.createStatCard("Account Type", currentAccount.getAccountType(), UIUtils.GOLD));

        panel.add(statsPanel, BorderLayout.CENTER);

        // Recent transactions
        JPanel recentPanel = UIUtils.createCard();
        recentPanel.setLayout(new BorderLayout(0, 10));
        recentPanel.add(UIUtils.createHeading("Recent Transactions"), BorderLayout.NORTH);

        String[] cols = {"Type", "Amount", "Balance After", "Description", "Date"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");
        List<Transaction> recent = transactionService.getMiniStatement(currentAccount.getAccountNumber());
        for (Transaction t : recent) {
            model.addRow(new Object[]{t.getTransactionType(), t.getFormattedAmount(),
                    t.getFormattedBalanceAfter(), t.getDescription(),
                    sdf.format(t.getTransactionDate())});
        }

        JTable table = new JTable(model);
        UIUtils.styleTable(table);
        recentPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(recentPanel, BorderLayout.SOUTH);

        return panel;
    }

    // ==================== Deposit Panel ====================
    private JPanel createDepositPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIUtils.PRIMARY);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        panel.add(UIUtils.createHeading("💰 Deposit Money"), BorderLayout.NORTH);

        JPanel formCard = UIUtils.createCard();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0; gbc.gridy = 0;
        formCard.add(UIUtils.createLabel("Account Number"), gbc);
        gbc.gridx = 1;
        JLabel accLabel = new JLabel(currentAccount.getAccountNumber());
        accLabel.setFont(UIUtils.FONT_MONO);
        accLabel.setForeground(UIUtils.ACCENT);
        formCard.add(accLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formCard.add(UIUtils.createLabel("Current Balance"), gbc);
        gbc.gridx = 1;
        JLabel balLabel = new JLabel(currentAccount.getFormattedBalance());
        balLabel.setFont(UIUtils.FONT_SUBHEADING);
        balLabel.setForeground(UIUtils.SUCCESS);
        formCard.add(balLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formCard.add(UIUtils.createLabel("Amount (₹)"), gbc);
        gbc.gridx = 1;
        JTextField amountField = UIUtils.createTextField();
        formCard.add(amountField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formCard.add(UIUtils.createLabel("Description"), gbc);
        gbc.gridx = 1;
        JTextField descField = UIUtils.createTextField();
        formCard.add(descField, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        JButton depositBtn = UIUtils.createButton("Deposit", UIUtils.SUCCESS);
        depositBtn.setPreferredSize(new Dimension(200, 45));
        formCard.add(depositBtn, gbc);

        depositBtn.addActionListener(e -> {
            String amtStr = amountField.getText().trim();
            if (!Validator.isValidAmountString(amtStr)) {
                UIUtils.showError(this, "Enter a valid amount.");
                return;
            }
            double amount = Double.parseDouble(amtStr);
            String desc = descField.getText().trim();

            if (transactionService.deposit(currentAccount.getAccountNumber(), amount,
                    desc.isEmpty() ? "Cash deposit" : desc)) {
                refreshAccountData();
                UIUtils.showSuccess(this, "₹" + String.format("%,.2f", amount) + " deposited successfully!\nNew Balance: " + currentAccount.getFormattedBalance());
                amountField.setText("");
                descField.setText("");
                refreshPanel("deposit");
            } else {
                UIUtils.showError(this, "Deposit failed. Please try again.");
            }
        });

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrapper.setOpaque(false);
        wrapper.add(formCard);
        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    // ==================== Withdraw Panel ====================
    private JPanel createWithdrawPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIUtils.PRIMARY);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        panel.add(UIUtils.createHeading("💸 Withdraw Money"), BorderLayout.NORTH);

        JPanel formCard = UIUtils.createCard();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0; gbc.gridy = 0;
        formCard.add(UIUtils.createLabel("Account Number"), gbc);
        gbc.gridx = 1;
        JLabel accLabel = new JLabel(currentAccount.getAccountNumber());
        accLabel.setFont(UIUtils.FONT_MONO);
        accLabel.setForeground(UIUtils.ACCENT);
        formCard.add(accLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formCard.add(UIUtils.createLabel("Current Balance"), gbc);
        gbc.gridx = 1;
        JLabel balLabel = new JLabel(currentAccount.getFormattedBalance());
        balLabel.setFont(UIUtils.FONT_SUBHEADING);
        balLabel.setForeground(UIUtils.SUCCESS);
        formCard.add(balLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formCard.add(UIUtils.createLabel("Amount (₹)"), gbc);
        gbc.gridx = 1;
        JTextField amountField = UIUtils.createTextField();
        formCard.add(amountField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formCard.add(UIUtils.createLabel("Description"), gbc);
        gbc.gridx = 1;
        JTextField descField = UIUtils.createTextField();
        formCard.add(descField, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        JButton withdrawBtn = UIUtils.createButton("Withdraw", UIUtils.WARNING);
        withdrawBtn.setPreferredSize(new Dimension(200, 45));
        formCard.add(withdrawBtn, gbc);

        withdrawBtn.addActionListener(e -> {
            String amtStr = amountField.getText().trim();
            if (!Validator.isValidAmountString(amtStr)) {
                UIUtils.showError(this, "Enter a valid amount.");
                return;
            }
            double amount = Double.parseDouble(amtStr);

            if (amount > currentAccount.getBalance()) {
                UIUtils.showError(this, "Insufficient balance!\nAvailable: " + currentAccount.getFormattedBalance());
                return;
            }

            String desc = descField.getText().trim();
            if (transactionService.withdraw(currentAccount.getAccountNumber(), amount,
                    desc.isEmpty() ? "Cash withdrawal" : desc)) {
                refreshAccountData();
                UIUtils.showSuccess(this, "₹" + String.format("%,.2f", amount) + " withdrawn successfully!\nNew Balance: " + currentAccount.getFormattedBalance());
                amountField.setText("");
                descField.setText("");
                refreshPanel("withdraw");
            } else {
                UIUtils.showError(this, "Withdrawal failed. Please try again.");
            }
        });

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrapper.setOpaque(false);
        wrapper.add(formCard);
        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    // ==================== Transfer Panel ====================
    private JPanel createTransferPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIUtils.PRIMARY);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        panel.add(UIUtils.createHeading("🔄 Fund Transfer"), BorderLayout.NORTH);

        JPanel formCard = UIUtils.createCard();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0; gbc.gridy = 0;
        formCard.add(UIUtils.createLabel("From Account"), gbc);
        gbc.gridx = 1;
        JLabel fromLabel = new JLabel(currentAccount.getAccountNumber());
        fromLabel.setFont(UIUtils.FONT_MONO);
        fromLabel.setForeground(UIUtils.ACCENT);
        formCard.add(fromLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formCard.add(UIUtils.createLabel("Available Balance"), gbc);
        gbc.gridx = 1;
        JLabel balLabel = new JLabel(currentAccount.getFormattedBalance());
        balLabel.setFont(UIUtils.FONT_SUBHEADING);
        balLabel.setForeground(UIUtils.SUCCESS);
        formCard.add(balLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formCard.add(UIUtils.createLabel("To Account Number"), gbc);
        gbc.gridx = 1;
        JTextField toField = UIUtils.createTextField();
        formCard.add(toField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formCard.add(UIUtils.createLabel("Amount (₹)"), gbc);
        gbc.gridx = 1;
        JTextField amountField = UIUtils.createTextField();
        formCard.add(amountField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formCard.add(UIUtils.createLabel("Description"), gbc);
        gbc.gridx = 1;
        JTextField descField = UIUtils.createTextField();
        formCard.add(descField, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        JButton transferBtn = UIUtils.createButton("Transfer", UIUtils.ACCENT);
        transferBtn.setPreferredSize(new Dimension(200, 45));
        formCard.add(transferBtn, gbc);

        transferBtn.addActionListener(e -> {
            String toAccount = toField.getText().trim();
            String amtStr = amountField.getText().trim();

            if (toAccount.isEmpty()) {
                UIUtils.showError(this, "Enter recipient account number.");
                return;
            }
            if (toAccount.equals(currentAccount.getAccountNumber())) {
                UIUtils.showError(this, "Cannot transfer to the same account.");
                return;
            }
            if (!Validator.isValidAmountString(amtStr)) {
                UIUtils.showError(this, "Enter a valid amount.");
                return;
            }
            double amount = Double.parseDouble(amtStr);
            if (amount > currentAccount.getBalance()) {
                UIUtils.showError(this, "Insufficient balance!\nAvailable: " + currentAccount.getFormattedBalance());
                return;
            }

            // Verify recipient exists
            Account recipient = accountService.getAccountByNumber(toAccount);
            if (recipient == null) {
                UIUtils.showError(this, "Recipient account not found.");
                return;
            }

            if (UIUtils.showConfirm(this, "Transfer ₹" + String.format("%,.2f", amount) + " to " + toAccount + "?")) {
                String desc = descField.getText().trim();
                if (transactionService.transfer(currentAccount.getAccountNumber(), toAccount, amount,
                        desc.isEmpty() ? "Fund transfer" : desc)) {
                    refreshAccountData();
                    UIUtils.showSuccess(this, "Transfer successful!\n₹" + String.format("%,.2f", amount) +
                            " sent to " + toAccount + "\nNew Balance: " + currentAccount.getFormattedBalance());
                    toField.setText("");
                    amountField.setText("");
                    descField.setText("");
                    refreshPanel("transfer");
                } else {
                    UIUtils.showError(this, "Transfer failed. Please try again.");
                }
            }
        });

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrapper.setOpaque(false);
        wrapper.add(formCard);
        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    // ==================== Statement Panel ====================
    private JPanel createStatementPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(UIUtils.PRIMARY);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.add(UIUtils.createHeading("📄 Mini Statement - " + currentAccount.getAccountNumber()), BorderLayout.WEST);

        JLabel balLabel = new JLabel("Balance: " + currentAccount.getFormattedBalance());
        balLabel.setFont(UIUtils.FONT_SUBHEADING);
        balLabel.setForeground(UIUtils.SUCCESS);
        headerPanel.add(balLabel, BorderLayout.EAST);
        panel.add(headerPanel, BorderLayout.NORTH);

        String[] cols = {"ID", "Type", "Amount", "Balance After", "Description", "Date"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
        List<Transaction> transactions = transactionService.getTransactionHistory(currentAccount.getAccountNumber());
        for (Transaction t : transactions) {
            model.addRow(new Object[]{t.getTransactionId(), t.getTransactionType(),
                    t.getFormattedAmount(), t.getFormattedBalanceAfter(),
                    t.getDescription(), sdf.format(t.getTransactionDate())});
        }

        JTable table = new JTable(model);
        UIUtils.styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(UIUtils.PRIMARY);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setOpaque(false);
        JButton refreshBtn = UIUtils.createButton("Refresh", UIUtils.ACCENT);
        refreshBtn.addActionListener(e -> {
            refreshAccountData();
            refreshPanel("statement");
        });
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshAccountData() {
        Account updated = accountService.getAccountByNumber(currentAccount.getAccountNumber());
        if (updated != null) {
            currentAccount = updated;
        }
    }

    private void refreshPanel(String cardName) {
        contentPanel.removeAll();
        contentPanel.add(createHomePanel(), "home");
        contentPanel.add(createDepositPanel(), "deposit");
        contentPanel.add(createWithdrawPanel(), "withdraw");
        contentPanel.add(createTransferPanel(), "transfer");
        contentPanel.add(createStatementPanel(), "statement");
        cardLayout.show(contentPanel, cardName);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
}
