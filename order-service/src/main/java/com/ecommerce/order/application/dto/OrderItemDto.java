package com.ecommerce.order.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemDto(
        UUID id,
        UUID productId,
        String productName,
        BigDecimal unitPrice,
        String currency,
        int quantity,
        BigDecimal subtotal
) {
}
