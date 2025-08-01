package com.devHub.service;

import com.devHub.dao.UserDao;
import com.devHub.model.User;
import com.devHub.util.PasswordUtil;

import java.util.logging.Level;
import java.util.logging.Logger;

public class LoginService {
    private static final Logger LOGGER = Logger.getLogger(LoginService.class.getName());
    private UserDao userDao;

    public LoginService() {
        this.userDao = new UserDao(); // Initialize UserDao
    }

    /**
     * Authenticates a user based on email and password.
     *
     * @param email The user's email.
     * @param plainPassword The user's plain text password.
     * @return The User object if authentication is successful, null otherwise.
     * @throws Exception if a database access error occurs or other unexpected issues.
     */
    public User authenticateUser(String email, String plainPassword) throws Exception {
        LOGGER.log(Level.INFO, "Attempting to authenticate user: {0}", email);
        User user = userDao.getUserByEmail(email);

        if (user != null) {
            // Verify the provided plain password against the stored hashed password
            if (PasswordUtil.verifyPassword(plainPassword, user.getPasswordHash())) {
                LOGGER.log(Level.INFO, "User {0} authenticated successfully.", email);
                return user;
            } else {
                LOGGER.log(Level.WARNING, "Authentication failed for user {0}: Invalid password.", email);
            }
        } else {
            LOGGER.log(Level.WARNING, "Authentication failed: User with email {0} not found.", email);
        }
        return null; // Authentication failed
    }
}