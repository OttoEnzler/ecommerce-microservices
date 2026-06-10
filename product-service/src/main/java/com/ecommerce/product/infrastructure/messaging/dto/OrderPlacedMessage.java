package com.ecommerce.product.infrastructure.messaging.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderPlacedMessage(
        UUID orderId,
        UUID customerId,
        List<OrderLine> items,
        LocalDateTime placedAt
) {
}
