package com.ecommerce.order.domain.model;

import java.util.UUID;

public class OrderItem {

    private final UUID id;
    private final UUID productId;
    private final String productName;
    private final Money unitPrice;
    private final int quantity;

    public OrderItem(UUID id, UUID productId, String productName, Money unitPrice, int quantity) {
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("OrderItem productName must not be blank");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("OrderItem quantity must be greater than zero");
        }
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public Money subtotal() {
        return unitPrice.multiply(quantity);
    }

    public OrderItem withAddedQuantity(int extra) {
        return new OrderItem(this.id, this.productId, this.productName, this.unitPrice, this.quantity + extra);
    }

    public UUID getId() {
        return id;
    }

    public UUID getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public Money getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }
}
