package com.devHub.controller;

import com.devHub.model.Product;
import com.devHub.model.User;
import com.devHub.service.ProductService;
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
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/admin/product")
public class adminProductController extends HttpServlet {
    private static final long serialVersionUID = 1L;
	private static final Logger LOGGER = Logger.getLogger(adminProductController.class.getName());
    private ProductService productService;

    @Override
    public void init() throws ServletException {
        super.init();
        productService = new ProductService();
    }

    // Admins usually don't "GET" this endpoint directly for products; they use the dashboard.
    // However, if direct access is attempted, redirect to dashboard.
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LOGGER.warning("AdminProductServlet: Direct GET request not intended. Redirecting to admin dashboard.");
        response.sendRedirect(request.getContextPath() + "/admin/dashboard");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LOGGER.info("AdminProductServlet: Handling POST request for product management.");

        HttpSession session = request.getSession(false);
        // Security check: ensure admin is logged in
        User currentUser = SessionUtil.getUserFromSession(session);
        if (currentUser == null || !"admin".equals(currentUser.getRole())) {
            LOGGER.warning("Unauthorized access attempt to AdminProductServlet by user: " + (currentUser != null ? currentUser.getEmail() : "Guest"));
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        String message = "";
        boolean success = false;

        try {
            switch (action) {
                case "add":
                    message = handleAddProduct(request);
                    success = message.contains("successfully"); // Simple check for success
                    break;
                case "update":
                    message = handleUpdateProduct(request);
                    success = message.contains("successfully");
                    break;
                case "delete":
                    message = handleDeleteProduct(request);
                    success = message.contains("successfully");
                    break;
                default:
                    message = "Invalid product action.";
                    LOGGER.warning("AdminProductServlet: Unknown action received: " + action);
            }
        } catch (NumberFormatException e) {
            message = "Invalid ID, price, or rating format.";
            LOGGER.log(Level.WARNING, "AdminProductServlet: Number format exception for action '" + action + "': " + e.getMessage(), e);
        } catch (Exception e) {
            message = "An unexpected error occurred: " + e.getMessage();
            LOGGER.log(Level.SEVERE, "AdminProductServlet: Error processing action '" + action + "': " + e.getMessage(), e);
        }

        if (success) {
            request.getSession().setAttribute("successMessage", message);
        } else {
            request.getSession().setAttribute("errorMessage", message);
        }
        response.sendRedirect(request.getContextPath() + "/admin/dashboard"); // Redirect back to admin dashboard
    }

    private String handleAddProduct(HttpServletRequest request) throws Exception {
        String name = request.getParameter("name");
        String description = request.getParameter("description");
        String priceStr = request.getParameter("price");
        String ratingStr = request.getParameter("rating");
        String imageUrl = request.getParameter("imageUrl");
        String category = request.getParameter("category");
        String brand = request.getParameter("brand");

        if (ValidationUtil.isInputEmpty(name, priceStr, ratingStr, imageUrl, category, brand)) {
            return "All fields are required to add a product.";
        }
        if (!ValidationUtil.isValidDecimal(priceStr)) {
            return "Invalid price format.";
        }
        if (!ValidationUtil.isValidRating(ratingStr)) {
            return "Rating must be an integer between 1 and 5.";
        }

        BigDecimal price = new BigDecimal(priceStr);
        int rating = Integer.parseInt(ratingStr);

        Product product = new Product(0, name, description, price, rating, imageUrl, category, brand);
        if (productService.addProduct(product)) {
            LOGGER.log(Level.INFO, "Product added: {0}", name);
            return "Product '" + name + "' added successfully!";
        } else {
            return "Failed to add product. Product might already exist or a database error occurred.";
        }
    }

    private String handleUpdateProduct(HttpServletRequest request) throws Exception {
        String idStr = request.getParameter("id");
        if (ValidationUtil.isInputEmpty(idStr)) {
            return "Product ID is required for update.";
        }
        int id = Integer.parseInt(idStr);
        
        Product existingProduct = productService.getProductById(id);
        if (existingProduct == null) {
            return "Product with ID " + id + " not found.";
        }

        String name = request.getParameter("name");
        String description = request.getParameter("description");
        String priceStr = request.getParameter("price");
        String ratingStr = request.getParameter("rating");
        String imageUrl = request.getParameter("imageUrl");
        String category = request.getParameter("category");
        String brand = request.getParameter("brand");

        // Update fields only if they are provided (not empty)
        if (!ValidationUtil.isInputEmpty(name)) existingProduct.setName(name);
        if (!ValidationUtil.isInputEmpty(description)) existingProduct.setDescription(description);
        if (!ValidationUtil.isInputEmpty(priceStr)) {
            if (!ValidationUtil.isValidDecimal(priceStr)) return "Invalid price format.";
            existingProduct.setPrice(new BigDecimal(priceStr));
        }
        if (!ValidationUtil.isInputEmpty(ratingStr)) {
            if (!ValidationUtil.isValidRating(ratingStr)) return "Rating must be an integer between 1 and 5.";
            existingProduct.setRating(Integer.parseInt(ratingStr));
        }
        if (!ValidationUtil.isInputEmpty(imageUrl)) existingProduct.setImageUrl(imageUrl);
        if (!ValidationUtil.isInputEmpty(category)) existingProduct.setCategory(category);
        if (!ValidationUtil.isInputEmpty(brand)) existingProduct.setBrand(brand);

        if (productService.updateProduct(existingProduct)) {
            LOGGER.log(Level.INFO, "Product updated: ID {0}, Name {1}", new Object[]{id, existingProduct.getName()});
            return "Product ID " + id + " updated successfully!";
        } else {
            return "Failed to update product ID " + id + ".";
        }
    }

    private String handleDeleteProduct(HttpServletRequest request) throws Exception {
        String idStr = request.getParameter("id");
        if (ValidationUtil.isInputEmpty(idStr)) {
            return "Product ID is required for deletion.";
        }
        int id = Integer.parseInt(idStr);

        if (productService.deleteProduct(id)) {
            LOGGER.log(Level.INFO, "Product deleted: ID {0}", id);
            return "Product ID " + id + " deleted successfully!";
        } else {
            return "Failed to delete product ID " + id + ". Product not found or a database error occurred.";
        }
    }
}