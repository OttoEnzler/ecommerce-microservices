package com.ecommerce.order.domain.event;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderCancelledEvent(UUID orderId, List<OrderLine> items, LocalDateTime cancelledAt) {
}
