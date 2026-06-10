package com.ecommerce.product.infrastructure.messaging.dto;

import java.util.UUID;

public record OrderLine(UUID productId, int quantity) {
}
