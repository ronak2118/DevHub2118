package com.devHub.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DbConfig {

    private static final Logger LOGGER = Logger.getLogger(DbConfig.class.getName());

    // Database connection parameters - REPLACE WITH YOUR ACTUAL DATABASE DETAILS
    private static final String DB_URL = "jdbc:mysql://localhost:3306/devicehub_db";
    private static final String DB_USER = "your_db_username"; // e.g., "root"
    private static final String DB_PASSWORD = "your_db_password"; // e.g., "password"

    static {
        // Load the MySQL JDBC driver
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            LOGGER.info("MySQL JDBC Driver registered!");
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "MySQL JDBC Driver not found!", e);
            throw new RuntimeException("Failed to load JDBC driver", e);
        }
    }

    /**
     * Establishes and returns a new database connection.
     * In a production environment, consider using a connection pool.
     *
     * @return A new database Connection object.
     * @throws SQLException if a database access error occurs.
     */
    public static Connection getConnection() throws SQLException {
        LOGGER.log(Level.INFO, "Attempting to get database connection from: {0}", DB_URL);
        try {
            Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            LOGGER.info("Database connection established successfully.");
            return connection;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to connect to database!", e);
            throw e; // Re-throw the exception to be handled by the caller
        }
    }

    /**
     * Closes the given database resources quietly.
     *
     * @param connection The Connection object to close.
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
                LOGGER.fine("Database connection closed.");
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error closing database connection: " + e.getMessage(), e);
            }
        }
    }

    // You can add more specific close methods for Statement, PreparedStatement, ResultSet if needed.
}