package com.epam.model;

/**
 * Represents a single line item within a placed order.
 * Unlike CartItem, this is an immutable snapshot of the product price at order time.
 */
public class OrderItem {

    private final String productId;
    private final String productName;
    private final double priceAtPurchase;
    private final int quantity;

    public OrderItem(String productId, String productName, double priceAtPurchase, int quantity) {
        this.productId = productId;
        this.productName = productName;
        this.priceAtPurchase = priceAtPurchase;
        this.quantity = quantity;
    }

    public static OrderItem fromCartItem(CartItem cartItem) {
        return new OrderItem(
                cartItem.getProduct().getId(),
                cartItem.getProduct().getName(),
                cartItem.getProduct().getPrice(),
                cartItem.getQuantity()
        );
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public double getPriceAtPurchase() {
        return priceAtPurchase;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getSubtotal() {
        return priceAtPurchase * quantity;
    }

    @Override
    public String toString() {
        return String.format("%-20s x%-3d @ $%-8.2f = $%.2f", productName, quantity, priceAtPurchase, getSubtotal());
    }
}
