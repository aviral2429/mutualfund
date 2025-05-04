package com.mutualfund.service;

import com.mutualfund.dao.UserDAO;
import com.mutualfund.model.User;

import java.util.List;

public class UserService {

    private UserDAO userDAO;

    public UserService() {
        userDAO = new UserDAO();
    }

    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    public User getUserById(int userId) {
        return userDAO.getUserById(userId);
    }

    public boolean addUser(User user) {
        // Validate user data before adding
        if (!isValidUser(user)) {
            return false;
        }
        return userDAO.addUser(user);
    }

    public boolean updateUser(User user) {
        // Validate user data before updating
        if (!isValidUser(user)) {
            return false;
        }
        return userDAO.updateUser(user);
    }

    public boolean deleteUser(int userId) {
        return userDAO.deleteUser(userId);
    }

    // Validate user data
    private boolean isValidUser(User user) {
        if (user == null) {
            return false;
        }

        if (user.getName() == null || user.getName().trim().isEmpty()) {
            return false;
        }

        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            return false;
        }

        // Basic email validation
        if (!user.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            return false;
        }

        return true;
    }
}