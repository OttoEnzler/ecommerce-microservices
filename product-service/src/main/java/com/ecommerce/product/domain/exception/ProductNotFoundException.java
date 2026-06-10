package com.ecommerce.product.domain.exception;

import com.ecommerce.product.domain.model.ProductId;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(ProductId id) {
        super("Product not found with id: " + id.value());
    }
}
