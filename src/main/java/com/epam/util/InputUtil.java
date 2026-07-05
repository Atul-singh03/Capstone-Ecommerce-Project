package com.epam.util;

import com.epam.exception.InvalidInputException;

import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * Centralised helper for reading and validating console input.
 * Keeps validation/parsing concerns out of menu and service classes.
 */
public final class InputUtil {

    private static final Scanner scanner = new Scanner(System.in);

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private InputUtil() {
        // utility class
    }

    public static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public static String readNonEmptyLine(String prompt) {
        String value;
        do {
            value = readLine(prompt);
            if (value.isEmpty()) {
                System.out.println("Input cannot be empty. Please try again.");
            }
        } while (value.isEmpty());
        return value;
    }

    public static int readInt(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid integer.");
            }
        }
    }

    public static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Value must be greater than zero.");
        }
    }

    public static double readDouble(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid decimal value.");
            }
        }
    }

    public static double readNonNegativeDouble(String prompt) {
        while (true) {
            double value = readDouble(prompt);
            if (value >= 0) {
                return value;
            }
            System.out.println("Value cannot be negative.");
        }
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    public static String readValidEmail(String prompt) {
        while (true) {
            String email = readLine(prompt);
            if (isValidEmail(email)) {
                return email;
            }
            System.out.println("Invalid email format. Example: user@example.com");
        }
    }

    public static void validatePrice(double price) {
        if (price < 0) {
            throw new InvalidInputException("Price cannot be negative.");
        }
    }

    public static void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new InvalidInputException("Quantity must be greater than zero.");
        }
    }

    public static void validateNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(fieldName + " cannot be blank.");
        }
    }
}
