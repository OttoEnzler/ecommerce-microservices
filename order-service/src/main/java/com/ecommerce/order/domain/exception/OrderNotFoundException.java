package com.ecommerce.order.domain.exception;

import com.ecommerce.order.domain.model.OrderId;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(OrderId id) {
        super("Order not found: " + id.value());
    }
}
