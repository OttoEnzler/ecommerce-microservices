package com.ecommerce.order.domain.event;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderPlacedEvent(UUID orderId, UUID customerId, List<OrderLine> items, LocalDateTime placedAt) {
}
