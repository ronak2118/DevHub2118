package com.devHub.controller;

import com.devHub.filter.AuthenticationFilter;
import com.devHub.model.Order;
import com.devHub.model.User;
import com.devHub.service.OrderService;
import com.devHub.service.UpdateService;
import com.devHub.util.SessionUtil;
import com.devHub.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/user/dashboard")
public class userDashboardController extends HttpServlet {
    private static final long serialVersionUID = 1L;
	private static final Logger LOGGER = Logger.getLogger(userDashboardController.class.getName());
    private UpdateService updateService;
    private OrderService orderService;

    @Override
    public void init() throws ServletException {
        super.init();
        updateService = new UpdateService();
        orderService = new OrderService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LOGGER.info("UserDashboardServlet: Handling GET request (display user dashboard).");
        HttpSession session = request.getSession(false);

        // This check is redundant if AuthenticationFilter is properly configured,
        // but kept for robustness/demonstration.
        if (!SessionUtil.isLoggedIn(session)) {
            LOGGER.warning("Unauthorized access attempt to user dashboard.");
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = SessionUtil.getUserFromSession(session);
        if (user == null) {
            // Should not happen if SessionUtil.isLoggedIn is true, but defensive check
            LOGGER.severe("User session exists but User object is null in UserDashboardServlet. doGet");
            response.sendRedirect(request.getContextPath() + "/logout"); // Force re-login
            return;
        }

        try {
            // Fetch user's orders
            List<Order> userOrders = orderService.getOrdersByUserId(user.getId());
            request.setAttribute("userOrders", userOrders);

            LOGGER.log(Level.INFO, "Displaying dashboard for user: {0}", user.getEmail());
            request.getRequestDispatcher("/page/user_dashboard.jsp").forward(request, response);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error fetching user orders for dashboard: " + e.getMessage(), e);
            request.setAttribute("errorMessage", "Could not load your orders. Please try again.");
            request.getRequestDispatcher("/page/user_dashboard.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LOGGER.info("UserDashboardServlet: Handling POST request (update user profile).");
        HttpSession session = request.getSession(false);

        if (!SessionUtil.isLoggedIn(session)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User currentUser = SessionUtil.getUserFromSession(session);
        if (currentUser == null) {
            LOGGER.severe("User session exists but User object is null in UserDashboardServlet. doPost");
            response.sendRedirect(request.getContextPath() + "/logout");
            return;
        }

        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String newPassword = request.getParameter("newPassword");
        String confirmNewPassword = request.getParameter("confirmNewPassword");

        // Set default messages to null so they don't persist if no action is taken or error occurs
        request.setAttribute("errorMessage", null);
        request.setAttribute("successMessage", null);

        // Validate inputs
        if (ValidationUtil.isInputEmpty(username) || ValidationUtil.isInputEmpty(email)) {
            request.setAttribute("errorMessage", "Username and Email cannot be empty.");
            doGet(request, response);
            return;
        }

        if (!ValidationUtil.isValidEmail(email)) {
            request.setAttribute("errorMessage", "Invalid email format.");
            doGet(request, response);
            return;
        }

        User updatedUser = new User(currentUser.getId(), username, email, currentUser.getPasswordHash(), currentUser.getRole()); // Keep current password hash initially

        boolean passwordChanged = false;
        if (newPassword != null && !newPassword.trim().isEmpty()) {
            if (!ValidationUtil.isValidPassword(newPassword, 8)) {
                request.setAttribute("errorMessage", "New password must be at least 8 characters long, include an uppercase letter, a lowercase letter, a number, and a special character.");
                doGet(request, response);
                return;
            }
            if (!newPassword.equals(confirmNewPassword)) {
                request.setAttribute("errorMessage", "New passwords do not match.");
                doGet(request, response);
                return;
            }
            // Password will be hashed in UpdateService
            updatedUser.setPasswordHash(newPassword); // Temporarily store plain password
            passwordChanged = true;
        }

        try {
            boolean updateSuccess = updateService.updateUserProfile(updatedUser, passwordChanged);

            if (updateSuccess) {
                // Update the session user object with the new details (except password hash for security)
                User freshUser = updateService.getUserById(currentUser.getId()); // Get the latest user data from DB
                SessionUtil.setUserInSession(session, freshUser);
                request.setAttribute("successMessage", "Profile updated successfully!");
                LOGGER.log(Level.INFO, "User {0} (ID: {1}) profile updated.", new Object[]{freshUser.getEmail(), freshUser.getId()});
            } else {
                request.setAttribute("errorMessage", "Failed to update profile. Email might already be in use by another account.");
                LOGGER.log(Level.WARNING, "Failed to update profile for user ID: {0}", currentUser.getId());
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating user profile for ID: " + currentUser.getId() + " - " + e.getMessage(), e);
            request.setAttribute("errorMessage", "An unexpected error occurred while updating your profile. Please try again later.");
        }
        doGet(request, response); // Forward back to the dashboard to show messages and updated info
    }
}