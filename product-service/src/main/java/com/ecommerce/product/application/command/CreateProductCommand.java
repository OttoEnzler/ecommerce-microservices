package com.ecommerce.product.application.command;

import com.ecommerce.product.domain.model.Category;

import java.math.BigDecimal;

public record CreateProductCommand(
        String name,
        String description,
        BigDecimal price,
        String currency,
        int stock,
        Category category
) {
}
