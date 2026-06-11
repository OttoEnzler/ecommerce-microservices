package com.ecommerce.user.presentation.request;

import jakarta.validation.constraints.NotBlank;

public record AddressRequest(
        @NotBlank String street,
        @NotBlank String city,
        String state,
        @NotBlank String zipCode,
        @NotBlank String country
) {
}
