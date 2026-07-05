package com.epam.util;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Generates simple, human-readable, sequential IDs prefixed by entity type.
 * Thread-safe via AtomicInteger counters.
 */
public final class IdGenerator {

    private static final AtomicInteger userCounter = new AtomicInteger(1);
    private static final AtomicInteger productCounter = new AtomicInteger(1);
    private static final AtomicInteger orderCounter = new AtomicInteger(1);

    private IdGenerator() {
        // utility class
    }

    public static String nextUserId() {
        return "U" + String.format("%03d", userCounter.getAndIncrement());
    }

    public static String nextProductId() {
        return "P" + String.format("%03d", productCounter.getAndIncrement());
    }

    public static String nextOrderId() {
        return "O" + String.format("%03d", orderCounter.getAndIncrement());
    }
}
