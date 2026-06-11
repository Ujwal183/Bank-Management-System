package services;

import database.DatabaseConnection;
import models.Admin;
import models.Account;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * AuthService - Handles authentication for both admin and customer users.
 * Demonstrates abstraction by providing simple login methods that hide
 * the complexity of database queries and validation.
 * 
 * @author Ujwal
 * @version 1.0
 */
public class AuthService {

    /**
     * Authenticates an admin user by username and password.
     * 
     * @param username Admin username
     * @param password Admin password
     * @return Admin object if authentication succeeds, null otherwise
     */
    public Admin authenticateAdmin(String username, String password) {
        String query = "SELECT * FROM admins WHERE username = ? AND password = ?";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, username);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Admin admin = new Admin();
                admin.setAdminId(rs.getInt("admin_id"));
                admin.setUsername(rs.getString("username"));
                admin.setFullName(rs.getString("full_name"));
                admin.setEmail(rs.getString("email"));
                admin.setCreatedAt(rs.getTimestamp("created_at"));
                admin.setLastLogin(rs.getTimestamp("last_login"));

                // Update last login timestamp
                updateAdminLastLogin(admin.getAdminId());

                System.out.println("[AUTH] Admin login successful: " + admin.getUsername());
                return admin;
            }

        } catch (SQLException e) {
            System.err.println("[AUTH ERROR] Admin authentication failed: " + e.getMessage());
        }

        return null;
    }

    /**
     * Authenticates a customer by account number and PIN.
     * 
     * @param accountNumber Customer's account number
     * @param pin           Customer's PIN
     * @return Account object if authentication succeeds, null otherwise
     */
    public Account authenticateCustomer(String accountNumber, String pin) {
        String query = "SELECT a.*, CONCAT(c.first_name, ' ', c.last_name) AS customer_name " +
                       "FROM accounts a JOIN customers c ON a.customer_id = c.customer_id " +
                       "WHERE a.account_number = ? AND a.pin = ? AND a.status = 'Active'";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, accountNumber);
            stmt.setString(2, pin);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Account account = new Account();
                account.setAccountId(rs.getInt("account_id"));
                account.setAccountNumber(rs.getString("account_number"));
                account.setCustomerId(rs.getInt("customer_id"));
                account.setAccountType(rs.getString("account_type"));
                account.setBalance(rs.getDouble("balance"));
                account.setPin(rs.getString("pin"));
                account.setStatus(rs.getString("status"));
                account.setCreatedAt(rs.getTimestamp("created_at"));
                account.setCustomerName(rs.getString("customer_name"));

                System.out.println("[AUTH] Customer login successful: " + accountNumber);
                return account;
            }

        } catch (SQLException e) {
            System.err.println("[AUTH ERROR] Customer authentication failed: " + e.getMessage());
        }

        return null;
    }

    /**
     * Updates the last login timestamp for an admin.
     */
    private void updateAdminLastLogin(int adminId) {
        String query = "UPDATE admins SET last_login = CURRENT_TIMESTAMP WHERE admin_id = ?";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, adminId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[AUTH ERROR] Failed to update admin last login: " + e.getMessage());
        }
    }
}
