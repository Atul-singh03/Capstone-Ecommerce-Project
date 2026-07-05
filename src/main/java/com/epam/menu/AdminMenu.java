package com.epam.menu;

import com.epam.exception.InvalidInputException;
import com.epam.exception.ProductNotFoundException;
import com.epam.model.Order;
import com.epam.model.Product;
import com.epam.model.User;
import com.epam.service.OrderService;
import com.epam.service.ProductService;
import com.epam.service.UserService;
import com.epam.util.InputUtil;
import com.epam.util.Session;

import java.util.List;

/**
 * Console menu driving the admin-facing workflow: manage products, view users, manage orders.
 */
public class AdminMenu {

    private final ProductService productService;
    private final UserService userService;
    private final OrderService orderService;

    public AdminMenu(ProductService productService, UserService userService, OrderService orderService) {
        this.productService = productService;
        this.userService = userService;
        this.orderService = orderService;
    }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n===== ADMIN MENU (" + Session.getCurrentUser().getUsername() + ") =====");
            System.out.println("1. View All Products");
            System.out.println("2. Add Product");
            System.out.println("3. Update Product");
            System.out.println("4. Delete Product");
            System.out.println("5. View Products Sorted by Price");
            System.out.println("6. View All Customers");
            System.out.println("7. View All Orders");
            System.out.println("8. Update Order Status");
            System.out.println("9. View Sales Report");
            System.out.println("10. Logout");

            int choice = InputUtil.readInt("Choose an option: ");
            try {
                switch (choice) {
                    case 1 -> viewAllProducts();
                    case 2 -> addProduct();
                    case 3 -> updateProduct();
                    case 4 -> deleteProduct();
                    case 5 -> viewSortedByPrice();
                    case 6 -> viewAllCustomers();
                    case 7 -> viewAllOrders();
                    case 8 -> updateOrderStatus();
                    case 9 -> viewSalesReport();
                    case 10 -> {
                        Session.logout();
                        System.out.println("Logged out successfully.");
                        running = false;
                    }
                    default -> System.out.println("Invalid option. Please try again.");
                }
            } catch (ProductNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private void viewAllProducts() {
        List<Product> products = productService.getAllProducts();
        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        products.forEach(System.out::println);
    }

    private void addProduct() {
        String name = InputUtil.readNonEmptyLine("Product name: ");
        String description = InputUtil.readLine("Description: ");
        double price = InputUtil.readNonNegativeDouble("Price: ");
        int stock = InputUtil.readInt("Stock quantity: ");
        String category = InputUtil.readNonEmptyLine("Category: ");
        Product product = productService.addProduct(name, description, price, stock, category);
        System.out.println("Product added: " + product);
    }

    private void updateProduct() throws ProductNotFoundException {
        String id = InputUtil.readNonEmptyLine("Enter Product ID to update: ");
        String name = InputUtil.readNonEmptyLine("New name: ");
        String description = InputUtil.readLine("New description: ");
        double price = InputUtil.readNonNegativeDouble("New price: ");
        int stock = InputUtil.readInt("New stock quantity: ");
        String category = InputUtil.readNonEmptyLine("New category: ");
        Product product = productService.updateProduct(id, name, description, price, stock, category);
        System.out.println("Product updated: " + product);
    }

    private void deleteProduct() throws ProductNotFoundException {
        String id = InputUtil.readNonEmptyLine("Enter Product ID to delete: ");
        productService.deleteProduct(id);
        System.out.println("Product deleted successfully.");
    }

    private void viewSortedByPrice() {
        String order = InputUtil.readLine("Sort order (asc/desc): ");
        boolean ascending = !order.equalsIgnoreCase("desc");
        productService.getSortedByPrice(ascending).forEach(System.out::println);
    }

    private void viewAllCustomers() {
        List<User> customers = userService.getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers registered yet.");
            return;
        }
        customers.forEach(System.out::println);
    }

    private void viewAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("No orders placed yet.");
            return;
        }
        orders.forEach(System.out::println);
    }

    private void updateOrderStatus() {
        String orderId = InputUtil.readNonEmptyLine("Enter Order ID: ");
        System.out.println("Statuses: PLACED, SHIPPED, DELIVERED, CANCELLED");
        String statusInput = InputUtil.readNonEmptyLine("Enter new status: ");
        try {
            Order.Status status = Order.Status.valueOf(statusInput.toUpperCase());
            orderService.updateOrderStatus(orderId, status);
            System.out.println("Order status updated.");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid status value.");
        }
    }

    private void viewSalesReport() {
        System.out.printf("Total Revenue: $%.2f%n", orderService.getTotalRevenue());
        System.out.printf("Total Inventory Value: $%.2f%n", productService.getTotalInventoryValue());
        System.out.println("Total Orders Placed: " + orderService.getAllOrders().size());
        System.out.println("Total Registered Customers: " + userService.getAllCustomers().size());
    }
}
