package com.ecommerce.order.application.usecase;

import com.ecommerce.order.application.port.OrderEventPublisher;
import com.ecommerce.order.application.port.ProductCatalogPort;
import com.ecommerce.order.domain.event.OrderPlacedEvent;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfirmOrderUseCaseTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductCatalogPort productCatalogPort;

    @Mock
    private OrderEventPublisher orderEventPublisher;

    private ConfirmOrderUseCase confirmOrderUseCase;

    private final UUID PRODUCT_A = UUID.randomUUID();
    private final UUID PRODUCT_B = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        confirmOrderUseCase = new ConfirmOrderUseCase(orderRepository, productCatalogPort, orderEventPublisher);
    }

    private Order buildPendingOrderWithTwoItems() {
        Address address = new Address("123 Main St", "Springfield", "IL", "62701", "US");
        Order order = Order.create(CustomerId.of(UUID.randomUUID()), address, "USD");
        order.addItem(PRODUCT_A, "Widget A", new Money(java.math.BigDecimal.valueOf(10), "USD"), 2);
        order.addItem(PRODUCT_B, "Widget B", new Money(java.math.BigDecimal.valueOf(25), "USD"), 1);
        return order;
    }

    @Test
    void handle_happyPath_reservesBothItemsConfirmsAndPublishes() {
        // given
        Order order = buildPendingOrderWithTwoItems();
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        ArgumentCaptor<Order> savedCaptor = ArgumentCaptor.forClass(Order.class);
        when(orderRepository.save(savedCaptor.capture())).thenAnswer(inv -> inv.getArgument(0));

        // when
        confirmOrderUseCase.handle(order.getId().value());

        // then
        verify(productCatalogPort).reserveStock(PRODUCT_A, 2);
        verify(productCatalogPort).reserveStock(PRODUCT_B, 1);

        Order savedOrder = savedCaptor.getValue();
        assertThat(savedOrder.getStatus()).isEqualTo(OrderStatus.CONFIRMED);

        ArgumentCaptor<OrderPlacedEvent> eventCaptor = ArgumentCaptor.forClass(OrderPlacedEvent.class);
        verify(orderEventPublisher).publishOrderPlaced(eventCaptor.capture());
        assertThat(eventCaptor.getValue().orderId()).isEqualTo(order.getId().value());
    }

    @Test
    void handle_secondReserveFails_compensatesFirstAndDoesNotSaveOrPublish() {
        // given
        Order order = buildPendingOrderWithTwoItems();
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));

        // first reserve succeeds, second throws
        doNothing().when(productCatalogPort).reserveStock(PRODUCT_A, 2);
        doThrow(new RuntimeException("out of stock")).when(productCatalogPort).reserveStock(PRODUCT_B, 1);

        // when / then
        assertThatThrownBy(() -> confirmOrderUseCase.handle(order.getId().value()))
                .isInstanceOf(RuntimeException.class);

        // compensation: release the first item that was reserved
        verify(productCatalogPort).releaseStock(PRODUCT_A, 2);

        // order NOT saved as confirmed
        verify(orderRepository, never()).save(any());

        // event NOT published
        verify(orderEventPublisher, never()).publishOrderPlaced(any());
    }
}
