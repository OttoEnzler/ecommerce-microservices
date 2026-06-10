package com.ecommerce.order.application.dto;

public record AddressDto(
        String street,
        String city,
        String state,
        String zipCode,
        String country
) {
}
