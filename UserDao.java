package com.devHub.dao;

import com.devHub.config.DbConfig;
import com.devHub.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UserDao {
    private static final Logger LOGGER = Logger.getLogger(UserDao.class.getName());

    /**
     * Adds a new user to the database.
     *
     * @param user The User object to add. The password should already be hashed.
     * @return true if the user was added successfully, false otherwise.
     * @throws Exception if a database access error occurs.
     */
    public boolean addUser(User user) throws Exception {
        String sql = "INSERT INTO users (username, email, password_hash, role) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DbConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPasswordHash());
            pstmt.setString(4, user.getRole());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                LOGGER.log(Level.INFO, "User {0} added successfully to DB.", user.getEmail());
                return true;
            }
        } catch (SQLException e) {
            // Log specific error for debugging
            if (e.getErrorCode() == 1062) { // MySQL error code for duplicate entry
                LOGGER.log(Level.WARNING, "User with email {0} already exists. (Duplicate Entry Error)", user.getEmail());
                throw new Exception("User with this email already exists.", e);
            } else {
                LOGGER.log(Level.SEVERE, "Error adding user: " + e.getMessage(), e);
                throw new Exception("Database error while adding user.", e);
            }
        } finally {
            closeResources(pstmt, conn);
        }
        return false;
    }

    /**
     * Retrieves a user from the database by their email.
     *
     * @param email The email of the user to retrieve.
     * @return A User object if found, null otherwise.
     * @throws Exception if a database access error occurs.
     */
    public User getUserByEmail(String email) throws Exception {
        String sql = "SELECT id, username, email, password_hash, role FROM users WHERE email = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        User user = null;
        try {
            conn = DbConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                user = new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getString("password_hash"),
                    rs.getString("role")
                );
                LOGGER.log(Level.FINE, "User found by email: {0}", email);
            } else {
                LOGGER.log(Level.FINE, "User not found for email: {0}", email);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving user by email: " + e.getMessage(), e);
            throw new Exception("Database error while retrieving user by email.", e);
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return user;
    }

    /**
     * Retrieves a user from the database by their ID.
     *
     * @param id The ID of the user to retrieve.
     * @return A User object if found, null otherwise.
     * @throws Exception if a database access error occurs.
     */
    public User getUserById(int id) throws Exception {
        String sql = "SELECT id, username, email, password_hash, role FROM users WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        User user = null;
        try {
            conn = DbConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                user = new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getString("password_hash"),
                    rs.getString("role")
                );
                LOGGER.log(Level.FINE, "User found by ID: {0}", id);
            } else {
                LOGGER.log(Level.FINE, "User not found for ID: {0}", id);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving user by ID: " + e.getMessage(), e);
            throw new Exception("Database error while retrieving user by ID.", e);
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return user;
    }

    /**
     * Updates an existing user's information in the database.
     *
     * @param user The User object with updated details. Its ID must be set.
     * @return true if the user was updated successfully, false otherwise.
     * @throws Exception if a database access error occurs.
     */
    public boolean updateUser(User user) throws Exception {
        String sql = "UPDATE users SET username = ?, email = ?, password_hash = ?, role = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DbConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPasswordHash());
            pstmt.setString(4, user.getRole());
            pstmt.setInt(5, user.getId());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                LOGGER.log(Level.INFO, "User ID {0} updated successfully.", user.getId());
                return true;
            } else {
                LOGGER.log(Level.WARNING, "No user found with ID {0} for update.", user.getId());
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // MySQL error code for duplicate entry
                LOGGER.log(Level.WARNING, "Update failed: Email {0} is already in use by another user (Duplicate Entry Error)", user.getEmail());
                throw new Exception("Email is already in use by another account.", e);
            } else {
                LOGGER.log(Level.SEVERE, "Error updating user: " + e.getMessage(), e);
                throw new Exception("Database error while updating user.", e);
            }
        } finally {
            closeResources(pstmt, conn);
        }
        return false;
    }

    /**
     * Helper method to close JDBC resources.
     */
    private void closeResources(ResultSet rs, PreparedStatement pstmt, Connection conn) {
        if (rs != null) {
            try { rs.close(); } catch (SQLException e) { LOGGER.log(Level.WARNING, "Error closing ResultSet", e); }
        }
        if (pstmt != null) {
            try { pstmt.close(); } catch (SQLException e) { LOGGER.log(Level.WARNING, "Error closing PreparedStatement", e); }
        }
        DbConfig.closeConnection(conn); // Uses the DBConfig's close method
    }

    private void closeResources(PreparedStatement pstmt, Connection conn) {
        closeResources(null, pstmt, conn);
    }
}