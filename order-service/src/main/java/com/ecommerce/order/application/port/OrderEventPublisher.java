package com.ecommerce.order.application.port;

import com.ecommerce.order.domain.event.OrderCancelledEvent;
import com.ecommerce.order.domain.event.OrderPlacedEvent;

public interface OrderEventPublisher {

    void publishOrderPlaced(OrderPlacedEvent event);

    void publishOrderCancelled(OrderCancelledEvent event);
}
