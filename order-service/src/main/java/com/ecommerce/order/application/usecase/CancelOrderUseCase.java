package com.ecommerce.order.application.usecase;

import com.ecommerce.order.application.dto.OrderDto;
import com.ecommerce.order.application.port.OrderEventPublisher;
import com.ecommerce.order.domain.event.OrderCancelledEvent;
import com.ecommerce.order.domain.exception.OrderNotFoundException;
import com.ecommerce.order.domain.model.Order;
import com.ecommerce.order.domain.model.OrderId;
import com.ecommerce.order.domain.model.OrderStatus;
import com.ecommerce.order.domain.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class CancelOrderUseCase {

    private final OrderRepository orderRepository;
    private final OrderEventPublisher orderEventPublisher;

    public CancelOrderUseCase(OrderRepository orderRepository,
                               OrderEventPublisher orderEventPublisher) {
        this.orderRepository = orderRepository;
        this.orderEventPublisher = orderEventPublisher;
    }

    @Transactional
    public OrderDto handle(UUID orderId) {
        OrderId id = OrderId.of(orderId.toString());
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        boolean wasConfirmed = order.getStatus() == OrderStatus.CONFIRMED;

        order.cancel();
        Order saved = orderRepository.save(order);

        if (wasConfirmed) {
            OrderCancelledEvent event = new OrderCancelledEvent(
                    saved.getId().value(),
                    saved.toOrderLines(),
                    LocalDateTime.now()
            );
            orderEventPublisher.publishOrderCancelled(event);
        }

        return OrderDto.from(saved);
    }
}
