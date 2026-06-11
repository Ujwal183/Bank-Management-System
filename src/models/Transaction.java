package models;

import java.sql.Timestamp;

/**
 * Transaction model class - Encapsulates transaction record information.
 * Stores details of every banking operation (deposit, withdrawal, transfer).
 * 
 * @author Ujwal
 * @version 1.0
 */
public class Transaction {

    // Transaction type constants
    public static final String TYPE_DEPOSIT = "Deposit";
    public static final String TYPE_WITHDRAWAL = "Withdrawal";
    public static final String TYPE_TRANSFER_IN = "Transfer In";
    public static final String TYPE_TRANSFER_OUT = "Transfer Out";

    // Private fields (Encapsulation)
    private int transactionId;
    private String accountNumber;
    private String transactionType;
    private double amount;
    private double balanceAfter;
    private String recipientAccount;
    private String description;
    private Timestamp transactionDate;

    /**
     * Default constructor.
     */
    public Transaction() {
    }

    /**
     * Parameterized constructor for creating a new transaction.
     */
    public Transaction(String accountNumber, String transactionType, double amount,
                       double balanceAfter, String description) {
        this.accountNumber = accountNumber;
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.description = description;
    }

    // ==================== Getters and Setters ====================

    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public void setBalanceAfter(double balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    public String getRecipientAccount() {
        return recipientAccount;
    }

    public void setRecipientAccount(String recipientAccount) {
        this.recipientAccount = recipientAccount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Timestamp getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(Timestamp transactionDate) {
        this.transactionDate = transactionDate;
    }

    /**
     * Returns formatted amount with currency symbol.
     */
    public String getFormattedAmount() {
        String prefix = (transactionType.equals(TYPE_DEPOSIT) || transactionType.equals(TYPE_TRANSFER_IN))
                ? "+ ₹ " : "- ₹ ";
        return prefix + String.format("%,.2f", amount);
    }

    /**
     * Returns formatted balance after transaction.
     */
    public String getFormattedBalanceAfter() {
        return String.format("₹ %,.2f", balanceAfter);
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + transactionId +
                ", type='" + transactionType + '\'' +
                ", amount=" + getFormattedAmount() +
                ", date=" + transactionDate +
                '}';
    }
}
