package com.ecommerce.order.domain.exception;

import com.ecommerce.order.domain.model.OrderStatus;

public class InvalidOrderStatusTransitionException extends RuntimeException {

    public InvalidOrderStatusTransitionException(OrderStatus from, OrderStatus to) {
        super("Invalid order status transition from " + from + " to " + to);
    }
}
