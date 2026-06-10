package com.ecommerce.product.application.command;

import java.util.UUID;

public record StockChangeCommand(
        UUID productId,
        int quantity
) {
}
