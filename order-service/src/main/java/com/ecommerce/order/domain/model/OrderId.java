package com.ecommerce.order.domain.model;

import java.util.Objects;
import java.util.UUID;

public record OrderId(UUID value) {

    public OrderId {
        Objects.requireNonNull(value, "OrderId value must not be null");
    }

    public static OrderId newId() {
        return new OrderId(UUID.randomUUID());
    }

    public static OrderId of(String value) {
        Objects.requireNonNull(value, "OrderId string value must not be null");
        return new OrderId(UUID.fromString(value));
    }
}
