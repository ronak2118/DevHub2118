package com.devHub.controller;

import com.devHub.model.Product;
import com.devHub.service.ProductService;
import com.devHub.util.CookieUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet({"/home", "/"}) // Handles requests for /home and the root /
public class homeController extends HttpServlet {
    private static final long serialVersionUID = 1L;
	private static final Logger LOGGER = Logger.getLogger(homeController.class.getName());
    private ProductService productService;

    @Override
    public void init() throws ServletException {
        super.init();
        // Initialize ProductService (dependency injection would be better in a larger app)
        productService = new ProductService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LOGGER.info("HomeServlet: Handling GET request.");

        // Cookie Acceptance Check (simple, client-side handled by JS in home.jsp)
        // This server-side check can be for logging or more complex logic if needed.
        if (CookieUtil.getCookie(request, "cookieConsent") == null) {
            LOGGER.info("Cookie consent not found. Client-side script will handle popup.");
            // No server-side action needed here, as the JS in home.jsp manages the popup.
        } else {
            LOGGER.info("Cookie consent already accepted.");
        }

        try {
            // Fetch a limited number of products for the home page (e.g., 8 latest products)
            List<Product> products = productService.getNLatestProducts(8);
            request.setAttribute("products", products);
            LOGGER.log(Level.INFO, "Home page loaded with {0} products.", products.size());
            request.getRequestDispatcher("/page/home.jsp").forward(request, response);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error fetching products for home page: " + e.getMessage(), e);
            request.setAttribute("errorMessage", "Could not load products at this time. Please try again later.");
            request.getRequestDispatcher("/page/home.jsp").forward(request, response); // Still try to show the page
        }
    }
}