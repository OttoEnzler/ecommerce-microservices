package com.ecommerce.order.domain.event;

import java.util.UUID;

public record OrderLine(UUID productId, int quantity) {
}
