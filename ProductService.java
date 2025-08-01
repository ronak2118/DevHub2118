package com.devHub.service;

import com.devHub.dao.ProductDao;
import com.devHub.model.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ProductService {
    private static final Logger LOGGER = Logger.getLogger(ProductService.class.getName());
    private ProductDao productDao;

    public ProductService() {
        this.productDao = new ProductDao();
    }

    /**
     * Retrieves all products from the database.
     * @return A list of all products.
     * @throws Exception if a database access error occurs.
     */
    public List<Product> getAllProducts() throws Exception {
        LOGGER.info("Fetching all products.");
        return productDao.getAllProducts();
    }

    /**
     * Retrieves a limited number of the latest products.
     * @param limit The maximum number of products to retrieve.
     * @return A list of the latest products.
     * @throws Exception if a database access error occurs.
     */
    public List<Product> getNLatestProducts(int limit) throws Exception {
        LOGGER.log(Level.INFO, "Fetching {0} latest products.", limit);
        return productDao.getNLatestProducts(limit);
    }

    /**
     * Retrieves a product by its ID.
     * @param id The ID of the product.
     * @return The Product object if found, null otherwise.
     * @throws Exception if a database access error occurs.
     */
    public Product getProductById(int id) throws Exception {
        LOGGER.log(Level.INFO, "Fetching product by ID: {0}", id);
        return productDao.getProductById(id);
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
        LOGGER.log(Level.INFO, "Fetching filtered products: search=''{0}'', category=''{1}'', brand=''{2}'', price range=''{3}''-''{4}'', minRating=''{5}''",
                new Object[]{search, category, brand, minPrice, maxPrice, minRating});
        return productDao.getFilteredProducts(search, category, brand, minPrice, maxPrice, minRating);
    }

    /**
     * Retrieves all unique categories available in products.
     * @return A set of category names.
     * @throws Exception if a database access error occurs.
     */
    public Set<String> getAllCategories() throws Exception {
        LOGGER.info("Fetching all unique categories.");
        return productDao.getAllCategories();
    }

    /**
     * Retrieves all unique brands available in products.
     * @return A set of brand names.
     * @throws Exception if a database access error occurs.
     */
    public Set<String> getAllBrands() throws Exception {
        LOGGER.info("Fetching all unique brands.");
        return productDao.getAllBrands();
    }

    /**
     * Adds a new product to the database.
     * @param product The product to add.
     * @return true if successful, false otherwise.
     * @throws Exception if a database access error occurs.
     */
    public boolean addProduct(Product product) throws Exception {
        LOGGER.log(Level.INFO, "Adding new product: {0}", product.getName());
        return productDao.addProduct(product);
    }

    /**
     * Updates an existing product in the database.
     * @param product The product with updated details.
     * @return true if successful, false otherwise.
     * @throws Exception if a database access error occurs.
     */
    public boolean updateProduct(Product product) throws Exception {
        LOGGER.log(Level.INFO, "Updating product ID: {0}", product.getId());
        return productDao.updateProduct(product);
    }

    /**
     * Deletes a product from the database by its ID.
     * @param id The ID of the product to delete.
     * @return true if successful, false otherwise.
     * @throws Exception if a database access error occurs.
     */
    public boolean deleteProduct(int id) throws Exception {
        LOGGER.log(Level.INFO, "Deleting product ID: {0}", id);
        return productDao.deleteProduct(id);
    }
}