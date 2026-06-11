package models;

import java.sql.Timestamp;

/**
 * Admin model class - Encapsulates administrator information.
 * Used for admin authentication and session management.
 * 
 * @author Ujwal
 * @version 1.0
 */
public class Admin {

    // Private fields (Encapsulation)
    private int adminId;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private Timestamp createdAt;
    private Timestamp lastLogin;

    /**
     * Default constructor.
     */
    public Admin() {
    }

    /**
     * Parameterized constructor.
     */
    public Admin(String username, String password, String fullName, String email) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
    }

    // ==================== Getters and Setters ====================

    public int getAdminId() {
        return adminId;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(Timestamp lastLogin) {
        this.lastLogin = lastLogin;
    }

    @Override
    public String toString() {
        return "Admin{" +
                "adminId=" + adminId +
                ", username='" + username + '\'' +
                ", fullName='" + fullName + '\'' +
                '}';
    }
}
