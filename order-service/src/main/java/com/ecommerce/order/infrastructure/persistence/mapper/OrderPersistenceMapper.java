package com.ecommerce.order.infrastructure.persistence.mapper;

import com.ecommerce.order.domain.model.*;
import com.ecommerce.order.infrastructure.persistence.entity.OrderEntity;
import com.ecommerce.order.infrastructure.persistence.entity.OrderItemEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderPersistenceMapper {

    public OrderEntity toEntity(Order order) {
        OrderEntity entity = OrderEntity.builder()
                .id(order.getId().value())
                .customerId(order.getCustomerId().value())
                .totalAmount(order.getTotalAmount().amount())
                .currency(order.getTotalAmount().currency())
                .status(order.getStatus())
                .street(order.getShippingAddress().street())
                .city(order.getShippingAddress().city())
                .state(order.getShippingAddress().state())
                .zipCode(order.getShippingAddress().zipCode())
                .country(order.getShippingAddress().country())
                .createdAt(order.getCreatedAt())
                .build();

        for (OrderItem item : order.getItems()) {
            OrderItemEntity itemEntity = OrderItemEntity.builder()
                    .id(item.getId())
                    .productId(item.getProductId())
                    .productName(item.getProductName())
                    .unitPrice(item.getUnitPrice().amount())
                    .currency(item.getUnitPrice().currency())
                    .quantity(item.getQuantity())
                    .build();
            entity.addItem(itemEntity);
        }

        return entity;
    }

    public Order toDomain(OrderEntity entity) {
        List<OrderItem> items = entity.getItems().stream()
                .map(itemEntity -> new OrderItem(
                        itemEntity.getId(),
                        itemEntity.getProductId(),
                        itemEntity.getProductName(),
                        new Money(itemEntity.getUnitPrice(), itemEntity.getCurrency()),
                        itemEntity.getQuantity()
                ))
                .toList();

        Money totalAmount = new Money(entity.getTotalAmount(), entity.getCurrency());

        Address address = new Address(
                entity.getStreet(),
                entity.getCity(),
                entity.getState(),
                entity.getZipCode(),
                entity.getCountry()
        );

        return Order.reconstitute(
                new OrderId(entity.getId()),
                new CustomerId(entity.getCustomerId()),
                items,
                totalAmount,
                entity.getStatus(),
                address,
                entity.getCreatedAt()
        );
    }
}
