package com.epam.exception;

/**
 * Thrown when an operation requiring items in the cart is attempted on an empty cart
 * (e.g. checkout).
 */
public class CartEmptyException extends Exception {

    public CartEmptyException(String message) {
        super(message);
    }
}
