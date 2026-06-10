package com.ecommerce.user.domain.model;

public record Address(String street, String city, String state, String zipCode, String country) {

    public Address {
        if (street == null || street.isBlank()) {
            throw new IllegalArgumentException("Address street must not be blank");
        }
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("Address city must not be blank");
        }
        if (zipCode == null || zipCode.isBlank()) {
            throw new IllegalArgumentException("Address zipCode must not be blank");
        }
        if (country == null || country.isBlank()) {
            throw new IllegalArgumentException("Address country must not be blank");
        }
        // state is optional — no validation
    }
}
