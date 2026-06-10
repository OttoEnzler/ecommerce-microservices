package com.ecommerce.order.application.usecase;

import com.ecommerce.order.application.dto.OrderDto;
import com.ecommerce.order.application.port.OrderEventPublisher;
import com.ecommerce.order.application.port.ProductCatalogPort;
import com.ecommerce.order.domain.event.OrderPlacedEvent;
import com.ecommerce.order.domain.exception.OrderNotFoundException;
import com.ecommerce.order.domain.model.Order;
import com.ecommerce.order.domain.model.OrderId;
import com.ecommerce.order.domain.model.OrderItem;
import com.ecommerce.order.domain.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ConfirmOrderUseCase {

    private final OrderRepository orderRepository;
    private final ProductCatalogPort productCatalogPort;
    private final OrderEventPublisher orderEventPublisher;

    public ConfirmOrderUseCase(OrderRepository orderRepository,
                               ProductCatalogPort productCatalogPort,
                               OrderEventPublisher orderEventPublisher) {
        this.orderRepository = orderRepository;
        this.productCatalogPort = productCatalogPort;
        this.orderEventPublisher = orderEventPublisher;
    }

    @Transactional
    public OrderDto handle(UUID orderId) {
        OrderId id = OrderId.of(orderId.toString());
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        List<OrderItem> reserved = new ArrayList<>();
        try {
            for (OrderItem item : order.getItems()) {
                productCatalogPort.reserveStock(item.getProductId(), item.getQuantity());
                reserved.add(item);
            }
        } catch (Exception ex) {
            // Compensate: release all successfully reserved items
            for (OrderItem item : reserved) {
                productCatalogPort.releaseStock(item.getProductId(), item.getQuantity());
            }
            throw ex;
        }

        order.confirm();
        Order saved = orderRepository.save(order);

        OrderPlacedEvent event = new OrderPlacedEvent(
                saved.getId().value(),
                saved.getCustomerId().value(),
                saved.toOrderLines(),
                LocalDateTime.now()
        );
        orderEventPublisher.publishOrderPlaced(event);

        return OrderDto.from(saved);
    }
}
