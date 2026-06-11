package utilities;

import java.util.regex.Pattern;

/**
 * Validator - Utility class for input validation.
 * Provides static methods to validate various user inputs.
 * Demonstrates abstraction by hiding validation complexity.
 * 
 * @author Ujwal
 * @version 1.0
 */
public class Validator {

    // Regex patterns for validation
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^[6-9]\\d{9}$");
    private static final Pattern PIN_PATTERN = 
        Pattern.compile("^\\d{4}$");
    private static final Pattern NAME_PATTERN = 
        Pattern.compile("^[A-Za-z\\s]{2,50}$");
    private static final Pattern PIN_CODE_PATTERN = 
        Pattern.compile("^\\d{6}$");

    /**
     * Validates if a string is not null and not empty.
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Validates email format.
     */
    public static boolean isValidEmail(String email) {
        return isNotEmpty(email) && EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Validates Indian phone number format (10 digits starting with 6-9).
     */
    public static boolean isValidPhone(String phone) {
        return isNotEmpty(phone) && PHONE_PATTERN.matcher(phone).matches();
    }

    /**
     * Validates 4-digit PIN.
     */
    public static boolean isValidPin(String pin) {
        return isNotEmpty(pin) && PIN_PATTERN.matcher(pin).matches();
    }

    /**
     * Validates name (letters and spaces only, 2-50 characters).
     */
    public static boolean isValidName(String name) {
        return isNotEmpty(name) && NAME_PATTERN.matcher(name).matches();
    }

    /**
     * Validates Indian PIN code (6 digits).
     */
    public static boolean isValidPinCode(String pinCode) {
        return isNotEmpty(pinCode) && PIN_CODE_PATTERN.matcher(pinCode).matches();
    }

    /**
     * Validates if the amount is positive.
     */
    public static boolean isValidAmount(double amount) {
        return amount > 0;
    }

    /**
     * Validates if the amount is a valid number string.
     */
    public static boolean isValidAmountString(String amountStr) {
        if (!isNotEmpty(amountStr)) return false;
        try {
            double amount = Double.parseDouble(amountStr.trim());
            return amount > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Validates password strength (minimum 6 characters).
     */
    public static boolean isValidPassword(String password) {
        return isNotEmpty(password) && password.length() >= 6;
    }

    /**
     * Validates account number format (starts with BMS).
     */
    public static boolean isValidAccountNumber(String accountNumber) {
        return isNotEmpty(accountNumber) && accountNumber.startsWith("BMS") && accountNumber.length() == 13;
    }

    /**
     * Returns a validation error message or null if valid.
     * Used for comprehensive form validation.
     */
    public static String validateCustomerForm(String firstName, String lastName, String email,
                                               String phone, String pinCode) {
        if (!isValidName(firstName)) {
            return "Invalid first name. Use only letters (2-50 characters).";
        }
        if (!isValidName(lastName)) {
            return "Invalid last name. Use only letters (2-50 characters).";
        }
        if (isNotEmpty(email) && !isValidEmail(email)) {
            return "Invalid email format.";
        }
        if (!isValidPhone(phone)) {
            return "Invalid phone number. Enter 10-digit Indian mobile number.";
        }
        if (isNotEmpty(pinCode) && !isValidPinCode(pinCode)) {
            return "Invalid PIN code. Enter 6-digit PIN code.";
        }
        return null; // All validations passed
    }
}
