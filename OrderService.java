package com.devHub.service;

import com.devHub.config.DbConfig;
import com.devHub.dao.OrderDao;
import com.devHub.dao.OrderItemDao;
import com.devHub.model.CartItem;
import com.devHub.model.Order;
import com.devHub.model.OrderItem;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class OrderService {
    private static final Logger LOGGER = Logger.getLogger(OrderService.class.getName());
    private OrderDao orderDao;
    private OrderItemDao orderItemDao;

    public OrderService() {
        this.orderDao = new OrderDao();
        this.orderItemDao = new OrderItemDao();
    }

    /**
     * Places a new order, including its associated order items, in a transactional manner.
     *
     * @param order The Order object to be saved (without ID, will be generated).
     * @param cartItems The list of CartItem objects to convert into OrderItems.
     * @return true if the order is placed successfully, false otherwise.
     * @throws Exception if a database error occurs during the transaction.
     */
    public boolean placeOrder(Order order, List<CartItem> cartItems) throws Exception {
        LOGGER.log(Level.INFO, "Attempting to place order for customer: {0}", order.getCustomerName());
        Connection connection = null;
        boolean success = false;

        try {
            connection = DbConfig.getConnection();
            connection.setAutoCommit(false); // Start transaction

            // 1. Save the Order
            int orderId = orderDao.addOrder(connection, order);
            if (orderId == -1) {
                LOGGER.severe("Failed to add order to database. Rolling back transaction.");
                connection.rollback();
                return false;
            }
            order.setId(orderId); // Set the generated ID back to the order object

            // 2. Save each OrderItem
            for (CartItem cartItem : cartItems) {
                OrderItem orderItem = new OrderItem(
                    orderId,
                    cartItem.getProduct().getId(),
                    cartItem.getProduct().getName(),
                    cartItem.getProduct().getPrice(),
                    cartItem.getQuantity()
                );
                boolean itemAdded = orderItemDao.addOrderItem(connection, orderItem);
                if (!itemAdded) {
                    LOGGER.severe("Failed to add order item for product " + cartItem.getProduct().getName() + ". Rolling back transaction.");
                    connection.rollback();
                    return false;
                }
            }

            connection.commit(); // Commit transaction if all successful
            success = true;
            LOGGER.log(Level.INFO, "Order ID {0} placed successfully with {1} items.", new Object[]{orderId, cartItems.size()});

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "SQL Exception during order placement. Rolling back transaction: " + e.getMessage(), e);
            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException rbEx) {
                    LOGGER.log(Level.SEVERE, "Error rolling back transaction: " + rbEx.getMessage(), rbEx);
                }
            }
            throw new Exception("Database error during order placement.", e);
        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true); // Restore auto-commit mode
                } catch (SQLException acEx) {
                    LOGGER.log(Level.SEVERE, "Error resetting auto-commit: " + acEx.getMessage(), acEx);
                }
                DbConfig.closeConnection(connection);
            }
        }
        return success;
    }

    /**
     * Retrieves all orders for a specific user.
     *
     * @param userId The ID of the user.
     * @return A list of orders for the user.
     * @throws Exception if a database access error occurs.
     */
    public List<Order> getOrdersByUserId(int userId) throws Exception {
        LOGGER.log(Level.INFO, "Fetching orders for user ID: {0}", userId);
        List<Order> orders = orderDao.getOrdersByUserId(userId);
        // Optionally, fetch order items for each order if needed for detailed display
        for (Order order : orders) {
            List<OrderItem> items = orderItemDao.getOrderItemsByOrderId(order.getId());
            order.setOrderItems(items);
        }
        LOGGER.log(Level.INFO, "Found {0} orders for user ID: {1}", new Object[]{orders.size(), userId});
        return orders;
    }

    /**
     * Retrieves a single order by its ID, including its items.
     * @param orderId The ID of the order.
     * @return The Order object, or null if not found.
     * @throws Exception if a database error occurs.
     */
    public Order getOrderById(int orderId) throws Exception {
        LOGGER.log(Level.INFO, "Fetching order by ID: {0}", orderId);
        Order order = orderDao.getOrderById(orderId);
        if (order != null) {
            List<OrderItem> items = orderItemDao.getOrderItemsByOrderId(orderId);
            order.setOrderItems(items);
            LOGGER.log(Level.INFO, "Order ID {0} found with {1} items.", new Object[]{orderId, items.size()});
        } else {
            LOGGER.log(Level.WARNING, "Order ID {0} not found.", orderId);
        }
        return order;
    }

    // Admin-specific methods (optional, depending on admin dashboard features)
    public List<Order> getAllOrders() throws Exception {
        LOGGER.info("Fetching all orders (for admin).");
        List<Order> orders = orderDao.getAllOrders();
        // Populate order items for each order
        for (Order order : orders) {
            List<OrderItem> items = orderItemDao.getOrderItemsByOrderId(order.getId());
            order.setOrderItems(items);
        }
        return orders;
    }

    public boolean updateOrderStatus(int orderId, String newStatus) throws Exception {
        LOGGER.log(Level.INFO, "Updating status for order ID {0} to {1}.", new Object[]{orderId, newStatus});
        return orderDao.updateOrderStatus(orderId, newStatus);
    }
}