package com.devHub.controller;

import com.devHub.model.CartItem;
import com.devHub.model.Order;
import com.devHub.model.User;
import com.devHub.service.CartService;
import com.devHub.service.OrderService;
import com.devHub.util.SessionUtil;
import com.devHub.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/checkout")
public class checkoutController extends HttpServlet {
    private static final long serialVersionUID = 1L;
	private static final Logger LOGGER = Logger.getLogger(checkoutController.class.getName());
    private CartService cartService;
    private OrderService orderService;

    @Override
    public void init() throws ServletException {
        super.init();
        cartService = new CartService();
        orderService = new OrderService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LOGGER.info("CheckoutServlet: Handling GET request (display checkout page).");
        HttpSession session = request.getSession(false);

        if (session == null || cartService.getCartItems(session).isEmpty()) {
            request.setAttribute("errorMessage", "Your cart is empty. Please add items before checking out.");
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        User currentUser = SessionUtil.getUserFromSession(session);
        if (currentUser != null) {
            // Pre-fill user information if logged in
            request.setAttribute("fullName", currentUser.getUsername());
            request.setAttribute("email", currentUser.getEmail());
            // Address details would ideally come from user profile in DB
            // For now, these are just placeholders or filled on POST if not available.
        }

        List<CartItem> cartItems = cartService.getCartItems(session);
        BigDecimal cartTotal = cartService.calculateCartTotal(cartItems);

        request.setAttribute("cartItems", cartItems);
        request.setAttribute("cartTotal", cartTotal);
        request.getRequestDispatcher("/page/checkout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LOGGER.info("CheckoutServlet: Handling POST request (process payment).");
        HttpSession session = request.getSession(false);

        if (session == null || cartService.getCartItems(session).isEmpty()) {
            request.setAttribute("errorMessage", "Your cart is empty. Please add items before checking out.");
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        // 1. Get Shipping Information
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String address = request.getParameter("address");
        String city = request.getParameter("city");
        String zipCode = request.getParameter("zipCode");

        // 2. Get Payment Information
        String cardNumber = request.getParameter("cardNumber");
        String expiryDate = request.getParameter("expiryDate");
        String cvv = request.getParameter("cvv");

        // Basic validation for form fields
        if (ValidationUtil.isInputEmpty(fullName) || ValidationUtil.isInputEmpty(email) ||
            ValidationUtil.isInputEmpty(address) || ValidationUtil.isInputEmpty(city) ||
            ValidationUtil.isInputEmpty(zipCode) || ValidationUtil.isInputEmpty(cardNumber) ||
            ValidationUtil.isInputEmpty(expiryDate) || ValidationUtil.isInputEmpty(cvv)) {
            request.setAttribute("errorMessage", "All shipping and payment fields are required.");
            // Re-populate fields for user convenience
            request.setAttribute("fullName", fullName);
            request.setAttribute("email", email);
            request.setAttribute("address", address);
            request.setAttribute("city", city);
            request.setAttribute("zipCode", zipCode);
            doGet(request, response); // Forward to GET to display error and pre-filled fields
            return;
        }

        if (!ValidationUtil.isValidEmail(email)) {
            request.setAttribute("errorMessage", "Invalid email format.");
            request.setAttribute("fullName", fullName);
            request.setAttribute("address", address);
            request.setAttribute("city", city);
            request.setAttribute("zipCode", zipCode);
            doGet(request, response);
            return;
        }

        // Payment validation (simplified for example)
        if (!ValidationUtil.isValidCreditCardNumber(cardNumber) ||
            !ValidationUtil.isValidExpiryDate(expiryDate) ||
            !ValidationUtil.isValidCVV(cvv)) {
            request.setAttribute("errorMessage", "Invalid credit card details.");
            request.setAttribute("fullName", fullName);
            request.setAttribute("email", email);
            request.setAttribute("address", address);
            request.setAttribute("city", city);
            request.setAttribute("zipCode", zipCode);
            doGet(request, response);
            return;
        }

        try {
            List<CartItem> cartItems = cartService.getCartItems(session);
            BigDecimal cartTotal = cartService.calculateCartTotal(cartItems);
            User user = SessionUtil.getUserFromSession(session);
            Integer userId = (user != null) ? user.getId() : null; // Link order to user if logged in

            // Create and save the order
            Order newOrder = new Order(0, userId, cartTotal, fullName, email, address, city, zipCode, "Pending"); // Initial status
            boolean orderPlaced = orderService.placeOrder(newOrder, cartItems);

            if (orderPlaced) {
                // Clear the cart after successful order
                cartService.clearCart(session);
                LOGGER.log(Level.INFO, "Order placed successfully for user ID: {0}, Total: {1}", new Object[]{userId, cartTotal});
                request.setAttribute("successMessage", "Your order has been placed successfully! Thank you for your purchase.");
                response.sendRedirect(request.getContextPath() + "/home?orderSuccess=true");
            } else {
                LOGGER.warning("Order placement failed for user ID: " + userId);
                request.setAttribute("errorMessage", "Failed to place your order. Please try again.");
                // Re-populate fields for user convenience
                request.setAttribute("fullName", fullName);
                request.setAttribute("email", email);
                request.setAttribute("address", address);
                request.setAttribute("city", city);
                request.setAttribute("zipCode", zipCode);
                doGet(request, response); // Forward to GET to display error
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error during checkout process: " + e.getMessage(), e);
            request.setAttribute("errorMessage", "An unexpected error occurred during checkout. Please try again later.");
            // Re-populate fields for user convenience
            request.setAttribute("fullName", fullName);
            request.setAttribute("email", email);
            request.setAttribute("address", address);
            request.setAttribute("city", city);
            request.setAttribute("zipCode", zipCode);
            doGet(request, response); // Forward to GET to display error
        }
    }
}