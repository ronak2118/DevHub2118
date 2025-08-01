package com.devHub.service;

import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.devHub.model.CartItem;
import com.devHub.model.Product;

public class CartService {
    private static final Logger LOGGER = Logger.getLogger(CartService.class.getName());
    private static final String CART_SESSION_KEY = "shoppingCart";

    /**
     * Retrieves the shopping cart from the session. If no cart exists, a new one is created.
     *
     * @param session The current HTTP session.
     * @return The list of CartItem objects representing the shopping cart.
     */
    @SuppressWarnings("unchecked") // Suppress warning for type casting from session
    public List<CartItem> getCartItems(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute(CART_SESSION_KEY, cart);
            LOGGER.info("New shopping cart created in session.");
        } else {
            LOGGER.log(Level.FINE, "Retrieved {0} items from session cart.", cart.size());
        }
        return cart;
    }

    /**
     * Adds a product to the cart or increments its quantity if it already exists.
     *
     * @param session The current HTTP session.
     * @param product The product to add.
     */
    public void addItemToCart(HttpSession session, Product product) {
        List<CartItem> cart = getCartItems(session);
        Optional<CartItem> existingItem = cart.stream()
                .filter(item -> item.getProduct().getId() == product.getId())
                .findFirst();

        if (existingItem.isPresent()) {
            existingItem.get().setQuantity(existingItem.get().getQuantity() + 1);
            LOGGER.log(Level.INFO, "Incremented quantity for product ID {0} in cart.", product.getId());
        } else {
            cart.add(new CartItem(product, 1));
            LOGGER.log(Level.INFO, "Added new product ID {0} to cart.", product.getId());
        }
        updateSessionCart(session, cart);
    }

    /**
     * Updates the quantity of a specific product in the cart.
     * If quantity is 0 or less, the item is removed.
     *
     * @param session The current HTTP session.
     * @param product The product whose quantity is to be updated.
     * @param newQuantity The new quantity for the product.
     */
    public void updateItemQuantity(HttpSession session, Product product, int newQuantity) {
        List<CartItem> cart = getCartItems(session);
        Optional<CartItem> existingItem = cart.stream()
                .filter(item -> item.getProduct().getId() == product.getId())
                .findFirst();

        if (existingItem.isPresent()) {
            if (newQuantity <= 0) {
                cart.remove(existingItem.get());
                LOGGER.log(Level.INFO, "Removed product ID {0} from cart due to zero or negative quantity.", product.getId());
            } else {
                existingItem.get().setQuantity(newQuantity);
                LOGGER.log(Level.INFO, "Updated quantity for product ID {0} to {1}.", new Object[]{product.getId(), newQuantity});
            }
            updateSessionCart(session, cart);
        } else {
            LOGGER.log(Level.WARNING, "Attempted to update quantity for non-existent product ID {0} in cart.", product.getId());
        }
    }

    /**
     * Removes a product entirely from the cart.
     *
     * @param session The current HTTP session.
     * @param productId The ID of the product to remove.
     */
    public void removeItemFromCart(HttpSession session, int productId) {
        List<CartItem> cart = getCartItems(session);
        boolean removed = cart.removeIf(item -> item.getProduct().getId() == productId);
        if (removed) {
            LOGGER.log(Level.INFO, "Product ID {0} removed from cart.", productId);
            updateSessionCart(session, cart);
        } else {
            LOGGER.log(Level.WARNING, "Attempted to remove non-existent product ID {0} from cart.", productId);
        }
    }

    /**
     * Clears all items from the shopping cart.
     *
     * @param session The current HTTP session.
     */
    public void clearCart(HttpSession session) {
        List<CartItem> cart = new ArrayList<>();
        updateSessionCart(session, cart);
        LOGGER.info("Shopping cart cleared.");
    }

    /**
     * Calculates the total number of items (sum of quantities) in the cart.
     * @param session The current HTTP session.
     * @return The total item count.
     */
    public int getCartItemCount(HttpSession session) {
        return getCartItems(session).stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    /**
     * Calculates the total monetary value of all items in the cart.
     *
     * @param cartItems The list of cart items.
     * @return The total BigDecimal amount.
     */
    public BigDecimal calculateCartTotal(List<CartItem> cartItems) {
        return cartItems.stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Helper method to ensure the updated cart list is set back into the session.
     * @param session The current HTTP session.
     * @param cart The updated cart list.
     */
    private void updateSessionCart(HttpSession session, List<CartItem> cart) {
        session.setAttribute(CART_SESSION_KEY, cart);
        LOGGER.log(Level.FINE, "Session cart updated. Current items: {0}", cart.size());
    }
}