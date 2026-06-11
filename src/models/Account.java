package models;

import java.sql.Timestamp;

/**
 * Account model class - Encapsulates bank account information.
 * Demonstrates encapsulation with private fields and controlled access.
 * 
 * @author Ujwal
 * @version 1.0
 */
public class Account {

    // Private fields (Encapsulation)
    private int accountId;
    private String accountNumber;
    private int customerId;
    private String accountType;
    private double balance;
    private String pin;
    private String status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Associated customer name (for display purposes)
    private String customerName;

    /**
     * Default constructor.
     */
    public Account() {
    }

    /**
     * Parameterized constructor for creating a new account.
     */
    public Account(String accountNumber, int customerId, String accountType,
                   double balance, String pin) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.accountType = accountType;
        this.balance = balance;
        this.pin = pin;
        this.status = "Active";
    }

    // ==================== Getters and Setters ====================

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    /**
     * Checks if the account is active.
     */
    public boolean isActive() {
        return "Active".equalsIgnoreCase(status);
    }

    /**
     * Returns formatted balance string.
     */
    public String getFormattedBalance() {
        return String.format("₹ %,.2f", balance);
    }

    @Override
    public String toString() {
        return "Account{" +
                "accountNumber='" + accountNumber + '\'' +
                ", accountType='" + accountType + '\'' +
                ", balance=" + getFormattedBalance() +
                ", status='" + status + '\'' +
                '}';
    }
}
