package com.devHub.controller;

import com.devHub.model.Product;
import com.devHub.service.ProductService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/products")
public class productController extends HttpServlet {
    private static final long serialVersionUID = 1L;
	private static final Logger LOGGER = Logger.getLogger(productController.class.getName());
    private ProductService productService;

    @Override
    public void init() throws ServletException {
        super.init();
        productService = new ProductService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LOGGER.info("ProductServlet: Handling GET request for products.");

        // Get filter parameters from request
        String search = request.getParameter("search");
        String category = request.getParameter("category");
        String brand = request.getParameter("brand");
        String minPriceStr = request.getParameter("minPrice");
        String maxPriceStr = request.getParameter("maxPrice");
        String minRatingStr = request.getParameter("minRating");

        BigDecimal minPrice = null;
        BigDecimal maxPrice = null;
        Integer minRating = null;

        try {
            if (minPriceStr != null && !minPriceStr.trim().isEmpty()) {
                minPrice = new BigDecimal(minPriceStr);
            }
            if (maxPriceStr != null && !maxPriceStr.trim().isEmpty()) {
                maxPrice = new BigDecimal(maxPriceStr);
            }
            if (minRatingStr != null && !minRatingStr.trim().isEmpty()) {
                minRating = Integer.parseInt(minRatingStr);
            }
        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Invalid number format for price or rating filter: " + e.getMessage());
            request.setAttribute("errorMessage", "Invalid price or rating value entered.");
        }

        // Pass filter parameters to service layer
        try {
            List<Product> products;
            if (search != null || (category != null && !category.equals("All")) || (brand != null && !brand.equals("All")) ||
                minPrice != null || maxPrice != null || minRating != null) {
                LOGGER.log(Level.INFO, "Applying filters: search='{0}', category='{1}', brand='{2}', minPrice='{3}', maxPrice='{4}', minRating='{5}'",
                        new Object[]{search, category, brand, minPrice, maxPrice, minRating});
                products = productService.getFilteredProducts(search, category, brand, minPrice, maxPrice, minRating);
            } else {
                products = productService.getAllProducts();
                LOGGER.info("Fetching all products (no filters applied).");
            }

            // Also fetch all unique categories and brands for filter dropdowns
            Set<String> categories = productService.getAllCategories();
            Set<String> brands = productService.getAllBrands();

            request.setAttribute("products", products);
            request.setAttribute("categories", categories);
            request.setAttribute("brands", brands);

            // Set current filter selections to pre-fill the form
            request.setAttribute("selectedSearch", search);
            request.setAttribute("selectedCategory", category);
            request.setAttribute("selectedBrand", brand);
            request.setAttribute("selectedMinPrice", minPriceStr);
            request.setAttribute("selectedMaxPrice", maxPriceStr);
            request.setAttribute("selectedMinRating", minRatingStr);

            LOGGER.log(Level.INFO, "Product page loaded with {0} products.", products.size());
            request.getRequestDispatcher("/page/products.jsp").forward(request, response);

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error fetching products with filters: " + e.getMessage(), e);
            request.setAttribute("errorMessage", "Failed to load products. Please try again.");
            request.getRequestDispatcher("/page/products.jsp").forward(request, response);
        }
    }
}