package com.devHub.dao;

import com.devHub.config.DbConfig;
import com.devHub.model.Order;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class OrderDao {
    private static final Logger LOGGER = Logger.getLogger(OrderDao.class.getName());

    /**
     * Maps a ResultSet row to an Order object.
     */
    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setUserId(rs.getInt("user_id"));
        if (rs.wasNull()) { // Check if user_id was NULL in DB
            order.setUserId(null);
        }
        order.setOrderDate(rs.getTimestamp("order_date").toLocalDateTime());
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setCustomerName(rs.getString("customer_name"));
        order.setCustomerEmail(rs.getString("customer_email"));
        order.setShippingAddress(rs.getString("shipping_address"));
        order.setShippingCity(rs.getString("shipping_city"));
        order.setShippingZipCode(rs.getString("shipping_zip_code"));
        order.setStatus(rs.getString("status"));
        return order;
    }

    /**
     * Adds a new order to the database.
     * This method is designed to be called within a transaction by the OrderService.
     *
     * @param conn The database connection (managed by the service layer for transaction).
     * @param order The Order object to add. Its ID will be generated.
     * @return The generated ID of the new order, or -1 if insertion failed.
     * @throws SQLException if a database access error occurs.
     */
    public int addOrder(Connection conn, Order order) throws SQLException {
        String sql = "INSERT INTO orders (user_id, order_date, total_amount, customer_name, customer_email, shipping_address, shipping_city, shipping_zip_code, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            if (order.getUserId() != null) {
                pstmt.setInt(1, order.getUserId());
            } else {
                pstmt.setNull(1, java.sql.Types.INTEGER); // For guest orders
            }
            pstmt.setTimestamp(2, Timestamp.valueOf(order.getOrderDate()));
            pstmt.setBigDecimal(3, order.getTotalAmount());
            pstmt.setString(4, order.getCustomerName());
            pstmt.setString(5, order.getCustomerEmail());
            pstmt.setString(6, order.getShippingAddress());
            pstmt.setString(7, order.getShippingCity());
            pstmt.setString(8, order.getShippingZipCode());
            pstmt.setString(9, order.getStatus());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    LOGGER.log(Level.INFO, "Order added successfully, generated ID: {0}", rs.getInt(1));
                    return rs.getInt(1); // Return generated order ID
                }
            }
        } finally {
            // Do NOT close the connection here, it's managed by the service layer (transaction)
            if (rs != null) { try { rs.close(); } catch (SQLException e) { LOGGER.log(Level.WARNING, "Error closing ResultSet", e); } }
            if (pstmt != null) { try { pstmt.close(); } catch (SQLException e) { LOGGER.log(Level.WARNING, "Error closing PreparedStatement", e); } }
        }
        LOGGER.severe("Failed to add order to database. No ID generated.");
        return -1; // Indicate failure
    }

    /**
     * Retrieves all orders for a specific user.
     *
     * @param userId The ID of the user.
     * @return A list of orders for the user.
     * @throws Exception if a database access error occurs.
     */
    public List<Order> getOrdersByUserId(int userId) throws Exception {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT id, user_id, order_date, total_amount, customer_name, customer_email, shipping_address, shipping_city, shipping_zip_code, status FROM orders WHERE user_id = ? ORDER BY order_date DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DbConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }
            LOGGER.log(Level.INFO, "Fetched {0} orders for user ID {1}.", new Object[]{orders.size(), userId});
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving orders for user ID " + userId + ": " + e.getMessage(), e);
            throw new Exception("Database error while retrieving user orders.", e);
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return orders;
    }

    /**
     * Retrieves a single order by its ID.
     *
     * @param orderId The ID of the order.
     * @return The Order object if found, null otherwise.
     * @throws Exception if a database access error occurs.
     */
    public Order getOrderById(int orderId) throws Exception {
        String sql = "SELECT id, user_id, order_date, total_amount, customer_name, customer_email, shipping_address, shipping_city, shipping_zip_code, status FROM orders WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Order order = null;
        try {
            conn = DbConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, orderId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                order = mapResultSetToOrder(rs);
                LOGGER.log(Level.FINE, "Order found by ID: {0}", orderId);
            } else {
                LOGGER.log(Level.FINE, "Order not found for ID: {0}", orderId);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving order by ID " + orderId + ": " + e.getMessage(), e);
            throw new Exception("Database error while retrieving order by ID.", e);
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return order;
    }

    /**
     * Retrieves all orders from the database (e.g., for admin dashboard).
     *
     * @return A list of all orders.
     * @throws Exception if a database access error occurs.
     */
    public List<Order> getAllOrders() throws Exception {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT id, user_id, order_date, total_amount, customer_name, customer_email, shipping_address, shipping_city, shipping_zip_code, status FROM orders ORDER BY order_date DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DbConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }
            LOGGER.log(Level.INFO, "Fetched {0} all orders for admin view.", orders.size());
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all orders: " + e.getMessage(), e);
            throw new Exception("Database error while retrieving all orders.", e);
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return orders;
    }

    /**
     * Updates the status of an existing order.
     *
     * @param orderId The ID of the order to update.
     * @param newStatus The new status to set.
     * @return true if the status was updated successfully, false otherwise.
     * @throws Exception if a database access error occurs.
     */
    public boolean updateOrderStatus(int orderId, String newStatus) throws Exception {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DbConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, newStatus);
            pstmt.setInt(2, orderId);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                LOGGER.log(Level.INFO, "Order ID {0} status updated to ''{1}'' successfully.", new Object[]{orderId, newStatus});
                return true;
            } else {
                LOGGER.log(Level.WARNING, "No order found with ID {0} for status update.", orderId);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating order status for ID " + orderId + ": " + e.getMessage(), e);
            throw new Exception("Database error while updating order status.", e);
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
        DbConfig.closeConnection(conn);
    }

    private void closeResources(PreparedStatement pstmt, Connection conn) {
        closeResources(null, pstmt, conn);
    }
}