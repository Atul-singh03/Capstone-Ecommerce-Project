package com.epam.menu;

import com.epam.exception.CartEmptyException;
import com.epam.exception.InvalidInputException;
import com.epam.exception.ProductNotFoundException;
import com.epam.model.*;
import com.epam.service.CartService;
import com.epam.service.OrderService;
import com.epam.service.ProductService;
import com.epam.util.InputUtil;
import com.epam.util.Session;

import java.util.List;

/**
 * Console menu driving the customer-facing workflow: browse products, manage cart, checkout, view orders.
 */
public class CustomerMenu {

    private final ProductService productService;
    private final CartService cartService;
    private final OrderService orderService;

    public CustomerMenu(ProductService productService, CartService cartService, OrderService orderService) {
        this.productService = productService;
        this.cartService = cartService;
        this.orderService = orderService;
    }

    public void show() {
        boolean running = true;
        while (running) {
            User user = Session.getCurrentUser();
            System.out.println("\n===== CUSTOMER MENU (" + user.getUsername() + ") =====");
            System.out.println("1. Browse Products");
            System.out.println("2. Search Products by Name");
            System.out.println("3. View Cart");
            System.out.println("4. Add Product to Cart");
            System.out.println("5. Remove Item from Cart");
            System.out.println("6. Update Item Quantity");
            System.out.println("7. Checkout");
            System.out.println("8. View Order History");
            System.out.println("9. Logout");

            int choice = InputUtil.readInt("Choose an option: ");
            try {
                switch (choice) {
                    case 1 -> browseProducts();
                    case 2 -> searchProducts();
                    case 3 -> viewCart();
                    case 4 -> addToCart();
                    case 5 -> removeFromCart();
                    case 6 -> updateQuantity();
                    case 7 -> checkout();
                    case 8 -> viewOrderHistory();
                    case 9 -> {
                        Session.logout();
                        System.out.println("Logged out successfully.");
                        running = false;
                    }
                    default -> System.out.println("Invalid option. Please try again.");
                }
            } catch (ProductNotFoundException | CartEmptyException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private void browseProducts() {
        List<Product> products = productService.getAvailableProducts();
        if (products.isEmpty()) {
            System.out.println("No products currently available.");
            return;
        }
        products.forEach(System.out::println);
    }

    private void searchProducts() {
        String keyword = InputUtil.readNonEmptyLine("Enter product name keyword: ");
        List<Product> results = productService.searchByName(keyword);
        if (results.isEmpty()) {
            System.out.println("No products matched your search.");
        } else {
            results.forEach(System.out::println);
        }
    }

    private void viewCart() {
        Cart cart = cartService.getCart(Session.getCurrentUser().getId());
        if (cart.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }
        cart.getItems().forEach(System.out::println);
        System.out.printf("Total: $%.2f%n", cart.getTotal());
    }

    private void addToCart() throws ProductNotFoundException {
        String productId = InputUtil.readNonEmptyLine("Enter Product ID: ");
        int quantity = InputUtil.readPositiveInt("Enter quantity: ");
        cartService.addToCart(Session.getCurrentUser().getId(), productId, quantity);
        System.out.println("Product added to cart.");
    }

    private void removeFromCart() {
        String productId = InputUtil.readNonEmptyLine("Enter Product ID to remove: ");
        cartService.removeFromCart(Session.getCurrentUser().getId(), productId);
        System.out.println("Item removed from cart.");
    }

    private void updateQuantity() {
        String productId = InputUtil.readNonEmptyLine("Enter Product ID: ");
        int quantity = InputUtil.readPositiveInt("Enter new quantity: ");
        cartService.updateQuantity(Session.getCurrentUser().getId(), productId, quantity);
        System.out.println("Quantity updated.");
    }

    private void checkout() throws CartEmptyException, ProductNotFoundException {
        Order order = orderService.checkout(Session.getCurrentUser().getId());
        System.out.println("Order placed successfully!");
        System.out.println(order);
        order.getItems().forEach(System.out::println);
    }

    private void viewOrderHistory() {
        List<Order> orders = orderService.getOrderHistory(Session.getCurrentUser().getId());
        if (orders.isEmpty()) {
            System.out.println("You have not placed any orders yet.");
            return;
        }
        orders.forEach(order -> {
            System.out.println(order);
            order.getItems().forEach(item -> System.out.println("   " + item));
        });
    }
}
