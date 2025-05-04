package com.mutualfund.service;

import com.mutualfund.dao.UserDAO;
import com.mutualfund.model.User;
import com.mutualfund.util.PasswordUtils;

import java.security.NoSuchAlgorithmException;
import java.sql.Timestamp;
import java.util.Date;

/**
 * Service for user authentication and registration
 */
public class AuthService {

    private UserDAO userDAO;

    public AuthService() {
        userDAO = new UserDAO();
    }

    /**
     * Authenticate a user with username/email and password
     *
     * @param username Username or email
     * @param password Password
     * @return Authenticated user or null if authentication fails
     */
    public User authenticate(String username, String password) {
        // Get user by email
        User user = userDAO.getUserByEmail(username);

        if (user == null) {
            return null; // User not found
        }

        // Verify password
        String storedHash = user.getPasswordHash();
        String storedSalt = user.getPasswordSalt();

        if (storedHash == null || storedSalt == null) {
            return null; // User has no password set
        }

        boolean verified = PasswordUtils.verifyPassword(password, storedHash, storedSalt);

        if (verified && user.isActive()) {
            // Update last login time
            user.setLastLogin(new Timestamp(System.currentTimeMillis()));
            userDAO.updateUser(user);

            return user;
        }

        return null;
    }

    /**
     * Register a new user
     *
     * @param user User details
     * @param password Password
     * @return true if registration successful, false otherwise
     * @throws NoSuchAlgorithmException If hashing algorithm not available
     */
    public boolean registerUser(User user, String password) throws NoSuchAlgorithmException {
        // Generate salt and hash password
        String salt = PasswordUtils.generateSalt();
        String hash = PasswordUtils.hashPassword(password, salt);

        // Set user auth fields
        user.setPasswordHash(hash);
        user.setPasswordSalt(salt);
        user.setRole("USER");
        user.setActive(true);
        user.setCreatedAt(new Timestamp(System.currentTimeMillis()));

        // Save user
        return userDAO.addUser(user);
    }

    /**
     * Check if a user with the given email already exists
     *
     * @param email Email to check
     * @return true if user exists, false otherwise
     */
    public boolean userExists(String email) {
        return userDAO.getUserByEmail(email) != null;
    }

    /**
     * Change user password
     *
     * @param userId User ID
     * @param oldPassword Old password for verification
     * @param newPassword New password
     * @return true if password change successful, false otherwise
     * @throws NoSuchAlgorithmException If hashing algorithm not available
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword)
            throws NoSuchAlgorithmException {
        // Get user
        User user = userDAO.getUserById(userId);

        if (user == null) {
            return false;
        }

        // Verify old password
        String storedHash = user.getPasswordHash();
        String storedSalt = user.getPasswordSalt();

        if (storedHash == null || storedSalt == null) {
            return false;
        }

        boolean verified = PasswordUtils.verifyPassword(oldPassword, storedHash, storedSalt);

        if (!verified) {
            return false;
        }

        // Generate new salt and hash
        String newSalt = PasswordUtils.generateSalt();
        String newHash = PasswordUtils.hashPassword(newPassword, newSalt);

        // Update user
        user.setPasswordHash(newHash);
        user.setPasswordSalt(newSalt);

        return userDAO.updateUser(user);
    }

    /**
     * Reset user password and generate a new random password
     *
     * @param userId User ID
     * @return New random password or null if reset fails
     * @throws NoSuchAlgorithmException If hashing algorithm not available
     */
    public String resetPassword(int userId) throws NoSuchAlgorithmException {
        // Get user
        User user = userDAO.getUserById(userId);

        if (user == null) {
            return null;
        }

        // Generate new random password
        String newPassword = PasswordUtils.generateRandomPassword(10);

        // Generate new salt and hash
        String newSalt = PasswordUtils.generateSalt();
        String newHash = PasswordUtils.hashPassword(newPassword, newSalt);

        // Update user
        user.setPasswordHash(newHash);
        user.setPasswordSalt(newSalt);

        boolean updated = userDAO.updateUser(user);

        return updated ? newPassword : null;
    }
}