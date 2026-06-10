package com.ecommerce.product.presentation.request;

import jakarta.validation.constraints.Min;

public record StockRequest(@Min(1) int quantity) {
}
