package com.epam.service;

import com.epam.exception.InvalidInputException;
import com.epam.exception.ProductNotFoundException;
import com.epam.model.Cart;
import com.epam.model.Product;
import com.epam.repository.CartRepository;
import com.epam.util.InputUtil;

/**
 * Business logic for managing a customer's shopping cart.
 */
public class CartService {

    private final CartRepository cartRepository;
    private final ProductService productService;

    public CartService(CartRepository cartRepository, ProductService productService) {
        this.cartRepository = cartRepository;
        this.productService = productService;
    }

    public Cart getCart(String userId) {
        return cartRepository.findOrCreateByUserId(userId);
    }

    public void addToCart(String userId, String productId, int quantity) throws ProductNotFoundException {
        InputUtil.validateQuantity(quantity);
        Product product = productService.getById(productId);
        if (product.getStockQuantity() < quantity) {
            throw new InvalidInputException(
                    "Insufficient stock for " + product.getName() + ". Available: " + product.getStockQuantity());
        }
        Cart cart = getCart(userId);
        cart.addItem(product, quantity);
    }

    public void removeFromCart(String userId, String productId) {
        Cart cart = getCart(userId);
        cart.removeItem(productId);
    }

    public void updateQuantity(String userId, String productId, int newQuantity) {
        InputUtil.validateQuantity(newQuantity);
        Cart cart = getCart(userId);
        cart.updateQuantity(productId, newQuantity);
    }

    public void clearCart(String userId) {
        cartRepository.clearCart(userId);
    }

    public double getCartTotal(String userId) {
        return getCart(userId).getTotal();
    }
}
