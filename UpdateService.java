package com.devHub.service;

import com.devHub.dao.UserDao;
import com.devHub.model.User;
import com.devHub.util.PasswordUtil;

import java.util.logging.Level;
import java.util.logging.Logger;

public class UpdateService {
    private static final Logger LOGGER = Logger.getLogger(UpdateService.class.getName());
    private UserDao userDao;

    public UpdateService() {
        this.userDao = new UserDao();
    }

    /**
     * Updates a user's profile information.
     *
     * @param user The User object with updated details. Its ID must be set.
     * @param passwordChanged True if the password was also changed and needs hashing.
     * @return true if the update is successful, false otherwise (e.g., email conflict).
     * @throws Exception if a database access error occurs.
     */
    public boolean updateUserProfile(User user, boolean passwordChanged) throws Exception {
        LOGGER.log(Level.INFO, "Attempting to update profile for user ID: {0}, Email: {1}", new Object[]{user.getId(), user.getEmail()});

        // Check if the new email already exists for another user
        User existingUserWithEmail = userDao.getUserByEmail(user.getEmail());
        if (existingUserWithEmail != null && existingUserWithEmail.getId() != user.getId()) {
            LOGGER.log(Level.WARNING, "Update failed: Email {0} is already in use by another user (ID: {1}).", new Object[]{user.getEmail(), existingUserWithEmail.getId()});
            return false;
        }

        // If password changed, hash the new password
        if (passwordChanged) {
            String hashedPassword = PasswordUtil.hashPassword(user.getPasswordHash()); // user.getPasswordHash() currently holds plain new password
            user.setPasswordHash(hashedPassword);
            LOGGER.info("Password updated for user ID: " + user.getId());
        } else {
            // If password not changed, retrieve existing hash from DB to ensure it's not overwritten with null/empty
            User currentDbUser = userDao.getUserById(user.getId());
            if (currentDbUser != null) {
                user.setPasswordHash(currentDbUser.getPasswordHash());
            } else {
                LOGGER.log(Level.WARNING, "Could not find user ID {0} to retrieve old password hash during update. This might indicate a problem.", user.getId());
                return false; // User not found, cannot update
            }
        }

        boolean success = userDao.updateUser(user);
        if (success) {
            LOGGER.log(Level.INFO, "User ID {0} profile updated successfully.", user.getId());
        } else {
            LOGGER.log(Level.SEVERE, "Failed to update profile for user ID {0}.", user.getId());
        }
        return success;
    }

    /**
     * Retrieves a user by their ID. Useful after an update to refresh session data.
     * @param id The ID of the user.
     * @return The User object, or null if not found.
     * @throws Exception if a database access error occurs.
     */
    public User getUserById(int id) throws Exception {
        LOGGER.log(Level.INFO, "Fetching user by ID: {0}", id);
        return userDao.getUserById(id);
    }
}