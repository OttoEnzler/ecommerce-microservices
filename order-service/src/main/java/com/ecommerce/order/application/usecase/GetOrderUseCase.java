package com.ecommerce.order.application.usecase;

import com.ecommerce.order.application.dto.OrderDto;
import com.ecommerce.order.domain.exception.OrderNotFoundException;
import com.ecommerce.order.domain.model.OrderId;
import com.ecommerce.order.domain.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetOrderUseCase {

    private final OrderRepository orderRepository;

    public GetOrderUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public OrderDto handle(UUID orderId) {
        OrderId id = OrderId.of(orderId.toString());
        return orderRepository.findById(id)
                .map(OrderDto::from)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }
}
