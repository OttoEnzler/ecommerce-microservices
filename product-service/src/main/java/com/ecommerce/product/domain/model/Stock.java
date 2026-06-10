package com.ecommerce.product.domain.model;

public record Stock(int quantity) {

    public Stock {
        if (quantity < 0) {
            throw new IllegalArgumentException("Stock quantity must not be negative, got: " + quantity);
        }
    }

    public Stock decrease(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Decrease amount must not be negative, got: " + n);
        }
        if (n > quantity) {
            throw new IllegalArgumentException(
                    "Cannot decrease stock by " + n + ", only " + quantity + " available");
        }
        return new Stock(quantity - n);
    }

    public Stock increase(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Increase amount must not be negative, got: " + n);
        }
        return new Stock(quantity + n);
    }

    public boolean isZero() {
        return quantity == 0;
    }
}
