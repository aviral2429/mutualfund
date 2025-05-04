package com.mutualfund.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utility class for password hashing and verification
 */
public class PasswordUtils {

    private static final int SALT_LENGTH = 16;

    /**
     * Generate a random salt for password hashing
     *
     * @return Random salt as a Base64 encoded string
     */
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Hash a password using SHA-256 with the provided salt
     *
     * @param password The plain text password
     * @param salt The salt as a Base64 encoded string
     * @return The hashed password as a Base64 encoded string
     * @throws NoSuchAlgorithmException If the hashing algorithm is not available
     */
    public static String hashPassword(String password, String salt) throws NoSuchAlgorithmException {
        byte[] saltBytes = Base64.getDecoder().decode(salt);

        // Concatenate password and salt
        String passwordWithSalt = password + new String(saltBytes, StandardCharsets.UTF_8);

        // Create hash
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hashedBytes = md.digest(passwordWithSalt.getBytes(StandardCharsets.UTF_8));

        return Base64.getEncoder().encodeToString(hashedBytes);
    }

    /**
     * Verify a password against a stored hash and salt
     *
     * @param enteredPassword The password to verify
     * @param storedHash The stored hash
     * @param storedSalt The stored salt
     * @return true if the password matches, false otherwise
     */
    public static boolean verifyPassword(String enteredPassword, String storedHash, String storedSalt) {
        try {
            String hashedEnteredPassword = hashPassword(enteredPassword, storedSalt);
            return hashedEnteredPassword.equals(storedHash);
        } catch (NoSuchAlgorithmException e) {
            System.err.println("Error verifying password: " + e.getMessage());
            return false;
        }
    }

    /**
     * Generate a random password of specified length
     *
     * @param length The length of the password
     * @return Random password
     */
    public static String generateRandomPassword(int length) {
        if (length < 8) {
            length = 8; // Minimum secure length
        }

        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()";
        StringBuilder password = new StringBuilder();
        SecureRandom random = new SecureRandom();

        for (int i = 0; i < length; i++) {
            int index = random.nextInt(chars.length());
            password.append(chars.charAt(index));
        }

        return password.toString();
    }
}