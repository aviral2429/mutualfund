package com.mutualfund.util;

/**
 * Utility class for validation operations
 */
public class ValidationUtils {

    /**
     * Validate email format
     *
     * @param email Email string to validate
     * @return true if email is valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        // Basic email validation using regex
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    /**
     * Validate phone number format (simple validation)
     *
     * @param phone Phone string to validate
     * @return true if phone is valid, false otherwise
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return true; // Phone is optional
        }

        // Basic phone validation - only digits, 10 digits
        return phone.matches("\\d{10}");
    }

    /**
     * Check if string is null or empty
     *
     * @param str String to check
     * @return true if string is null or empty, false otherwise
     */
    public static boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Check if value is positive
     *
     * @param value Value to check
     * @return true if value is positive, false otherwise
     */
    public static boolean isPositive(double value) {
        return value > 0;
    }

    /**
     * Check if value is non-negative
     *
     * @param value Value to check
     * @return true if value is non-negative, false otherwise
     */
    public static boolean isNonNegative(double value) {
        return value >= 0;
    }
}