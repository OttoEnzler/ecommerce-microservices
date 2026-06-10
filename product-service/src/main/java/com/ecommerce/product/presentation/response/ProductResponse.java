package com.ecommerce.product.presentation.response;

import com.ecommerce.product.application.dto.ProductDto;
import com.ecommerce.product.domain.model.Category;
import com.ecommerce.product.domain.model.ProductStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        String currency,
        int stock,
        Category category,
        ProductStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ProductResponse from(ProductDto dto) {
        return new ProductResponse(
                dto.id(),
                dto.name(),
                dto.description(),
                dto.price(),
                dto.currency(),
                dto.stock(),
                dto.category(),
                dto.status(),
                dto.createdAt(),
                dto.updatedAt()
        );
    }
}
