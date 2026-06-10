package com.ecommerce.order.application.usecase;

import com.ecommerce.order.application.dto.OrderDto;
import com.ecommerce.order.domain.model.CustomerId;
import com.ecommerce.order.domain.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ListOrdersUseCase {

    private final OrderRepository orderRepository;

    public ListOrdersUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public Page<OrderDto> handle(UUID customerId, Pageable pageable) {
        return orderRepository.findByCustomerId(CustomerId.of(customerId), pageable)
                .map(OrderDto::from);
    }
}
