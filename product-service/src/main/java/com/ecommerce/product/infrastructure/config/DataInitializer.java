package com.ecommerce.product.infrastructure.config;

import com.ecommerce.product.domain.model.*;
import com.ecommerce.product.domain.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Profile({"dev", "seed"})
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final ProductRepository productRepository;

    public DataInitializer(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        Page<Product> existing = productRepository.findAll(null, null, Pageable.ofSize(1));
        if (!existing.isEmpty()) {
            log.info("DataInitializer: data already present, skipping seeding.");
            return;
        }

        log.info("DataInitializer: seeding 10 products...");

        save("Laptop Pro 15", "High-performance laptop", "1299.99", "USD", 50, Category.ELECTRONICS);
        save("Wireless Mouse", "Ergonomic wireless mouse", "29.99", "USD", 200, Category.ELECTRONICS);
        save("Mechanical Keyboard", "RGB mechanical keyboard", "89.99", "USD", 150, Category.ELECTRONICS);
        save("Noise-Cancelling Headphones", "Over-ear headphones", "199.99", "USD", 75, Category.ELECTRONICS);
        save("Men's Running Shoes", "Lightweight running shoes", "79.99", "USD", 120, Category.CLOTHING);
        save("Winter Jacket", "Waterproof winter jacket", "149.99", "USD", 60, Category.CLOTHING);
        save("Organic Coffee Beans", "Single-origin arabica beans 500g", "14.99", "USD", 300, Category.FOOD);
        save("Dark Chocolate Bar", "70% cocoa dark chocolate", "4.99", "USD", 500, Category.FOOD);
        save("Yoga Mat", "Non-slip eco-friendly yoga mat", "39.99", "USD", 80, Category.OTHER);
        save("Out-of-stock Smartwatch", "Premium smartwatch — currently unavailable", "299.99", "USD", 0, Category.ELECTRONICS);

        log.info("DataInitializer: seeding complete.");
    }

    private void save(String name, String description, String price, String currency,
                      int stockQty, Category category) {
        Product product = Product.create(
                name,
                description,
                new Money(new BigDecimal(price), currency),
                new Stock(stockQty),
                category
        );
        productRepository.save(product);
        log.debug("  Seeded product: {} (stock={})", name, stockQty);
    }
}
