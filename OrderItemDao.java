package com.devHub.dao;

import com.devHub.config.DbConfig;
import com.devHub.model.OrderItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class OrderItemDao {
    private static final Logger LOGGER = Logger.getLogger(OrderItemDao.class.getName());

    /**
     * Maps a ResultSet row to an OrderItem object.
     */
    private OrderItem mapResultSetToOrderItem(ResultSet rs) throws SQLException {
        return new OrderItem(
            rs.getInt("id"),
            rs.getInt("order_id"),
            rs.getInt("product_id"),
            rs.getString("product_name"),
            rs.getBigDecimal("unit_price"),
            rs.getInt("quantity"),
            rs.getBigDecimal("subtotal")
        );
    }

    /**
     * Adds a new order item to the database.
     * This method is designed to be called within a transaction by the OrderService.
     *
     * @param conn The database connection (managed by the service layer for transaction).
     * @param orderItem The OrderItem object to add. Its ID will be generated.
     * @return true if the order item was added successfully, false otherwise.
     * @throws SQLException if a database access error occurs.
     */
    public boolean addOrderItem(Connection conn, OrderItem orderItem) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, product_id, product_name, unit_price, quantity, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, orderItem.getOrderId());
            pstmt.setInt(2, orderItem.getProductId());
            pstmt.setString(3, orderItem.getProductName());
            pstmt.setBigDecimal(4, orderItem.getUnitPrice());
            pstmt.setInt(5, orderItem.getQuantity());
            pstmt.setBigDecimal(6, orderItem.getSubtotal());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                // For simplicity, we're not setting the generated ID back for OrderItem here.
                // If you need the ID, you'd use Statement.RETURN_GENERATED_KEYS like in OrderDao.addOrder.
                LOGGER.log(Level.FINE, "Order item for product ''{0}'' added to order ID {1}.", new Object[]{orderItem.getProductName(), orderItem.getOrderId()});
                return true;
            }
        } finally {
            // Do NOT close the connection here, it's managed by the service layer (transaction)
            if (pstmt != null) { try { pstmt.close(); } catch (SQLException e) { LOGGER.log(Level.WARNING, "Error closing PreparedStatement", e); } }
        }
        LOGGER.log(Level.SEVERE, "Failed to add order item for product {0} to order ID {1}.", new Object[]{orderItem.getProductName(), orderItem.getOrderId()});
        return false;
    }

    /**
     * Retrieves all order items for a specific order.
     *
     * @param orderId The ID of the order.
     * @return A list of OrderItem objects associated with the order.
     * @throws Exception if a database access error occurs.
     */
    public List<OrderItem> getOrderItemsByOrderId(int orderId) throws Exception {
        List<OrderItem> orderItems = new ArrayList<>();
        String sql = "SELECT id, order_id, product_id, product_name, unit_price, quantity, subtotal FROM order_items WHERE order_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DbConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, orderId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                orderItems.add(mapResultSetToOrderItem(rs));
            }
            LOGGER.log(Level.INFO, "Fetched {0} items for order ID {1}.", new Object[]{orderItems.size(), orderId});
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving order items for order ID " + orderId + ": " + e.getMessage(), e);
            throw new Exception("Database error while retrieving order items.", e);
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return orderItems;
    }

    /**
     * Helper method to close JDBC resources.
     * The Connection object is closed by DBConfig.closeConnection if not part of a transaction.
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
}