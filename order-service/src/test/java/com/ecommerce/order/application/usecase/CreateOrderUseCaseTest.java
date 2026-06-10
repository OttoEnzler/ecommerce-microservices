package com.ecommerce.order.application.usecase;

import com.ecommerce.order.application.command.CreateOrderCommand;
import com.ecommerce.order.application.command.OrderLineCommand;
import com.ecommerce.order.application.dto.AddressDto;
import com.ecommerce.order.application.dto.OrderDto;
import com.ecommerce.order.application.dto.ProductSnapshot;
import com.ecommerce.order.application.port.ProductCatalogPort;
import com.ecommerce.order.domain.model.Order;
import com.ecommerce.order.domain.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateOrderUseCaseTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductCatalogPort productCatalogPort;

    private CreateOrderUseCase createOrderUseCase;

    private final UUID PRODUCT_A = UUID.randomUUID();
    private final UUID PRODUCT_B = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        createOrderUseCase = new CreateOrderUseCase(orderRepository, productCatalogPort);
    }

    @Test
    void handle_happyPath_createsOrderWithSnapshotedItemsAndCorrectTotal() {
        // given
        ProductSnapshot snapA = new ProductSnapshot(PRODUCT_A, "Widget A", new BigDecimal("10.00"), "USD", 100);
        ProductSnapshot snapB = new ProductSnapshot(PRODUCT_B, "Widget B", new BigDecimal("25.00"), "USD", 50);

        when(productCatalogPort.getProduct(PRODUCT_A)).thenReturn(snapA);
        when(productCatalogPort.getProduct(PRODUCT_B)).thenReturn(snapB);

        ArgumentCaptor<Order> savedOrderCaptor = ArgumentCaptor.forClass(Order.class);
        when(orderRepository.save(savedOrderCaptor.capture())).thenAnswer(inv -> inv.getArgument(0));

        AddressDto address = new AddressDto("123 Main St", "Springfield", "IL", "62701", "US");
        CreateOrderCommand cmd = new CreateOrderCommand(
                UUID.randomUUID(),
                address,
                "USD",
                List.of(
                        new OrderLineCommand(PRODUCT_A, 2),
                        new OrderLineCommand(PRODUCT_B, 1)
                )
        );

        // when
        OrderDto result = createOrderUseCase.handle(cmd);

        // then
        assertThat(result).isNotNull();
        assertThat(result.items()).hasSize(2);

        // verify item names come from snapshot
        assertThat(result.items()).anyMatch(i -> i.productName().equals("Widget A") && i.quantity() == 2);
        assertThat(result.items()).anyMatch(i -> i.productName().equals("Widget B") && i.quantity() == 1);

        // total = 2 * 10.00 + 1 * 25.00 = 45.00
        assertThat(result.totalAmount()).isEqualByComparingTo(new BigDecimal("45.00"));
        assertThat(result.currency()).isEqualTo("USD");
        assertThat(result.status()).isEqualTo("PENDING");
    }
}
