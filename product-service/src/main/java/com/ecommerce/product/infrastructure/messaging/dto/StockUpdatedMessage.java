package com.ecommerce.product.infrastructure.messaging.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record StockUpdatedMessage(
        UUID productId,
        int newStock,
        LocalDateTime updatedAt
) {
}
