package com.ecommerce.order.domain.model;

import java.util.Objects;
import java.util.UUID;

public record CustomerId(UUID value) {

    public CustomerId {
        Objects.requireNonNull(value, "CustomerId value must not be null");
    }

    public static CustomerId of(UUID value) {
        return new CustomerId(value);
    }

    public static CustomerId of(String value) {
        Objects.requireNonNull(value, "CustomerId string value must not be null");
        return new CustomerId(UUID.fromString(value));
    }
}
