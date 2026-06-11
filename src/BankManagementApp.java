import ui.LoginFrame;
import ui.UIUtils;
import database.DatabaseConnection;

import javax.swing.SwingUtilities;

/**
 * BankManagementApp - Main entry point for the Bank Management System.
 * Initializes the application, tests database connectivity, and launches the login screen.
 * 
 * @author Ujwal
 * @version 1.0
 */
public class BankManagementApp {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  Bank Management System v1.0.0");
        System.out.println("  Starting application...");
        System.out.println("========================================");

        // Set UI Look and Feel
        UIUtils.setLookAndFeel();

        // Test database connection
        System.out.println("[APP] Testing database connection...");
        DatabaseConnection db = DatabaseConnection.getInstance();

        if (db.testConnection()) {
            System.out.println("[APP] Database connection successful!");
            System.out.println("[APP] Launching GUI...");

            // Launch login frame on EDT (Event Dispatch Thread)
            SwingUtilities.invokeLater(() -> {
                new LoginFrame();
            });
        } else {
            System.err.println("[APP] ERROR: Cannot connect to database!");
            System.err.println("[APP] Please ensure:");
            System.err.println("  1. MySQL server is running");
            System.err.println("  2. Database 'bank_management_system' exists");
            System.err.println("  3. Username and password are correct in DatabaseConnection.java");
            System.err.println("  4. MySQL JDBC driver (mysql-connector-j) is in classpath");

            javax.swing.JOptionPane.showMessageDialog(null,
                    "Cannot connect to database!\n\n" +
                    "Please ensure:\n" +
                    "1. MySQL server is running\n" +
                    "2. Database 'bank_management_system' exists\n" +
                    "3. Check database credentials in DatabaseConnection.java\n" +
                    "4. MySQL Connector/J JAR is in classpath",
                    "Database Connection Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}
