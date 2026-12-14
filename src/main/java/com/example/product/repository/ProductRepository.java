package com.example.product.repository;

import java.util.List;
import java.util.Optional;
import com.example.product.Product;
/**
 * TODO: Implement an in-memory repository containing at least seven products.
 * Include several categories and both available and unavailable products.
 *
 * After completing product.proto, import the generated Product message and
 * implement the methods below.
 */



public class ProductRepository {
    private final List<Product> products = List.of(
            createProduct(101, "Laptop", "Portable computer", 999.99, true, "Electronics", 4.5f),
            createProduct(102, "Headphones", "Wireless headphones", 79.99, true, "Electronics", 4.2f),
            createProduct(103, "Java Book", "Java programming guide", 35.00, true, "Books", 4.8f),
            createProduct(104, "Novel", "Science fiction novel", 15.00, false, "Books", 4.0f),
            createProduct(105, "Desk Lamp", "LED desk lamp", 29.99, true, "Home", 4.3f),
            createProduct(106, "Coffee Mug", "Ceramic mug", 9.99, false, "Home", 4.1f),
            createProduct(150, "Backpack", "Laptop backpack", 49.99, true, "Accessories", 4.6f)

    );
    // TODO: Store products in an appropriate collection.
    private Product createProduct(
            int id,
            String name,
            String description,
            double price,
            boolean available,
            String category,
            float rating) {

        return Product.newBuilder()
                .setProductId(id)
                .setName(name)
                .setDescription(description)
                .setPrice(price)
                .setAvailable(available)
                .setCategory(category)
                .setRating(rating)
                .build();
    }

    public Optional<com.example.product.Product> findById(int productId) {
        // TODO: Find and return a product by its ID.
        return products.stream()
                .filter(p -> p.getProductId() == productId)
                .findFirst();
    }

    public List<com.example.product.Product> findAll() {
        // TODO: Return all products.
        return products;
    }

    public List<com.example.product.Product> findAvailable() {
        return products.stream()
                .filter(p -> p.getAvailable())
                .toList();
    }
}
