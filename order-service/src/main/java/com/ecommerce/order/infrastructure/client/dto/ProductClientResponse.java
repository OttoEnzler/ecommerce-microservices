package com.ecommerce.order.infrastructure.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductClientResponse(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        String currency,
        int stock,
        String category,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
