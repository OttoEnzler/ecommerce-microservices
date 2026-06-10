package com.ecommerce.product.domain.event;

import java.time.LocalDateTime;
import java.util.UUID;

public record StockUpdatedEvent(UUID productId, int newStock, LocalDateTime updatedAt) {
}
