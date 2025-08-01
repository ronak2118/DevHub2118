package com.devHub.controller;

import com.devHub.model.CartItem;
import com.devHub.model.Product;
import com.devHub.service.CartService;
import com.devHub.service.ProductService;
import com.google.gson.Gson;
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

@WebServlet("/cart")
public class cartController extends HttpServlet {
    private static final long serialVersionUID = 1L;
	private static final Logger LOGGER = Logger.getLogger(cartController.class.getName());
    private CartService cartService;
    private ProductService productService;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        super.init();
        cartService = new CartService();
        productService = new ProductService();
        gson = new Gson();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LOGGER.info("CartServlet: Handling GET request (display cart page).");
        HttpSession session = request.getSession(true);
        try {
            List<CartItem> cartItems = cartService.getCartItems(session);
            BigDecimal cartTotal = cartService.calculateCartTotal(cartItems);

            request.setAttribute("cartItems", cartItems);
            request.setAttribute("cartTotal", cartTotal);
            request.getRequestDispatcher("/page/cart.jsp").forward(request, response);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving cart items: " + e.getMessage(), e);
            request.setAttribute("errorMessage", "Failed to load your cart. Please try again.");
            request.getRequestDispatcher("/page/cart.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        HttpSession session = request.getSession(true); // Get or create session
        LOGGER.log(Level.INFO, "CartServlet: Handling POST request with action: {0}", action);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        String jsonResponse;

        try {
            switch (action) {
                case "add":
                    int productIdToAdd = Integer.parseInt(request.getParameter("productId"));
                    Product productToAdd = productService.getProductById(productIdToAdd);
                    if (productToAdd != null) {
                        cartService.addItemToCart(session, productToAdd);
                        jsonResponse = gson.toJson(new CartResponse("success", "Product added to cart.", cartService.getCartItemCount(session), cartService.calculateCartTotal(cartService.getCartItems(session))));
                        LOGGER.log(Level.INFO, "Product ID {0} added to cart.", productIdToAdd);
                    } else {
                        jsonResponse = gson.toJson(new CartResponse("error", "Product not found.", 0, BigDecimal.ZERO));
                        LOGGER.log(Level.WARNING, "Attempted to add non-existent product ID: {0}", productIdToAdd);
                    }
                    break;
                case "updateQuantity":
                    int productIdToUpdate = Integer.parseInt(request.getParameter("productId"));
                    int newQuantity = Integer.parseInt(request.getParameter("quantity"));
                    Product productToUpdate = productService.getProductById(productIdToUpdate);
                    if (productToUpdate != null && newQuantity >= 0) {
                        if (newQuantity == 0) {
                             cartService.removeItemFromCart(session, productIdToUpdate);
                        } else {
                            cartService.updateItemQuantity(session, productToUpdate, newQuantity);
                        }
                        jsonResponse = gson.toJson(new CartResponse("success", "Cart updated.", cartService.getCartItemCount(session), cartService.calculateCartTotal(cartService.getCartItems(session))));
                        LOGGER.log(Level.INFO, "Product ID {0} quantity updated to {1}.", new Object[]{productIdToUpdate, newQuantity});
                    } else {
                        jsonResponse = gson.toJson(new CartResponse("error", "Invalid product or quantity.", 0, BigDecimal.ZERO));
                        LOGGER.log(Level.WARNING, "Invalid update quantity request for product ID {0} with quantity {1}.", new Object[]{productIdToUpdate, newQuantity});
                    }
                    break;
                case "delete":
                    int productIdToDelete = Integer.parseInt(request.getParameter("productId"));
                    cartService.removeItemFromCart(session, productIdToDelete);
                    jsonResponse = gson.toJson(new CartResponse("success", "Product removed from cart.", cartService.getCartItemCount(session), cartService.calculateCartTotal(cartService.getCartItems(session))));
                    LOGGER.log(Level.INFO, "Product ID {0} removed from cart.", productIdToDelete);
                    break;
                case "clear":
                    cartService.clearCart(session);
                    jsonResponse = gson.toJson(new CartResponse("success", "Cart cleared.", 0, BigDecimal.ZERO));
                    LOGGER.info("Cart cleared successfully.");
                    break;
                default:
                    jsonResponse = gson.toJson(new CartResponse("error", "Invalid cart action.", 0, BigDecimal.ZERO));
                    LOGGER.warning("Invalid cart action: " + action);
                    break;
            }
        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Invalid product ID or quantity format: " + e.getMessage(), e);
            jsonResponse = gson.toJson(new CartResponse("error", "Invalid product ID or quantity format.", 0, BigDecimal.ZERO));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error processing cart action '" + action + "': " + e.getMessage(), e);
            jsonResponse = gson.toJson(new CartResponse("error", "An unexpected error occurred. " + e.getMessage(), 0, BigDecimal.ZERO));
        }
        response.getWriter().write(jsonResponse);
    }

 // Helper class for JSON response
    @SuppressWarnings("unused") // Suppresses warnings about unused fields/methods for this class
    private static class CartResponse {
        String status;
        String message;
        int itemCount;
        BigDecimal cartTotal;

        public CartResponse(String status, String message, int itemCount, BigDecimal cartTotal) {
            this.status = status;
            this.message = message;
            this.itemCount = itemCount;
            this.cartTotal = cartTotal;
        }

        public String getStatus() {
            return status;
        }

        public String getMessage() {
            return message;
        }

        public int getItemCount() {
            return itemCount;
        }

        public BigDecimal getCartTotal() {
            return cartTotal;
        }
    }
}