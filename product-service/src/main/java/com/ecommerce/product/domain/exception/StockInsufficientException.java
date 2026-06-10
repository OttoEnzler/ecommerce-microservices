package com.ecommerce.product.domain.exception;

import com.ecommerce.product.domain.model.ProductId;

public class StockInsufficientException extends RuntimeException {

    public StockInsufficientException(ProductId productId, int requested, int available) {
        super(String.format(
                "Insufficient stock for product %s: requested %d but only %d available",
                productId.value(), requested, available));
    }
}
