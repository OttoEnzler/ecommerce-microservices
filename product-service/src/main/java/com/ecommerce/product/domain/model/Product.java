package com.ecommerce.product.domain.model;

import com.ecommerce.product.domain.exception.StockInsufficientException;

import java.time.LocalDateTime;

public class Product {

    private ProductId id;
    private String name;
    private String description;
    private Money price;
    private Stock stock;
    private Category category;
    private ProductStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Product() {
    }

    /**
     * Static factory — creates a new Product from scratch.
     */
    public static Product create(String name,
                                 String description,
                                 Money price,
                                 Stock stock,
                                 Category category) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name must not be blank");
        }
        Product p = new Product();
        p.id = ProductId.newId();
        p.name = name;
        p.description = description;
        p.price = price;
        p.stock = stock;
        p.category = category;
        LocalDateTime now = LocalDateTime.now();
        p.createdAt = now;
        p.updatedAt = now;
        p.status = stock.isZero() ? ProductStatus.OUT_OF_STOCK : ProductStatus.ACTIVE;
        return p;
    }

    /**
     * Static factory — reconstitutes a Product from persisted data.
     */
    public static Product reconstitute(ProductId id,
                                       String name,
                                       String description,
                                       Money price,
                                       Stock stock,
                                       Category category,
                                       ProductStatus status,
                                       LocalDateTime createdAt,
                                       LocalDateTime updatedAt) {
        Product p = new Product();
        p.id = id;
        p.name = name;
        p.description = description;
        p.price = price;
        p.stock = stock;
        p.category = category;
        p.status = status;
        p.createdAt = createdAt;
        p.updatedAt = updatedAt;
        return p;
    }

    /**
     * Reserves (temporarily holds) qty units. Throws if insufficient stock.
     */
    public void reserve(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (qty > stock.quantity()) {
            throw new StockInsufficientException(id, qty, stock.quantity());
        }
        stock = stock.decrease(qty);
        recomputeStatus();
        updatedAt = LocalDateTime.now();
    }

    /**
     * Releases qty units back (e.g., order cancellation).
     */
    public void release(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        stock = stock.increase(qty);
        recomputeStatus();
        updatedAt = LocalDateTime.now();
    }

    /**
     * Final stock decrement on order confirmation.
     */
    public void decrementStock(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (qty > stock.quantity()) {
            throw new StockInsufficientException(id, qty, stock.quantity());
        }
        stock = stock.decrease(qty);
        recomputeStatus();
        updatedAt = LocalDateTime.now();
    }

    public void updatePrice(Money newPrice) {
        this.price = newPrice;
        updatedAt = LocalDateTime.now();
    }

    public void deactivate() {
        this.status = ProductStatus.INACTIVE;
        updatedAt = LocalDateTime.now();
    }

    public void update(String name, String description, Category category) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name must not be blank");
        }
        this.name = name;
        this.description = description;
        this.category = category;
        updatedAt = LocalDateTime.now();
    }

    private void recomputeStatus() {
        if (status == ProductStatus.INACTIVE) {
            return;
        }
        status = stock.isZero() ? ProductStatus.OUT_OF_STOCK : ProductStatus.ACTIVE;
    }

    // --- Getters ---

    public ProductId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Money getPrice() {
        return price;
    }

    public Stock getStock() {
        return stock;
    }

    public Category getCategory() {
        return category;
    }

    public ProductStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
