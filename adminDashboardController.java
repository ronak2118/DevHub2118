package com.devHub.controller;

import com.devHub.model.Product;
import com.devHub.model.User;
import com.devHub.service.ProductService;
import com.devHub.util.SessionUtil;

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

@WebServlet("/admin/dashboard")
public class adminDashboardController extends HttpServlet {
    private static final long serialVersionUID = 1L;
	private static final Logger LOGGER = Logger.getLogger(adminDashboardController.class.getName());
    private ProductService productService;

    @Override
    public void init() throws ServletException {
        super.init();
        productService = new ProductService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LOGGER.info("AdminDashboardServlet: Handling GET request (display admin dashboard).");
        HttpSession session = request.getSession(false);

        // Security Check: Ensure user is logged in and is an admin
        User currentUser = SessionUtil.getUserFromSession(session);
        if (currentUser == null || !"admin".equals(currentUser.getRole())) {
            LOGGER.warning("Unauthorized access attempt to admin dashboard by user: " + (currentUser != null ? currentUser.getEmail() : "Guest"));
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            // Fetch all products for display in the admin dashboard table
            List<Product> allProducts = productService.getAllProducts();
            request.setAttribute("allProducts", allProducts);

            // Retrieve and clear messages from session (set by AdminProductServlet)
            String successMessage = (String) session.getAttribute("successMessage");
            String errorMessage = (String) session.getAttribute("errorMessage");
            if (successMessage != null) {
                request.setAttribute("successMessage", successMessage);
                session.removeAttribute("successMessage");
            }
            if (errorMessage != null) {
                request.setAttribute("errorMessage", errorMessage);
                session.removeAttribute("errorMessage");
            }

            LOGGER.info("Admin dashboard loaded for admin user: " + currentUser.getEmail());
            request.getRequestDispatcher("/page/admin_dashboard.jsp").forward(request, response);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error fetching products for admin dashboard: " + e.getMessage(), e);
            request.setAttribute("errorMessage", "Failed to load admin dashboard data. Please try again.");
            request.getRequestDispatcher("/page/admin_dashboard.jsp").forward(request, response);
        }
    }

    // No doPost needed for displaying; product management is handled by AdminProductServlet
}