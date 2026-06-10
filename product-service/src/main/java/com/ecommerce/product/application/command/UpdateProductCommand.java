package com.ecommerce.product.application.command;

import com.ecommerce.product.domain.model.Category;

import java.math.BigDecimal;
import java.util.UUID;

public record UpdateProductCommand(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        String currency,
        Category category
) {
}
