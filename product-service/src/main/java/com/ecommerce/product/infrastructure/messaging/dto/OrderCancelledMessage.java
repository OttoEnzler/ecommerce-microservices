package com.ecommerce.product.infrastructure.messaging.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderCancelledMessage(
        UUID orderId,
        List<OrderLine> items,
        LocalDateTime cancelledAt
) {
}
