package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * UIUtils - Centralized UI styling and component factory.
 * Provides consistent theming across the entire application.
 * 
 * @author Ujwal
 * @version 1.0
 */
public class UIUtils {

    // ==================== Color Palette ====================
    public static final Color PRIMARY = new Color(15, 23, 42);       // Dark navy
    public static final Color PRIMARY_LIGHT = new Color(30, 41, 59);  // Lighter navy
    public static final Color SECONDARY = new Color(51, 65, 85);      // Slate
    public static final Color ACCENT = new Color(59, 130, 246);       // Blue
    public static final Color ACCENT_HOVER = new Color(37, 99, 235);  // Blue hover
    public static final Color SUCCESS = new Color(34, 197, 94);       // Green
    public static final Color DANGER = new Color(239, 68, 68);        // Red
    public static final Color WARNING = new Color(245, 158, 11);      // Amber
    public static final Color TEXT_PRIMARY = new Color(248, 250, 252); // White
    public static final Color TEXT_SECONDARY = new Color(148, 163, 184); // Gray
    public static final Color CARD_BG = new Color(30, 41, 59);        // Card background
    public static final Color INPUT_BG = new Color(51, 65, 85);       // Input background
    public static final Color BORDER_COLOR = new Color(71, 85, 105);  // Border
    public static final Color GOLD = new Color(251, 191, 36);         // Gold accent

    // ==================== Fonts ====================
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBHEADING = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 14);

    /**
     * Creates a styled button with consistent appearance.
     */
    public static JButton createButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(FONT_BUTTON);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(160, 42));

        // Hover effect
        Color hoverColor = bgColor.darker();
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    /**
     * Creates a styled text field.
     */
    public static JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(FONT_BODY);
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        field.setPreferredSize(new Dimension(250, 40));
        return field;
    }

    /**
     * Creates a styled password field.
     */
    public static JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(FONT_BODY);
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        field.setPreferredSize(new Dimension(250, 40));
        return field;
    }

    /**
     * Creates a styled label.
     */
    public static JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BODY);
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    /**
     * Creates a styled heading label.
     */
    public static JLabel createHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_HEADING);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    /**
     * Creates a styled combo box.
     */
    public static JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(FONT_BODY);
        combo.setBackground(INPUT_BG);
        combo.setForeground(TEXT_PRIMARY);
        combo.setPreferredSize(new Dimension(250, 40));
        return combo;
    }

    /**
     * Creates a card panel with consistent styling.
     */
    public static JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        return card;
    }

    /**
     * Creates a stat card for dashboard.
     */
    public static JPanel createStatCard(String title, String value, Color accentColor) {
        JPanel card = createCard();
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(220, 120));

        // Left accent bar
        JPanel accentBar = new JPanel();
        accentBar.setBackground(accentColor);
        accentBar.setPreferredSize(new Dimension(4, 0));
        card.add(accentBar, BorderLayout.WEST);

        JPanel content = new JPanel(new GridLayout(2, 1, 0, 5));
        content.setBackground(CARD_BG);
        content.setBorder(new EmptyBorder(10, 15, 10, 10));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_SMALL);
        titleLabel.setForeground(TEXT_SECONDARY);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(FONT_TITLE);
        valueLabel.setForeground(TEXT_PRIMARY);

        content.add(titleLabel);
        content.add(valueLabel);
        card.add(content, BorderLayout.CENTER);

        return card;
    }

    /**
     * Styles a JTable with the dark theme.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setBackground(PRIMARY_LIGHT);
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(ACCENT);
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(BORDER_COLOR);
        table.setRowHeight(40);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(0, 1));

        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_SUBHEADING);
        header.setBackground(SECONDARY);
        header.setForeground(TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(0, 45));

        // Center align cells
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    /**
     * Shows a styled success message.
     */
    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Shows a styled error message.
     */
    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Shows a confirmation dialog.
     */
    public static boolean showConfirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /**
     * Sets the global Look and Feel to system default.
     */
    public static void setLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            // Customize UIManager defaults for dark theme
            UIManager.put("OptionPane.background", PRIMARY_LIGHT);
            UIManager.put("Panel.background", PRIMARY_LIGHT);
            UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        } catch (Exception e) {
            System.err.println("[UI] Failed to set Look and Feel: " + e.getMessage());
        }
    }
}
