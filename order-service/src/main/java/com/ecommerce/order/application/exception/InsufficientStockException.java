package com.ecommerce.order.application.exception;

import java.util.UUID;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(UUID productId, int requested) {
        super("Insufficient stock for product " + productId + ": requested " + requested);
    }
}
