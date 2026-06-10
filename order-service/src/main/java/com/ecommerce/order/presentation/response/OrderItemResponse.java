package com.ecommerce.order.presentation.response;

import com.ecommerce.order.application.dto.OrderItemDto;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(
        UUID id,
        UUID productId,
        String productName,
        BigDecimal unitPrice,
        String currency,
        int quantity,
        BigDecimal subtotal
) {

    public static OrderItemResponse from(OrderItemDto dto) {
        return new OrderItemResponse(
                dto.id(),
                dto.productId(),
                dto.productName(),
                dto.unitPrice(),
                dto.currency(),
                dto.quantity(),
                dto.subtotal()
        );
    }
}
