package com.ecommerce.order.application.usecase;

import com.ecommerce.order.application.port.OrderEventPublisher;
import com.ecommerce.order.domain.event.OrderCancelledEvent;
import com.ecommerce.order.domain.model.Address;
import com.ecommerce.order.domain.model.CustomerId;
import com.ecommerce.order.domain.model.Money;
import com.ecommerce.order.domain.model.Order;
import com.ecommerce.order.domain.model.OrderStatus;
import com.ecommerce.order.domain.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CancelOrderUseCaseTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderEventPublisher orderEventPublisher;

    private CancelOrderUseCase cancelOrderUseCase;

    @BeforeEach
    void setUp() {
        cancelOrderUseCase = new CancelOrderUseCase(orderRepository, orderEventPublisher);
    }

    private Order buildPendingOrder() {
        Address address = new Address("123 Main St", "Springfield", "IL", "62701", "US");
        Order order = Order.create(CustomerId.of(UUID.randomUUID()), address, "USD");
        order.addItem(UUID.randomUUID(), "Widget", new Money(java.math.BigDecimal.TEN, "USD"), 1);
        return order;
    }

    @Test
    void handle_confirmedOrder_cancelsAndPublishesEvent() {
        // given
        Order order = buildPendingOrder();
        // Manually confirm the order using its own method
        order.confirm();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);

        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // when
        cancelOrderUseCase.handle(order.getId().value());

        // then
        ArgumentCaptor<OrderCancelledEvent> captor = ArgumentCaptor.forClass(OrderCancelledEvent.class);
        verify(orderEventPublisher).publishOrderCancelled(captor.capture());
        assertThat(captor.getValue().orderId()).isEqualTo(order.getId().value());
    }

    @Test
    void handle_pendingOrder_cancelsWithoutPublishingEvent() {
        // given
        Order order = buildPendingOrder();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);

        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // when
        cancelOrderUseCase.handle(order.getId().value());

        // then: no event published for pending orders (no stock was reserved)
        verify(orderEventPublisher, never()).publishOrderCancelled(any());
    }
}
