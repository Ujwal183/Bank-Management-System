package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnection - Singleton class for managing MySQL database connections.
 * Uses JDBC to establish and manage connections to the bank_management_system database.
 * 
 * @author Ujwal
 * @version 1.0
 */
public class DatabaseConnection {

    // Database configuration constants
    private static final String URL = "jdbc:mysql://localhost:3306/bank_management_system";
    private static final String USERNAME = "root";
    private static final String PASSWORD = ""; // Update with your MySQL password
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    // Singleton instance
    private static DatabaseConnection instance;
    private Connection connection;

    /**
     * Private constructor - loads JDBC driver.
     * Prevents external instantiation (Singleton pattern).
     */
    private DatabaseConnection() {
        try {
            Class.forName(DRIVER);
            System.out.println("[DB] MySQL JDBC Driver loaded successfully.");
        } catch (ClassNotFoundException e) {
            System.err.println("[DB ERROR] MySQL JDBC Driver not found!");
            e.printStackTrace();
        }
    }

    /**
     * Returns the singleton instance of DatabaseConnection.
     * Thread-safe implementation using synchronized block.
     * 
     * @return DatabaseConnection singleton instance
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Establishes and returns a connection to the MySQL database.
     * Reuses existing connection if it's still valid.
     * 
     * @return Connection object to the database
     * @throws SQLException if connection fails
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println("[DB] Connection established successfully.");
            } catch (SQLException e) {
                System.err.println("[DB ERROR] Failed to connect to database!");
                throw e;
            }
        }
        return connection;
    }

    /**
     * Closes the database connection safely.
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed successfully.");
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Failed to close connection!");
            e.printStackTrace();
        }
    }

    /**
     * Tests the database connection.
     * 
     * @return true if connection is successful, false otherwise
     */
    public boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
