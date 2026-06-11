package services;

import database.DatabaseConnection;
import models.Transaction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * TransactionService - Handles all banking transactions.
 * Deposit, withdrawal, fund transfer, and transaction history.
 * 
 * @author Ujwal
 * @version 1.0
 */
public class TransactionService {

    /**
     * Deposits money into an account.
     * @return true if deposit was successful
     */
    public boolean deposit(String accountNumber, double amount, String description) {
        if (amount <= 0) {
            System.err.println("[TRANSACTION] Invalid deposit amount.");
            return false;
        }

        String updateQuery = "UPDATE accounts SET balance = balance + ? WHERE account_number = ? AND status = 'Active'";
        String balanceQuery = "SELECT balance FROM accounts WHERE account_number = ?";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false); // Start transaction

            try {
                PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
                updateStmt.setDouble(1, amount);
                updateStmt.setString(2, accountNumber);
                int rows = updateStmt.executeUpdate();

                if (rows > 0) {
                    PreparedStatement balStmt = conn.prepareStatement(balanceQuery);
                    balStmt.setString(1, accountNumber);
                    ResultSet rs = balStmt.executeQuery();

                    if (rs.next()) {
                        double newBalance = rs.getDouble("balance");
                        recordTransaction(accountNumber, Transaction.TYPE_DEPOSIT, amount, newBalance, null,
                                description != null ? description : "Cash deposit");
                        conn.commit();
                        return true;
                    }
                }
                conn.rollback();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("[TRANSACTION ERROR] Deposit failed: " + e.getMessage());
        }
        return false;
    }

    /**
     * Withdraws money from an account.
     * @return true if withdrawal was successful
     */
    public boolean withdraw(String accountNumber, double amount, String description) {
        if (amount <= 0) return false;

        String checkQuery = "SELECT balance FROM accounts WHERE account_number = ? AND status = 'Active'";
        String updateQuery = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            try {
                PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
                checkStmt.setString(1, accountNumber);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    double currentBalance = rs.getDouble("balance");

                    if (currentBalance < amount) {
                        conn.rollback();
                        System.err.println("[TRANSACTION] Insufficient balance!");
                        return false;
                    }

                    PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
                    updateStmt.setDouble(1, amount);
                    updateStmt.setString(2, accountNumber);
                    updateStmt.executeUpdate();

                    double newBalance = currentBalance - amount;
                    recordTransaction(accountNumber, Transaction.TYPE_WITHDRAWAL, amount, newBalance, null,
                            description != null ? description : "Cash withdrawal");
                    conn.commit();
                    return true;
                }
                conn.rollback();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("[TRANSACTION ERROR] Withdrawal failed: " + e.getMessage());
        }
        return false;
    }

    /**
     * Transfers money between two accounts.
     * @return true if transfer was successful
     */
    public boolean transfer(String fromAccount, String toAccount, double amount, String description) {
        if (amount <= 0 || fromAccount.equals(toAccount)) return false;

        String checkFrom = "SELECT balance FROM accounts WHERE account_number = ? AND status = 'Active'";
        String checkTo = "SELECT balance FROM accounts WHERE account_number = ? AND status = 'Active'";
        String debit = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
        String credit = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            try {
                // Check sender balance
                PreparedStatement checkFromStmt = conn.prepareStatement(checkFrom);
                checkFromStmt.setString(1, fromAccount);
                ResultSet rsFrom = checkFromStmt.executeQuery();

                if (!rsFrom.next() || rsFrom.getDouble("balance") < amount) {
                    conn.rollback();
                    return false;
                }
                double senderBalance = rsFrom.getDouble("balance");

                // Check recipient exists
                PreparedStatement checkToStmt = conn.prepareStatement(checkTo);
                checkToStmt.setString(1, toAccount);
                ResultSet rsTo = checkToStmt.executeQuery();
                if (!rsTo.next()) {
                    conn.rollback();
                    return false;
                }
                double recipientBalance = rsTo.getDouble("balance");

                // Debit sender
                PreparedStatement debitStmt = conn.prepareStatement(debit);
                debitStmt.setDouble(1, amount);
                debitStmt.setString(2, fromAccount);
                debitStmt.executeUpdate();

                // Credit recipient
                PreparedStatement creditStmt = conn.prepareStatement(credit);
                creditStmt.setDouble(1, amount);
                creditStmt.setString(2, toAccount);
                creditStmt.executeUpdate();

                // Record both transactions
                String desc = description != null ? description : "Fund transfer";
                recordTransaction(fromAccount, Transaction.TYPE_TRANSFER_OUT, amount,
                        senderBalance - amount, toAccount, desc + " to " + toAccount);
                recordTransaction(toAccount, Transaction.TYPE_TRANSFER_IN, amount,
                        recipientBalance + amount, fromAccount, desc + " from " + fromAccount);

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("[TRANSACTION ERROR] Transfer failed: " + e.getMessage());
        }
        return false;
    }

    /**
     * Records a transaction in the transactions table.
     */
    public void recordTransaction(String accountNumber, String type, double amount,
                                   double balanceAfter, String recipientAccount, String description) {
        String query = "INSERT INTO transactions (account_number, transaction_type, amount, balance_after, recipient_account, description) VALUES (?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, accountNumber);
            stmt.setString(2, type);
            stmt.setDouble(3, amount);
            stmt.setDouble(4, balanceAfter);
            stmt.setString(5, recipientAccount);
            stmt.setString(6, description);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[TRANSACTION ERROR] Failed to record transaction: " + e.getMessage());
        }
    }

    /**
     * Gets transaction history for an account.
     */
    public List<Transaction> getTransactionHistory(String accountNumber) {
        List<Transaction> transactions = new ArrayList<>();
        String query = "SELECT * FROM transactions WHERE account_number = ? ORDER BY transaction_date DESC";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, accountNumber);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] " + e.getMessage());
        }
        return transactions;
    }

    /**
     * Gets mini statement (last 10 transactions).
     */
    public List<Transaction> getMiniStatement(String accountNumber) {
        List<Transaction> transactions = new ArrayList<>();
        String query = "SELECT * FROM transactions WHERE account_number = ? ORDER BY transaction_date DESC LIMIT 10";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, accountNumber);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] " + e.getMessage());
        }
        return transactions;
    }

    /**
     * Gets all transactions (for admin).
     */
    public List<Transaction> getAllTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String query = "SELECT * FROM transactions ORDER BY transaction_date DESC LIMIT 100";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] " + e.getMessage());
        }
        return transactions;
    }

    public int getTransactionCount() {
        String query = "SELECT COUNT(*) AS total FROM transactions";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            ResultSet rs = conn.prepareStatement(query).executeQuery();
            if (rs.next()) return rs.getInt("total");
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] " + e.getMessage());
        }
        return 0;
    }

    /**
     * Gets current balance for an account.
     */
    public double getBalance(String accountNumber) {
        String query = "SELECT balance FROM accounts WHERE account_number = ? AND status = 'Active'";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, accountNumber);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getDouble("balance");
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] " + e.getMessage());
        }
        return -1;
    }

    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setTransactionId(rs.getInt("transaction_id"));
        t.setAccountNumber(rs.getString("account_number"));
        t.setTransactionType(rs.getString("transaction_type"));
        t.setAmount(rs.getDouble("amount"));
        t.setBalanceAfter(rs.getDouble("balance_after"));
        t.setRecipientAccount(rs.getString("recipient_account"));
        t.setDescription(rs.getString("description"));
        t.setTransactionDate(rs.getTimestamp("transaction_date"));
        return t;
    }
}
