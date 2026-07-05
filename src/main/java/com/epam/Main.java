package com.epam;

import com.epam.enums.Role;
import com.epam.exception.InvalidInputException;
import com.epam.exception.UserNotFoundException;
import com.epam.menu.AdminMenu;
import com.epam.menu.CustomerMenu;
import com.epam.model.User;
import com.epam.repository.CartRepository;
import com.epam.repository.OrderRepository;
import com.epam.repository.ProductRepository;
import com.epam.repository.UserRepository;
import com.epam.service.CartService;
import com.epam.service.OrderService;
import com.epam.service.ProductService;
import com.epam.service.UserService;
import com.epam.util.InputUtil;
import com.epam.util.Session;

/**
 * Application entry point. Wires up repositories, services, and menus,
 * seeds sample data, and runs the main authentication loop.
 */
public class Main {

    public static void main(String[] args) {
        // --- Wiring: repositories ---
        ProductRepository productRepository = new ProductRepository();
        UserRepository userRepository = new UserRepository();
        CartRepository cartRepository = new CartRepository();
        OrderRepository orderRepository = new OrderRepository();

        // --- Wiring: services ---
        ProductService productService = new ProductService(productRepository);
        UserService userService = new UserService(userRepository);
        CartService cartService = new CartService(cartRepository, productService);
        OrderService orderService = new OrderService(orderRepository, cartService, productService);

        // --- Wiring: menus ---
        AdminMenu adminMenu = new AdminMenu(productService, userService, orderService);
        CustomerMenu customerMenu = new CustomerMenu(productService, cartService, orderService);

        seedData(productService, userService);

        System.out.println("=================================================");
        System.out.println("  Welcome to the EPAM Capstone E-Commerce Platform");
        System.out.println("=================================================");

        boolean exit = false;
        while (!exit) {
            System.out.println("\n1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            int choice = InputUtil.readInt("Choose an option: ");

            switch (choice) {
                case 1 -> {
                    if (login(userService)) {
                        User current = Session.getCurrentUser();
                        if (current.isAdmin()) {
                            adminMenu.show();
                        } else {
                            customerMenu.show();
                        }
                    }
                }
                case 2 -> register(userService);
                case 3 -> {
                    System.out.println("Thank you for visiting. Goodbye!");
                    exit = true;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static boolean login(UserService userService) {
        String username = InputUtil.readNonEmptyLine("Username: ");
        String password = InputUtil.readNonEmptyLine("Password: ");
        try {
            User user = userService.login(username, password);
            Session.login(user);
            System.out.println("Login successful. Welcome, " + user.getUsername() + "!");
            return true;
        } catch (UserNotFoundException | InvalidInputException e) {
            System.out.println("Login failed: " + e.getMessage());
            return false;
        }
    }

    private static void register(UserService userService) {
        String username = InputUtil.readNonEmptyLine("Choose a username: ");
        String password = InputUtil.readNonEmptyLine("Choose a password: ");
        String email = InputUtil.readValidEmail("Email: ");
        try {
            User user = userService.register(username, password, email, Role.CUSTOMER);
            System.out.println("Registration successful! You can now log in as " + user.getUsername());
        } catch (InvalidInputException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    private static void seedData(ProductService productService, UserService userService) {
        // Seed admin
        userService.register("admin", "admin123", "admin@epam.com", Role.ADMIN);
        // Seed sample customer
        userService.register("john", "john123", "john@example.com", Role.CUSTOMER);

        // Seed sample products
        productService.addProduct("Wireless Mouse", "Ergonomic 2.4GHz wireless mouse", 19.99, 50, "Electronics");
        productService.addProduct("Mechanical Keyboard", "RGB backlit mechanical keyboard", 59.99, 30, "Electronics");
        productService.addProduct("USB-C Hub", "7-in-1 USB-C hub with HDMI", 34.99, 20, "Electronics");
        productService.addProduct("Notebook", "A5 ruled notebook, 200 pages", 4.99, 100, "Stationery");
        productService.addProduct("Water Bottle", "Insulated stainless steel bottle", 14.99, 40, "Lifestyle");
    }
}
