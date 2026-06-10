package com.ecommerce.product.presentation.response;

import java.util.UUID;

public record StockResponse(UUID productId, int availableStock) {
}
