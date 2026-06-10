package com.ecommerce.order.infrastructure.persistence;

import com.ecommerce.order.domain.model.CustomerId;
import com.ecommerce.order.domain.model.Order;
import com.ecommerce.order.domain.model.OrderId;
import com.ecommerce.order.domain.repository.OrderRepository;
import com.ecommerce.order.infrastructure.persistence.entity.OrderEntity;
import com.ecommerce.order.infrastructure.persistence.mapper.OrderPersistenceMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class OrderRepositoryAdapter implements OrderRepository {

    private final SpringDataOrderRepository springDataOrderRepository;
    private final OrderPersistenceMapper mapper;

    public OrderRepositoryAdapter(SpringDataOrderRepository springDataOrderRepository,
                                   OrderPersistenceMapper mapper) {
        this.springDataOrderRepository = springDataOrderRepository;
        this.mapper = mapper;
    }

    @Override
    public Order save(Order order) {
        OrderEntity entity = mapper.toEntity(order);
        OrderEntity saved = springDataOrderRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Order> findById(OrderId id) {
        return springDataOrderRepository.findById(id.value())
                .map(mapper::toDomain);
    }

    @Override
    public Page<Order> findByCustomerId(CustomerId customerId, Pageable pageable) {
        return springDataOrderRepository.findByCustomerId(customerId.value(), pageable)
                .map(mapper::toDomain);
    }
}
