package com.epam.repository;

import com.epam.model.Order;

import java.util.*;
import java.util.stream.Collectors;

/**
 * In-memory repository for Order entities.
 */
public class OrderRepository {

    private final Map<String, Order> orders = new LinkedHashMap<>();

    public Order save(Order order) {
        orders.put(order.getId(), order);
        return order;
    }

    public Optional<Order> findById(String id) {
        return Optional.ofNullable(orders.get(id));
    }

    public List<Order> findAll() {
        return new ArrayList<>(orders.values());
    }

    public List<Order> findByUserId(String userId) {
        return orders.values().stream()
                .filter(o -> o.getUserId().equals(userId))
                .collect(Collectors.toList());
    }
}
