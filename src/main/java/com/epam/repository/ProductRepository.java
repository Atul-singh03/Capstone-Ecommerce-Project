package com.epam.repository;

import com.epam.model.Product;

import java.util.*;
import java.util.stream.Collectors;

/**
 * In-memory repository for Product entities.
 */
public class ProductRepository {

    private final Map<String, Product> products = new LinkedHashMap<>();

    public Product save(Product product) {
        products.put(product.getId(), product);
        return product;
    }

    public Optional<Product> findById(String id) {
        return Optional.ofNullable(products.get(id));
    }

    public List<Product> findAll() {
        return new ArrayList<>(products.values());
    }

    public List<Product> findByCategory(String category) {
        return products.values().stream()
                .filter(p -> p.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    public List<Product> findByNameContaining(String keyword) {
        String lower = keyword.toLowerCase();
        return products.values().stream()
                .filter(p -> p.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public boolean deleteById(String id) {
        return products.remove(id) != null;
    }

    public boolean existsById(String id) {
        return products.containsKey(id);
    }
}
