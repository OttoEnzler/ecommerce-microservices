package com.ecommerce.order.application.command;

import com.ecommerce.order.application.dto.AddressDto;

import java.util.List;
import java.util.UUID;

public record CreateOrderCommand(
        UUID customerId,
        AddressDto shippingAddress,
        String currency,
        List<OrderLineCommand> items
) {
}
