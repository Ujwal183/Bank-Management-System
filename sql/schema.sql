-- ============================================================
-- Bank Management System - Database Schema
-- Author: Ujwal
-- Created: 2026-05-14
-- Database: bank_management_system
-- ============================================================

-- Create database
CREATE DATABASE IF NOT EXISTS bank_management_system;
USE bank_management_system;

-- ============================================================
-- Table: admins
-- Stores administrator credentials and information
-- ============================================================
CREATE TABLE IF NOT EXISTS admins (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL
) ENGINE=InnoDB;

-- ============================================================
-- Table: customers
-- Stores customer personal information
-- ============================================================
CREATE TABLE IF NOT EXISTS customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(15) NOT NULL,
    address VARCHAR(255),
    city VARCHAR(50),
    state VARCHAR(50),
    pin_code VARCHAR(10),
    date_of_birth DATE,
    gender ENUM('Male', 'Female', 'Other') DEFAULT 'Male',
    id_proof_type VARCHAR(50),
    id_proof_number VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ============================================================
-- Table: accounts
-- Stores bank account information linked to customers
-- ============================================================
CREATE TABLE IF NOT EXISTS accounts (
    account_id INT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    customer_id INT NOT NULL,
    account_type ENUM('Savings', 'Current', 'Fixed Deposit') DEFAULT 'Savings',
    balance DECIMAL(15, 2) DEFAULT 0.00,
    pin VARCHAR(10) NOT NULL,
    status ENUM('Active', 'Inactive', 'Closed') DEFAULT 'Active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- Table: transactions
-- Stores all transaction records
-- ============================================================
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL,
    transaction_type ENUM('Deposit', 'Withdrawal', 'Transfer In', 'Transfer Out') NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    balance_after DECIMAL(15, 2) NOT NULL,
    recipient_account VARCHAR(20) NULL,
    description VARCHAR(255),
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_number) REFERENCES accounts(account_number)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- Indexes for performance
-- ============================================================
CREATE INDEX idx_account_number ON accounts(account_number);
CREATE INDEX idx_customer_id ON accounts(customer_id);
CREATE INDEX idx_transaction_account ON transactions(account_number);
CREATE INDEX idx_transaction_date ON transactions(transaction_date);

-- ============================================================
-- Insert default admin user
-- Password: admin123
-- ============================================================
INSERT INTO admins (username, password, full_name, email)
VALUES ('admin', 'admin123', 'System Administrator', 'admin@bankms.com');

-- ============================================================
-- Insert sample customer data
-- ============================================================
INSERT INTO customers (first_name, last_name, email, phone, address, city, state, pin_code, date_of_birth, gender, id_proof_type, id_proof_number)
VALUES 
('Rahul', 'Sharma', 'rahul.sharma@email.com', '9876543210', '123 MG Road', 'Mumbai', 'Maharashtra', '400001', '1995-06-15', 'Male', 'Aadhaar', '1234-5678-9012'),
('Priya', 'Patel', 'priya.patel@email.com', '9876543211', '456 Park Street', 'Delhi', 'Delhi', '110001', '1998-03-22', 'Female', 'PAN Card', 'ABCDE1234F'),
('Amit', 'Kumar', 'amit.kumar@email.com', '9876543212', '789 Lake View', 'Bangalore', 'Karnataka', '560001', '1992-11-08', 'Male', 'Voter ID', 'XYZ1234567');

-- ============================================================
-- Insert sample accounts
-- ============================================================
INSERT INTO accounts (account_number, customer_id, account_type, balance, pin, status)
VALUES 
('BMS1000000001', 1, 'Savings', 50000.00, '1234', 'Active'),
('BMS1000000002', 2, 'Current', 125000.00, '5678', 'Active'),
('BMS1000000003', 3, 'Savings', 75000.00, '9012', 'Active');

-- ============================================================
-- Insert sample transactions
-- ============================================================
INSERT INTO transactions (account_number, transaction_type, amount, balance_after, description)
VALUES 
('BMS1000000001', 'Deposit', 50000.00, 50000.00, 'Initial deposit'),
('BMS1000000002', 'Deposit', 125000.00, 125000.00, 'Initial deposit'),
('BMS1000000003', 'Deposit', 75000.00, 75000.00, 'Initial deposit');
