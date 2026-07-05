package com.epam.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Represents a placed order, derived from a customer's cart at checkout time.
 */
public class Order {

    public enum Status {
        PLACED, SHIPPED, DELIVERED, CANCELLED
    }

    private final String id;
    private final String userId;
    private final List<OrderItem> items;
    private final double totalAmount;
    private final LocalDateTime orderDate;
    private Status status;

    public Order(String id, String userId, List<OrderItem> items, double totalAmount) {
        this.id = id;
        this.userId = userId;
        this.items = items;
        this.totalAmount = totalAmount;
        this.orderDate = LocalDateTime.now();
        this.status = Status.PLACED;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format("Order [%s] | User: %s | Total: $%.2f | Status: %s | Date: %s",
                id, userId, totalAmount, status, orderDate.format(formatter));
    }
}
