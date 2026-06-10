package com.ecommerce.order.domain.model;

import java.util.Objects;

public record Address(String street, String city, String state, String zipCode, String country) {

    public Address {
        requireNonBlank(street, "street");
        requireNonBlank(city, "city");
        requireNonBlank(zipCode, "zipCode");
        requireNonBlank(country, "country");
        // state is optional — no validation
    }

    private static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Address " + fieldName + " must not be blank");
        }
    }
}
