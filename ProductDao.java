package com.devHub.dao;

import com.devHub.config.DbConfig;
import com.devHub.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ProductDao {
    private static final Logger LOGGER = Logger.getLogger(ProductDao.class.getName());

    /**
     * Maps a ResultSet row to a Product object.
     */
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        return new Product(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getBigDecimal("price"),
            rs.getInt("rating"),
            rs.getString("image_url"),
            rs.getString("category"),
            rs.getString("brand")
        );
    }

    /**
     * Retrieves all products from the database.
     *
     * @return A list of all products.
     * @throws Exception if a database access error occurs.
     */
    public List<Product> getAllProducts() throws Exception {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT id, name, description, price, rating, image_url, category, brand FROM products ORDER BY id DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DbConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
            LOGGER.info("Fetched all products successfully.");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all products: " + e.getMessage(), e);
            throw new Exception("Database error while retrieving all products.", e);
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return products;
    }

    /**
     * Retrieves a limited number of the latest products for the home page.
     *
     * @param limit The maximum number of products to retrieve.
     * @return A list of the latest products.
     * @throws Exception if a database access error occurs.
     */
    public List<Product> getNLatestProducts(int limit) throws Exception {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT id, name, description, price, rating, image_url, category, brand FROM products ORDER BY id DESC LIMIT ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DbConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, limit);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
            LOGGER.log(Level.INFO, "Fetched {0} latest products.", products.size());
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving latest products: " + e.getMessage(), e);
            throw new Exception("Database error while retrieving latest products.", e);
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return products;
    }

    /**
     * Retrieves a product by its ID.
     *
     * @param id The ID of the product.
     * @return The Product object if found, null otherwise.
     * @throws Exception if a database access error occurs.
     */
    public Product getProductById(int id) throws Exception {
        String sql = "SELECT id, name, description, price, rating, image_url, category, brand FROM products WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Product product = null;
        try {
            conn = DbConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                product = mapResultSetToProduct(rs);
                LOGGER.log(Level.FINE, "Product found by ID: {0}", id);
            } else {
                LOGGER.log(Level.FINE, "Product not found for ID: {0}", id);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving product by ID: " + e.getMessage(), e);
            throw new Exception("Database error while retrieving product by ID.", e);
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return product;
    }

    /**
     * Retrieves products based on various filter criteria.
     *
     * @param search Keyword to search in name or description.
     * @param category Product category.
     * @param brand Product brand.
     * @param minPrice Minimum price.
     * @param maxPrice Maximum price.
     * @param minRating Minimum rating.
     * @return A list of filtered products.
     * @throws Exception if a database access error occurs.
     */
    public List<Product> getFilteredProducts(String search, String category, String brand,
                                             BigDecimal minPrice, BigDecimal maxPrice, Integer minRating) throws Exception {
        List<Product> products = new ArrayList<>();
        StringBuilder sqlBuilder = new StringBuilder("SELECT id, name, description, price, rating, image_url, category, brand FROM products WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (search != null && !search.trim().isEmpty()) {
            sqlBuilder.append(" AND (name LIKE ? OR description LIKE ?)");
            params.add("%" + search + "%");
            params.add("%" + search + "%");
        }
        if (category != null && !category.equalsIgnoreCase("All") && !category.trim().isEmpty()) {
            sqlBuilder.append(" AND category = ?");
            params.add(category);
        }
        if (brand != null && !brand.equalsIgnoreCase("All") && !brand.trim().isEmpty()) {
            sqlBuilder.append(" AND brand = ?");
            params.add(brand);
        }
        if (minPrice != null) {
            sqlBuilder.append(" AND price >= ?");
            params.add(minPrice);
        }
        if (maxPrice != null) {
            sqlBuilder.append(" AND price <= ?");
            params.add(maxPrice);
        }
        if (minRating != null && minRating > 0) {
            sqlBuilder.append(" AND rating >= ?");
            params.add(minRating);
        }

        sqlBuilder.append(" ORDER BY name ASC"); // Default sorting

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DbConfig.getConnection();
            pstmt = conn.prepareStatement(sqlBuilder.toString());

            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof String) {
                    pstmt.setString(i + 1, (String) param);
                } else if (param instanceof BigDecimal) {
                    pstmt.setBigDecimal(i + 1, (BigDecimal) param);
                } else if (param instanceof Integer) {
                    pstmt.setInt(i + 1, (Integer) param);
                }
            }

            rs = pstmt.executeQuery();
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
            LOGGER.log(Level.INFO, "Fetched {0} filtered products.", products.size());
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving filtered products: " + e.getMessage(), e);
            throw new Exception("Database error while retrieving filtered products.", e);
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return products;
    }


    /**
     * Retrieves all unique categories available in products.
     *
     * @return A set of category names.
     * @throws Exception if a database access error occurs.
     */
    public Set<String> getAllCategories() throws Exception {
        Set<String> categories = new HashSet<>();
        String sql = "SELECT DISTINCT category FROM products WHERE category IS NOT NULL AND category != '' ORDER BY category";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DbConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
            LOGGER.info("Fetched all unique categories.");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all categories: " + e.getMessage(), e);
            throw new Exception("Database error while retrieving categories.", e);
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return categories;
    }

    /**
     * Retrieves all unique brands available in products.
     *
     * @return A set of brand names.
     * @throws Exception if a database access error occurs.
     */
    public Set<String> getAllBrands() throws Exception {
        Set<String> brands = new HashSet<>();
        String sql = "SELECT DISTINCT brand FROM products WHERE brand IS NOT NULL AND brand != '' ORDER BY brand";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DbConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                brands.add(rs.getString("brand"));
            }
            LOGGER.info("Fetched all unique brands.");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all brands: " + e.getMessage(), e);
            throw new Exception("Database error while retrieving brands.", e);
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return brands;
    }


    /**
     * Adds a new product to the database.
     *
     * @param product The product to add.
     * @return true if successful, false otherwise.
     * @throws Exception if a database access error occurs.
     */
    public boolean addProduct(Product product) throws Exception {
        String sql = "INSERT INTO products (name, description, price, rating, image_url, category, brand) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DbConfig.getConnection();
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, product.getName());
            pstmt.setString(2, product.getDescription());
            pstmt.setBigDecimal(3, product.getPrice());
            pstmt.setInt(4, product.getRating());
            pstmt.setString(5, product.getImageUrl());
            pstmt.setString(6, product.getCategory());
            pstmt.setString(7, product.getBrand());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        product.setId(generatedKeys.getInt(1)); // Set the generated ID back to the object
                    }
                }
                LOGGER.log(Level.INFO, "Product ''{0}'' added successfully with ID {1}.", new Object[]{product.getName(), product.getId()});
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error adding product: " + e.getMessage(), e);
            throw new Exception("Database error while adding product.", e);
        } finally {
            closeResources(pstmt, conn);
        }
        return false;
    }

    /**
     * Updates an existing product in the database.
     *
     * @param product The product with updated details.
     * @return true if successful, false otherwise.
     * @throws Exception if a database access error occurs.
     */
    public boolean updateProduct(Product product) throws Exception {
        String sql = "UPDATE products SET name = ?, description = ?, price = ?, rating = ?, image_url = ?, category = ?, brand = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DbConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, product.getName());
            pstmt.setString(2, product.getDescription());
            pstmt.setBigDecimal(3, product.getPrice());
            pstmt.setInt(4, product.getRating());
            pstmt.setString(5, product.getImageUrl());
            pstmt.setString(6, product.getCategory());
            pstmt.setString(7, product.getBrand());
            pstmt.setInt(8, product.getId());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                LOGGER.log(Level.INFO, "Product ID {0} updated successfully.", product.getId());
                return true;
            } else {
                LOGGER.log(Level.WARNING, "No product found with ID {0} for update.", product.getId());
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating product ID " + product.getId() + ": " + e.getMessage(), e);
            throw new Exception("Database error while updating product.", e);
        } finally {
            closeResources(pstmt, conn);
        }
        return false;
    }

    /**
     * Deletes a product from the database by its ID.
     *
     * @param id The ID of the product to delete.
     * @return true if successful, false otherwise.
     * @throws Exception if a database access error occurs.
     */
    public boolean deleteProduct(int id) throws Exception {
        String sql = "DELETE FROM products WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DbConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                LOGGER.log(Level.INFO, "Product ID {0} deleted successfully.", id);
                return true;
            } else {
                LOGGER.log(Level.WARNING, "No product found with ID {0} for deletion.", id);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting product ID " + id + ": " + e.getMessage(), e);
            throw new Exception("Database error while deleting product.", e);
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