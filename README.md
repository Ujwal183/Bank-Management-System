# Bank Management System

A Java Swing desktop application that demonstrates customer, account, and transaction workflows with a MySQL database.

## Features

- Separate admin and customer login screens
- Customer and account management
- Savings, current, and fixed-deposit account types
- Deposit, withdrawal, and account-to-account transfer flows
- Transaction history and mini statements
- Admin dashboard with account and transaction summaries

## Technology

- Java 17+
- Java Swing
- JDBC
- MySQL 8.0+

## Project structure

```text
src/
├── database/     MySQL connection management
├── models/       Customer, account, admin, and transaction entities
├── services/     Authentication and banking workflows
├── ui/           Login and dashboard screens
└── utilities/    Validation and account-number helpers
sql/
└── schema.sql    Database schema and sample records
```

## Set up the database

1. Start a local MySQL server.
2. Run `sql/schema.sql` in MySQL Workbench or the MySQL command line. This creates the `bank_management_system` database and inserts sample data.
3. Set your local MySQL connection values in `src/database/DatabaseConnection.java`.

## Compile and run

1. Install JDK 17+ and MySQL Connector/J.
2. Place the Connector/J JAR in a `lib/` directory at the repository root.
3. From the repository root, compile the source files:

```bash
mkdir out
javac -cp "lib/mysql-connector-j-8.4.0.jar" -d out src/BankManagementApp.java src/database/*.java src/models/*.java src/services/*.java src/ui/*.java src/utilities/*.java
```

4. Start the application:

```bash
java -cp "out;lib/mysql-connector-j-8.4.0.jar" BankManagementApp
```

On Linux or macOS, replace the semicolon in the classpath with a colon.

## Demo and security note

This is a learning project with simulated balances; it does not connect to a real bank. The schema contains sample customer records and demo credentials. Use only local test data, replace the sample credentials, and never enter real customer, identity, or financial information.

## License

No license file is currently included in this repository. Add a license if you want to specify how others may use or distribute the project.
