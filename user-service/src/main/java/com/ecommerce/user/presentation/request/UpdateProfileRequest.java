package com.ecommerce.user.presentation.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateProfileRequest(
        @NotBlank String fullName
) {
}
