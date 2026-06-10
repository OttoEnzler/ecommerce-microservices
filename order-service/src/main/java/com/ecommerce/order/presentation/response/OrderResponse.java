package com.ecommerce.order.presentation.response;

import com.ecommerce.order.application.dto.AddressDto;
import com.ecommerce.order.application.dto.OrderDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        UUID customerId,
        List<OrderItemResponse> items,
        BigDecimal totalAmount,
        String currency,
        String status,
        AddressDto shippingAddress,
        LocalDateTime createdAt
) {

    public static OrderResponse from(OrderDto dto) {
        List<OrderItemResponse> items = dto.items().stream()
                .map(OrderItemResponse::from)
                .toList();
        return new OrderResponse(
                dto.id(),
                dto.customerId(),
                items,
                dto.totalAmount(),
                dto.currency(),
                dto.status(),
                dto.shippingAddress(),
                dto.createdAt()
        );
    }
}
