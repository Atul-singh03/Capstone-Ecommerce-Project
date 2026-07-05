package com.epam.service;

import com.epam.exception.CartEmptyException;
import com.epam.exception.InvalidInputException;
import com.epam.exception.ProductNotFoundException;
import com.epam.model.*;
import com.epam.repository.OrderRepository;
import com.epam.util.IdGenerator;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Business logic for converting a cart into an order (checkout) and tracking order history.
 */
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository, CartService cartService, ProductService productService) {
        this.orderRepository = orderRepository;
        this.cartService = cartService;
        this.productService = productService;
    }

    public Order checkout(String userId) throws CartEmptyException, ProductNotFoundException {
        Cart cart = cartService.getCart(userId);
        if (cart.isEmpty()) {
            throw new CartEmptyException("Cannot checkout. Your cart is empty.");
        }

        // Validate stock availability for every item before committing any change.
        for (CartItem item : cart.getItems()) {
            Product product = productService.getById(item.getProduct().getId());
            if (product.getStockQuantity() < item.getQuantity()) {
                throw new InvalidInputException(
                        "Insufficient stock for " + product.getName() + ". Available: " + product.getStockQuantity());
            }
        }

        List<OrderItem> orderItems = cart.getItems().stream()
                .map(OrderItem::fromCartItem)
                .collect(Collectors.toList());

        double total = cart.getTotal();
        String orderId = IdGenerator.nextOrderId();
        Order order = new Order(orderId, userId, orderItems, total);

        // Deduct stock now that the order is confirmed.
        for (CartItem item : cart.getItems()) {
            item.getProduct().reduceStock(item.getQuantity());
        }

        orderRepository.save(order);
        cartService.clearCart(userId);
        return order;
    }

    public List<Order> getOrderHistory(String userId) {
        return orderRepository.findByUserId(userId);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<Order> getOrderById(String orderId) {
        return orderRepository.findById(orderId);
    }

    public void updateOrderStatus(String orderId, Order.Status status) {
        orderRepository.findById(orderId)
                .ifPresentOrElse(
                        order -> order.setStatus(status),
                        () -> { throw new InvalidInputException("Order not found with id: " + orderId); }
                );
    }

    public double getTotalRevenue() {
        return orderRepository.findAll().stream()
                .filter(o -> o.getStatus() != Order.Status.CANCELLED)
                .mapToDouble(Order::getTotalAmount)
                .sum();
    }
}
