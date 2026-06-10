package com.ecommerce.order.domain.repository;

import com.ecommerce.order.domain.model.CustomerId;
import com.ecommerce.order.domain.model.Order;
import com.ecommerce.order.domain.model.OrderId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(OrderId id);

    Page<Order> findByCustomerId(CustomerId customerId, Pageable pageable);
}
