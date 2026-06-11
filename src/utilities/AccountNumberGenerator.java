package utilities;

import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * AccountNumberGenerator - Generates unique auto-incrementing account numbers.
 * Format: BMS + 10-digit number (e.g., BMS1000000004)
 * 
 * @author Ujwal
 * @version 1.0
 */
public class AccountNumberGenerator {

    private static final String PREFIX = "BMS";
    private static final long START_NUMBER = 1000000001L;

    /**
     * Generates the next unique account number by querying the database
     * for the highest existing account number and incrementing it.
     * 
     * @return String - the next available account number
     */
    public static String generateNextAccountNumber() {
        String query = "SELECT account_number FROM accounts ORDER BY account_id DESC LIMIT 1";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String lastAccountNumber = rs.getString("account_number");
                // Extract numeric part and increment
                long numericPart = Long.parseLong(lastAccountNumber.substring(PREFIX.length()));
                return PREFIX + (numericPart + 1);
            } else {
                // First account - return starting number
                return PREFIX + START_NUMBER;
            }

        } catch (SQLException e) {
            System.err.println("[ERROR] Failed to generate account number: " + e.getMessage());
            // Fallback: generate based on timestamp
            return PREFIX + System.currentTimeMillis() % 10000000000L;
        }
    }
}
