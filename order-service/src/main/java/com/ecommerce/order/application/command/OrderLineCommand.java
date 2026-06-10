package com.ecommerce.order.application.command;

import java.util.UUID;

public record OrderLineCommand(
        UUID productId,
        int quantity
) {
}
