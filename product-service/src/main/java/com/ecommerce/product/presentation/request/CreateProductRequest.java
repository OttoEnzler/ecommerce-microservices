package com.ecommerce.product.presentation.request;

import com.ecommerce.product.domain.model.Category;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateProductRequest(
        @NotBlank String name,
        String description,
        @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal price,
        @NotBlank String currency,
        @Min(0) int stock,
        @NotNull Category category
) {
}
