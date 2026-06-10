package com.ecommerce.order.infrastructure.persistence;

import com.ecommerce.order.domain.model.*;
import com.ecommerce.order.infrastructure.persistence.mapper.OrderPersistenceMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({OrderRepositoryAdapter.class, OrderPersistenceMapper.class})
class OrderRepositoryAdapterTest {

    @Autowired
    private OrderRepositoryAdapter orderRepositoryAdapter;

    private static final String CURRENCY = "USD";

    private Order buildOrderWithTwoItems(UUID customerId) {
        Address address = new Address("123 Main St", "Springfield", "IL", "62701", "US");
        Order order = Order.create(CustomerId.of(customerId), address, CURRENCY);
        order.addItem(UUID.randomUUID(), "Widget A", new Money(new BigDecimal("10.00"), CURRENCY), 2);
        order.addItem(UUID.randomUUID(), "Widget B", new Money(new BigDecimal("25.00"), CURRENCY), 1);
        return order;
    }

    @Test
    void saveAndFindById_returnsDomainOrderWithCorrectItemsAndTotal() {
        UUID customerId = UUID.randomUUID();
        Order order = buildOrderWithTwoItems(customerId);

        Order saved = orderRepositoryAdapter.save(order);

        Optional<Order> found = orderRepositoryAdapter.findById(saved.getId());

        assertThat(found).isPresent();
        Order loaded = found.get();

        assertThat(loaded.getId()).isEqualTo(saved.getId());
        assertThat(loaded.getCustomerId().value()).isEqualTo(customerId);
        assertThat(loaded.getItems()).hasSize(2);

        // total = 2 * 10.00 + 1 * 25.00 = 45.00
        assertThat(loaded.getTotalAmount().amount()).isEqualByComparingTo(new BigDecimal("45.00"));
        assertThat(loaded.getTotalAmount().currency()).isEqualTo(CURRENCY);
        assertThat(loaded.getStatus()).isEqualTo(OrderStatus.PENDING);
    }

    @Test
    void findByCustomerId_returnsPageContainingSavedOrder() {
        UUID customerId = UUID.randomUUID();
        Order order = buildOrderWithTwoItems(customerId);
        orderRepositoryAdapter.save(order);

        Page<Order> page = orderRepositoryAdapter.findByCustomerId(
                CustomerId.of(customerId), PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(1);
        Order loaded = page.getContent().get(0);
        assertThat(loaded.getCustomerId().value()).isEqualTo(customerId);
        assertThat(loaded.getItems()).hasSize(2);
    }
}
