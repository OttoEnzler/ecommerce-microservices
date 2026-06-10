package com.ecommerce.order.application.dto;

import com.ecommerce.order.domain.model.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public record OrderDto(
        UUID id,
        UUID customerId,
        List<OrderItemDto> items,
        BigDecimal totalAmount,
        String currency,
        String status,
        AddressDto shippingAddress,
        LocalDateTime createdAt
) {

    public static OrderDto from(Order order) {
        List<OrderItemDto> itemDtos = order.getItems().stream()
                .map(item -> new OrderItemDto(
                        item.getId(),
                        item.getProductId(),
                        item.getProductName(),
                        item.getUnitPrice().amount(),
                        item.getUnitPrice().currency(),
                        item.getQuantity(),
                        item.subtotal().amount()
                ))
                .collect(Collectors.toList());

        AddressDto addressDto = new AddressDto(
                order.getShippingAddress().street(),
                order.getShippingAddress().city(),
                order.getShippingAddress().state(),
                order.getShippingAddress().zipCode(),
                order.getShippingAddress().country()
        );

        return new OrderDto(
                order.getId().value(),
                order.getCustomerId().value(),
                itemDtos,
                order.getTotalAmount().amount(),
                order.getTotalAmount().currency(),
                order.getStatus().name(),
                addressDto,
                order.getCreatedAt()
        );
    }
}
