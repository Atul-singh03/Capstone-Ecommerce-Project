package com.epam.repository;

import com.epam.model.Cart;

import java.util.HashMap;
import java.util.Map;

/**
 * In-memory repository for Cart entities, keyed by userId.
 * Each user has at most one active cart.
 */
public class CartRepository {

    private final Map<String, Cart> cartsByUserId = new HashMap<>();

    public Cart findOrCreateByUserId(String userId) {
        return cartsByUserId.computeIfAbsent(userId, Cart::new);
    }

    public void save(Cart cart) {
        cartsByUserId.put(cart.getUserId(), cart);
    }

    public void clearCart(String userId) {
        Cart cart = cartsByUserId.get(userId);
        if (cart != null) {
            cart.clear();
        }
    }
}
