# 🏦 Bank Management System

A professional **Java Swing desktop application** for managing banking operations with MySQL database integration. Built with clean code practices, OOP principles, and industry-standard project structure.

![Java](https://img.shields.io/badge/Java-17+-orange?style=flat-square&logo=java)
![MySQL](https://img.shields.io/badge/MySQL-8.0+-blue?style=flat-square&logo=mysql)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing-green?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)

---

## 📋 Table of Contents

- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Prerequisites](#-prerequisites)
- [Database Setup](#-database-setup)
- [How to Run](#-how-to-run)
- [Default Credentials](#-default-credentials)
- [Screenshots](#-screenshots)
- [OOP Concepts Used](#-oop-concepts-used)
- [Author](#-author)

---

## ✨ Features

### 🔐 Authentication
- Admin login (username/password)
- Customer login (account number/PIN)
- Secure credential validation
- Error handling for invalid logins

### 👥 Customer Management (Admin)
- Create new customers with full profile
- View all customers in a sortable table
- Edit customer information
- Delete customers (cascades to accounts)
- Search by name, email, or phone

### 🏦 Account Management (Admin)
- Create new bank accounts (Savings/Current/Fixed Deposit)
- Auto-generated unique account numbers (BMS format)
- View all accounts with balance details
- Deactivate or delete accounts
- Search accounts by account number

### 💳 Banking Operations (Customer)
- **Deposit** money with descriptions
- **Withdraw** money with balance validation
- **Fund Transfer** between accounts
- **Balance Inquiry** in real-time
- Minimum deposit enforcement (₹500)

### 📄 Transaction Management
- Complete transaction history
- Mini statement (last 10 transactions)
- Transaction timestamps
- Credit/debit indicators
- Transfer tracking between accounts

### 📊 Admin Dashboard
- Total customers count
- Active accounts count
- Total transactions count
- Total bank balance
- Recent transactions table

---

## 🛠 Tech Stack

| Technology | Purpose |
|-----------|---------|
| **Core Java** | Application logic |
| **Java Swing** | GUI framework |
| **JDBC** | Database connectivity |
| **MySQL 8.0+** | Relational database |
| **Collections Framework** | Data management (ArrayList, List) |
| **Exception Handling** | Error management |
| **OOP** | Architecture design |

---

## 📁 Project Structure

```
bank-management-system/
├── src/
│   ├── BankManagementApp.java          # Main entry point
│   ├── database/
│   │   └── DatabaseConnection.java     # Singleton JDBC connection
│   ├── models/
│   │   ├── Account.java                # Account entity
│   │   ├── Admin.java                  # Admin entity
│   │   ├── Customer.java               # Customer entity
│   │   └── Transaction.java            # Transaction entity
│   ├── services/
│   │   ├── AccountService.java         # Account CRUD operations
│   │   ├── AuthService.java            # Authentication logic
│   │   ├── CustomerService.java        # Customer CRUD operations
│   │   └── TransactionService.java     # Banking transactions
│   ├── ui/
│   │   ├── AdminDashboardFrame.java    # Admin dashboard
│   │   ├── CustomerDashboardFrame.java # Customer dashboard
│   │   ├── LoginFrame.java             # Login screen
│   │   └── UIUtils.java               # UI styling utilities
│   └── utilities/
│       ├── AccountNumberGenerator.java # Auto account number generation
│       └── Validator.java              # Input validation
├── sql/
│   └── schema.sql                      # Database schema + sample data
├── lib/                                # JDBC driver JAR (place here)
├── .gitignore
└── README.md
```

---

## 📌 Prerequisites

1. **Java JDK 17+** - [Download](https://www.oracle.com/java/technologies/downloads/)
2. **MySQL 8.0+** - [Download](https://dev.mysql.com/downloads/mysql/)
3. **MySQL Connector/J** (JDBC Driver) - [Download](https://dev.mysql.com/downloads/connector/j/)

---

## 🗃 Database Setup

### Step 1: Start MySQL Server
```bash
# Windows (if installed as service)
net start mysql

# Or open MySQL Workbench
```

### Step 2: Create Database and Tables
```bash
# Login to MySQL
mysql -u root -p

# Run the schema file
source path/to/sql/schema.sql
```

Or copy-paste the contents of `sql/schema.sql` into MySQL Workbench and execute.

### Step 3: Verify Setup
```sql
USE bank_management_system;
SHOW TABLES;
SELECT * FROM admins;
SELECT * FROM customers;
SELECT * FROM accounts;
```

---

## 🚀 How to Run

### Step 1: Download MySQL Connector/J
Download the JAR from [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) and place it in the `lib/` folder.

### Step 2: Update Database Credentials
Edit `src/database/DatabaseConnection.java`:
```java
private static final String URL = "jdbc:mysql://localhost:3306/bank_management_system";
private static final String USERNAME = "root";
private static final String PASSWORD = "your_mysql_password"; // <-- Update this
```

### Step 3: Compile
```bash
# Navigate to project root
cd "bank management system"

# Create output directory
mkdir -p out

# Compile all Java files
javac -cp "lib/mysql-connector-j-8.4.0.jar" -d out src/BankManagementApp.java src/database/*.java src/models/*.java src/services/*.java src/ui/*.java src/utilities/*.java
```

### Step 4: Run
```bash
# Run the application
java -cp "out;lib/mysql-connector-j-8.4.0.jar" BankManagementApp
```

> **Note (Windows):** Use `;` as classpath separator. On Linux/Mac, use `:`.

---

## 🔑 Default Credentials

### Admin Login
| Field | Value |
|-------|-------|
| Username | `admin` |
| Password | `admin123` |

### Customer Login (Sample Accounts)
| Account Number | PIN | Customer |
|---------------|-----|----------|
| `BMS1000000001` | `1234` | Rahul Sharma |
| `BMS1000000002` | `5678` | Priya Patel |
| `BMS1000000003` | `9012` | Amit Kumar |

---

## 🖼 Screenshots

After running the application, you'll see:
1. **Login Screen** - Professional split-panel with gradient branding
2. **Admin Dashboard** - Stats cards, customer/account tables, transaction history
3. **Customer Dashboard** - Balance overview, deposit, withdraw, transfer, statement

---

## 🧱 OOP Concepts Used

| Concept | Implementation |
|---------|---------------|
| **Encapsulation** | Private fields with getters/setters in all model classes |
| **Inheritance** | JFrame extension in UI classes |
| **Abstraction** | Service layer abstracting database operations |
| **Polymorphism** | Method overriding (`toString()`), method overloading (constructors) |

---

## 📝 Key Technical Highlights

- **Singleton Pattern** - DatabaseConnection class
- **Prepared Statements** - SQL injection prevention
- **Transaction Management** - ACID-compliant transfers with commit/rollback
- **Input Validation** - Regex-based validation for email, phone, PIN
- **Collections Framework** - ArrayList for data management
- **Exception Handling** - Try-catch with proper error messages
- **Event Dispatch Thread** - SwingUtilities.invokeLater for thread safety

---

## 👨‍💻 Author

**Ujwal**

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).
