package com.ecommerce.order.application.usecase;

import com.ecommerce.order.application.dto.OrderDto;
import com.ecommerce.order.domain.exception.OrderNotFoundException;
import com.ecommerce.order.domain.model.Order;
import com.ecommerce.order.domain.model.OrderId;
import com.ecommerce.order.domain.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DeliverOrderUseCase {

    private final OrderRepository orderRepository;

    public DeliverOrderUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderDto handle(UUID orderId) {
        OrderId id = OrderId.of(orderId.toString());
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        order.deliver();
        Order saved = orderRepository.save(order);
        return OrderDto.from(saved);
    }
}
