package ui;

import models.Account;
import models.Admin;
import services.AuthService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * LoginFrame - Main login window for the Bank Management System.
 * Supports both Admin and Customer login modes.
 * 
 * @author Ujwal
 * @version 1.0
 */
public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JToggleButton adminToggle;
    private JToggleButton customerToggle;
    private boolean isAdminMode = true;
    private final AuthService authService;

    public LoginFrame() {
        authService = new AuthService();
        initializeFrame();
        buildUI();
        setVisible(true);
    }

    private void initializeFrame() {
        setTitle("Bank Management System - Login");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void buildUI() {
        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.setBackground(UIUtils.PRIMARY);

        // Left Panel - Branding
        JPanel leftPanel = createBrandingPanel();
        mainPanel.add(leftPanel);

        // Right Panel - Login Form
        JPanel rightPanel = createLoginPanel();
        mainPanel.add(rightPanel);

        setContentPane(mainPanel);
    }

    private JPanel createBrandingPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Gradient background
                GradientPaint gradient = new GradientPaint(0, 0, new Color(30, 58, 138),
                        getWidth(), getHeight(), new Color(15, 23, 42));
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // Decorative circles
                g2d.setColor(new Color(59, 130, 246, 30));
                g2d.fillOval(-50, -50, 300, 300);
                g2d.fillOval(200, 300, 350, 350);

                g2d.setColor(new Color(251, 191, 36, 20));
                g2d.fillOval(100, 150, 200, 200);
            }
        };

        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(5, 0, 5, 0);

        // Bank icon (Unicode)
        JLabel iconLabel = new JLabel("\uD83C\uDFE6");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        gbc.gridy = 0;
        panel.add(iconLabel, gbc);

        // Title
        JLabel title = new JLabel("Bank Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        gbc.gridy = 1;
        panel.add(title, gbc);

        JLabel subtitle = new JLabel("System");
        subtitle.setFont(new Font("Segoe UI", Font.BOLD, 32));
        subtitle.setForeground(UIUtils.GOLD);
        gbc.gridy = 2;
        panel.add(subtitle, gbc);

        JLabel tagline = new JLabel("Secure • Reliable • Efficient");
        tagline.setFont(UIUtils.FONT_BODY);
        tagline.setForeground(UIUtils.TEXT_SECONDARY);
        gbc.gridy = 3;
        gbc.insets = new Insets(20, 0, 0, 0);
        panel.add(tagline, gbc);

        JLabel version = new JLabel("v1.0.0");
        version.setFont(UIUtils.FONT_SMALL);
        version.setForeground(UIUtils.TEXT_SECONDARY);
        gbc.gridy = 4;
        gbc.insets = new Insets(5, 0, 0, 0);
        panel.add(version, gbc);

        return panel;
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIUtils.PRIMARY);
        panel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);

        // Welcome text
        JLabel welcomeLabel = new JLabel("Welcome Back");
        welcomeLabel.setFont(UIUtils.FONT_TITLE);
        welcomeLabel.setForeground(UIUtils.TEXT_PRIMARY);
        gbc.gridy = 0;
        panel.add(welcomeLabel, gbc);

        JLabel subLabel = new JLabel("Sign in to your account");
        subLabel.setFont(UIUtils.FONT_BODY);
        subLabel.setForeground(UIUtils.TEXT_SECONDARY);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 25, 0);
        panel.add(subLabel, gbc);

        // Login mode toggle
        JPanel togglePanel = new JPanel(new GridLayout(1, 2, 0, 0));
        togglePanel.setPreferredSize(new Dimension(0, 42));

        adminToggle = createToggleButton("Admin Login", true);
        customerToggle = createToggleButton("Customer Login", false);

        adminToggle.addActionListener(e -> switchMode(true));
        customerToggle.addActionListener(e -> switchMode(false));

        togglePanel.add(adminToggle);
        togglePanel.add(customerToggle);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 25, 0);
        panel.add(togglePanel, gbc);

        // Username / Account Number field
        JLabel userLabel = UIUtils.createLabel("Username");
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 5, 0);
        panel.add(userLabel, gbc);

        usernameField = UIUtils.createTextField();
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 15, 0);
        panel.add(usernameField, gbc);

        // Password / PIN field
        JLabel passLabel = UIUtils.createLabel("Password");
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 5, 0);
        panel.add(passLabel, gbc);

        passwordField = UIUtils.createPasswordField();
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 25, 0);
        panel.add(passwordField, gbc);

        // Login button
        JButton loginBtn = UIUtils.createButton("Sign In", UIUtils.ACCENT);
        loginBtn.setPreferredSize(new Dimension(0, 45));
        loginBtn.addActionListener(this::handleLogin);
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 15, 0);
        panel.add(loginBtn, gbc);

        // Enter key to login
        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleLogin(null);
                }
            }
        });

        // Footer info
        JLabel footerLabel = new JLabel("Default Admin: admin / admin123", SwingConstants.CENTER);
        footerLabel.setFont(UIUtils.FONT_SMALL);
        footerLabel.setForeground(UIUtils.TEXT_SECONDARY);
        gbc.gridy = 8;
        panel.add(footerLabel, gbc);

        return panel;
    }

    private JToggleButton createToggleButton(String text, boolean selected) {
        JToggleButton btn = new JToggleButton(text, selected);
        btn.setFont(UIUtils.FONT_BUTTON);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (selected) {
            btn.setBackground(UIUtils.ACCENT);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(UIUtils.SECONDARY);
            btn.setForeground(UIUtils.TEXT_SECONDARY);
        }

        return btn;
    }

    private void switchMode(boolean adminMode) {
        isAdminMode = adminMode;
        adminToggle.setSelected(adminMode);
        customerToggle.setSelected(!adminMode);

        adminToggle.setBackground(adminMode ? UIUtils.ACCENT : UIUtils.SECONDARY);
        adminToggle.setForeground(adminMode ? Color.WHITE : UIUtils.TEXT_SECONDARY);
        customerToggle.setBackground(!adminMode ? UIUtils.ACCENT : UIUtils.SECONDARY);
        customerToggle.setForeground(!adminMode ? Color.WHITE : UIUtils.TEXT_SECONDARY);

        usernameField.setText("");
        passwordField.setText("");
    }

    private void handleLogin(ActionEvent e) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            UIUtils.showError(this, "Please enter all credentials.");
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        if (isAdminMode) {
            Admin admin = authService.authenticateAdmin(username, password);
            if (admin != null) {
                dispose();
                new AdminDashboardFrame(admin);
            } else {
                UIUtils.showError(this, "Invalid admin credentials!\nPlease check username and password.");
            }
        } else {
            Account account = authService.authenticateCustomer(username, password);
            if (account != null) {
                dispose();
                new CustomerDashboardFrame(account);
            } else {
                UIUtils.showError(this, "Invalid account number or PIN!\nMake sure your account is active.");
            }
        }

        setCursor(Cursor.getDefaultCursor());
    }
}
