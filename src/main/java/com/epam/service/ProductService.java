package com.epam.service;

import com.epam.exception.ProductNotFoundException;
import com.epam.model.Product;
import com.epam.repository.ProductRepository;
import com.epam.util.IdGenerator;
import com.epam.util.InputUtil;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic for managing products.
 */
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product addProduct(String name, String description, double price, int stockQuantity, String category) {
        InputUtil.validateNotBlank(name, "Product name");
        InputUtil.validatePrice(price);
        if (stockQuantity < 0) {
            throw new com.epam.exception.InvalidInputException("Stock quantity cannot be negative.");
        }
        String id = IdGenerator.nextProductId();
        Product product = new Product(id, name, description, price, stockQuantity, category);
        return productRepository.save(product);
    }

    public Product getById(String id) throws ProductNotFoundException {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> getAvailableProducts() {
        return productRepository.findAll().stream()
                .filter(Product::isInStock)
                .collect(Collectors.toList());
    }

    public List<Product> searchByName(String keyword) {
        return productRepository.findByNameContaining(keyword);
    }

    public List<Product> getByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    public List<Product> getSortedByPrice(boolean ascending) {
        Comparator<Product> comparator = Comparator.comparingDouble(Product::getPrice);
        if (!ascending) {
            comparator = comparator.reversed();
        }
        return productRepository.findAll().stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    public Product updateProduct(String id, String name, String description, double price, int stock, String category)
            throws ProductNotFoundException {
        Product product = getById(id);
        InputUtil.validateNotBlank(name, "Product name");
        InputUtil.validatePrice(price);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStockQuantity(stock);
        product.setCategory(category);
        return productRepository.save(product);
    }

    public void deleteProduct(String id) throws ProductNotFoundException {
        if (!productRepository.deleteById(id)) {
            throw new ProductNotFoundException("Cannot delete. Product not found with id: " + id);
        }
    }

    public double getTotalInventoryValue() {
        return productRepository.findAll().stream()
                .mapToDouble(p -> p.getPrice() * p.getStockQuantity())
                .sum();
    }
}
