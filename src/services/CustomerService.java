package services;

import database.DatabaseConnection;
import models.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CustomerService - Handles all CRUD operations for customer management.
 * Demonstrates use of Collections Framework (ArrayList) and prepared statements.
 * 
 * @author Ujwal
 * @version 1.0
 */
public class CustomerService {

    /**
     * Creates a new customer record in the database.
     * @return generated customer ID, or -1 if insertion fails
     */
    public int createCustomer(Customer customer) {
        String query = "INSERT INTO customers (first_name, last_name, email, phone, address, " +
                       "city, state, pin_code, date_of_birth, gender, id_proof_type, id_proof_number) " +
                       "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, customer.getFirstName());
            stmt.setString(2, customer.getLastName());
            stmt.setString(3, customer.getEmail());
            stmt.setString(4, customer.getPhone());
            stmt.setString(5, customer.getAddress());
            stmt.setString(6, customer.getCity());
            stmt.setString(7, customer.getState());
            stmt.setString(8, customer.getPinCode());
            if (customer.getDateOfBirth() != null) {
                stmt.setDate(9, new java.sql.Date(customer.getDateOfBirth().getTime()));
            } else {
                stmt.setNull(9, Types.DATE);
            }
            stmt.setString(10, customer.getGender());
            stmt.setString(11, customer.getIdProofType());
            stmt.setString(12, customer.getIdProofNumber());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] Failed to create customer: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Retrieves a customer by their ID.
     */
    public Customer getCustomerById(int customerId) {
        String query = "SELECT * FROM customers WHERE customer_id = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToCustomer(rs);
            }
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] Failed to get customer: " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves a customer by their account number.
     */
    public Customer getCustomerByAccountNumber(String accountNumber) {
        String query = "SELECT c.* FROM customers c JOIN accounts a ON c.customer_id = a.customer_id WHERE a.account_number = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, accountNumber);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToCustomer(rs);
            }
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] Failed to get customer by account: " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves all customers from the database.
     * Uses ArrayList from Collections Framework.
     */
    public List<Customer> getAllCustomers() {
        List<Customer> customers = new ArrayList<>();
        String query = "SELECT * FROM customers ORDER BY customer_id DESC";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] Failed to get all customers: " + e.getMessage());
        }
        return customers;
    }

    /**
     * Searches customers by name, email, or phone.
     */
    public List<Customer> searchCustomers(String searchTerm) {
        List<Customer> customers = new ArrayList<>();
        String query = "SELECT * FROM customers WHERE first_name LIKE ? OR last_name LIKE ? " +
                       "OR email LIKE ? OR phone LIKE ? ORDER BY customer_id DESC";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            String term = "%" + searchTerm + "%";
            stmt.setString(1, term);
            stmt.setString(2, term);
            stmt.setString(3, term);
            stmt.setString(4, term);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] Failed to search customers: " + e.getMessage());
        }
        return customers;
    }

    /**
     * Updates customer information.
     */
    public boolean updateCustomer(Customer customer) {
        String query = "UPDATE customers SET first_name = ?, last_name = ?, email = ?, " +
                       "phone = ?, address = ?, city = ?, state = ?, pin_code = ?, " +
                       "gender = ?, id_proof_type = ?, id_proof_number = ? WHERE customer_id = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, customer.getFirstName());
            stmt.setString(2, customer.getLastName());
            stmt.setString(3, customer.getEmail());
            stmt.setString(4, customer.getPhone());
            stmt.setString(5, customer.getAddress());
            stmt.setString(6, customer.getCity());
            stmt.setString(7, customer.getState());
            stmt.setString(8, customer.getPinCode());
            stmt.setString(9, customer.getGender());
            stmt.setString(10, customer.getIdProofType());
            stmt.setString(11, customer.getIdProofNumber());
            stmt.setInt(12, customer.getCustomerId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] Failed to update customer: " + e.getMessage());
        }
        return false;
    }

    /**
     * Deletes a customer (cascades to accounts and transactions).
     */
    public boolean deleteCustomer(int customerId) {
        String query = "DELETE FROM customers WHERE customer_id = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, customerId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SERVICE ERROR] Failed to delete customer: " + e.getMessage());
        }
        return false;
    }

    /**
     * Gets total number of customers.
     */
    public int getCustomerCount() {
        String query = "SELECT COUNT(*) AS total FROM customers";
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
     * Maps a ResultSet row to a Customer object (DRY principle).
     */
    private Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setCustomerId(rs.getInt("customer_id"));
        customer.setFirstName(rs.getString("first_name"));
        customer.setLastName(rs.getString("last_name"));
        customer.setEmail(rs.getString("email"));
        customer.setPhone(rs.getString("phone"));
        customer.setAddress(rs.getString("address"));
        customer.setCity(rs.getString("city"));
        customer.setState(rs.getString("state"));
        customer.setPinCode(rs.getString("pin_code"));
        customer.setDateOfBirth(rs.getDate("date_of_birth"));
        customer.setGender(rs.getString("gender"));
        customer.setIdProofType(rs.getString("id_proof_type"));
        customer.setIdProofNumber(rs.getString("id_proof_number"));
        customer.setCreatedAt(rs.getTimestamp("created_at"));
        customer.setUpdatedAt(rs.getTimestamp("updated_at"));
        return customer;
    }
}
