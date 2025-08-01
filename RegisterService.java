package com.devHub.service;

import com.devHub.dao.UserDao;
import com.devHub.model.User;
import com.devHub.util.PasswordUtil;

import java.util.logging.Level;
import java.util.logging.Logger;

public class RegisterService {
    private static final Logger LOGGER = Logger.getLogger(RegisterService.class.getName());
    private UserDao userDao;

    public RegisterService() {
        this.userDao = new UserDao();
    }

    /**
     * Registers a new user.
     *
     * @param user The User object containing registration details (plain password will be hashed).
     * @return true if registration is successful, false if email already exists or other error.
     * @throws Exception if a database access error occurs or other unexpected issues.
     */
    public boolean registerUser(User user) throws Exception {
        LOGGER.log(Level.INFO, "Attempting to register new user with email: {0}", user.getEmail());

        // Check if user with this email already exists
        if (userDao.getUserByEmail(user.getEmail()) != null) {
            LOGGER.log(Level.WARNING, "Registration failed: User with email {0} already exists.", user.getEmail());
            return false;
        }

        // Hash the password before saving
        String hashedPassword = PasswordUtil.hashPassword(user.getPasswordHash());
        user.setPasswordHash(hashedPassword);

        // Set default role if not already set (e.g., "user")
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("user");
        }

        boolean success = userDao.addUser(user);
        if (success) {
            LOGGER.log(Level.INFO, "User {0} registered successfully.", user.getEmail());
        } else {
            LOGGER.log(Level.SEVERE, "Failed to add user {0} to database.", user.getEmail());
        }
        return success;
    }
}