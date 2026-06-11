package services;

import database.DatabaseConnection;
import models.Account;
import utilities.AccountNumberGenerator;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * AccountService - Handles CRUD operations for bank accounts.
 * 
 * @author Ujwal
 * @version 1.0
 */
public class AccountService {

    public String createAccount(int customerId, String accountType, double initialDeposit, String pin) {
        String accountNumber = AccountNumberGenerator.generateNextAccountNumber();
        String query = "INSERT INTO accounts (account_number, customer_id, account_type, balance, pin, status) VALUES (?, ?, ?, ?, ?, 'Active')";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, accountNumber);
            stmt.setInt(2, customerId);
            stmt.setString(3, accountType);
            stmt.setDouble(4, initialDeposit);
            stmt.setString(5, pin);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                // Record initial deposit transaction
                if (initialDeposit > 0) {
                    new TransactionService().recordTransaction(accountNumber, "Deposit", initialDeposit, initialDeposit, null, "Initial deposit - Account opening");
                }
                return accountNumber;
            }
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] Failed to create account: " + e.getMessage());
        }
        return null;
    }

    public Account getAccountByNumber(String accountNumber) {
        String query = "SELECT a.*, CONCAT(c.first_name, ' ', c.last_name) AS customer_name FROM accounts a JOIN customers c ON a.customer_id = c.customer_id WHERE a.account_number = ?";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, accountNumber);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToAccount(rs);
            }
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] Failed to get account: " + e.getMessage());
        }
        return null;
    }

    public List<Account> getAccountsByCustomerId(int customerId) {
        List<Account> accounts = new ArrayList<>();
        String query = "SELECT a.*, CONCAT(c.first_name, ' ', c.last_name) AS customer_name FROM accounts a JOIN customers c ON a.customer_id = c.customer_id WHERE a.customer_id = ?";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                accounts.add(mapResultSetToAccount(rs));
            }
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] Failed to get accounts: " + e.getMessage());
        }
        return accounts;
    }

    public List<Account> getAllAccounts() {
        List<Account> accounts = new ArrayList<>();
        String query = "SELECT a.*, CONCAT(c.first_name, ' ', c.last_name) AS customer_name FROM accounts a JOIN customers c ON a.customer_id = c.customer_id ORDER BY a.account_id DESC";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                accounts.add(mapResultSetToAccount(rs));
            }
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] Failed to get all accounts: " + e.getMessage());
        }
        return accounts;
    }

    public boolean updateAccountStatus(String accountNumber, String status) {
        String query = "UPDATE accounts SET status = ? WHERE account_number = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, status);
            stmt.setString(2, accountNumber);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] Failed to update account status: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteAccount(String accountNumber) {
        String query = "DELETE FROM accounts WHERE account_number = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, accountNumber);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] Failed to delete account: " + e.getMessage());
        }
        return false;
    }

    public int getAccountCount() {
        String query = "SELECT COUNT(*) AS total FROM accounts WHERE status = 'Active'";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("total");
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] " + e.getMessage());
        }
        return 0;
    }

    public double getTotalBalance() {
        String query = "SELECT COALESCE(SUM(balance), 0) AS total FROM accounts WHERE status = 'Active'";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getDouble("total");
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] " + e.getMessage());
        }
        return 0.0;
    }

    private Account mapResultSetToAccount(ResultSet rs) throws SQLException {
        Account account = new Account();
        account.setAccountId(rs.getInt("account_id"));
        account.setAccountNumber(rs.getString("account_number"));
        account.setCustomerId(rs.getInt("customer_id"));
        account.setAccountType(rs.getString("account_type"));
        account.setBalance(rs.getDouble("balance"));
        account.setPin(rs.getString("pin"));
        account.setStatus(rs.getString("status"));
        account.setCreatedAt(rs.getTimestamp("created_at"));
        account.setUpdatedAt(rs.getTimestamp("updated_at"));
        account.setCustomerName(rs.getString("customer_name"));
        return account;
    }
}
