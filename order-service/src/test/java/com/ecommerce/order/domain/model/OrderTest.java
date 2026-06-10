package com.ecommerce.order.domain.model;

import com.ecommerce.order.domain.exception.InvalidOrderStatusTransitionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class OrderTest {

    private CustomerId customerId;
    private Address shippingAddress;
    private Money unitPrice;

    @BeforeEach
    void setUp() {
        customerId = CustomerId.of(UUID.randomUUID());
        shippingAddress = new Address("123 Main St", "Springfield", "IL", "62701", "US");
        unitPrice = new Money(new BigDecimal("10.00"), "USD");
    }

    private Order createPendingOrder() {
        return Order.create(customerId, shippingAddress, "USD");
    }

    // --- addItem ---

    @Test
    void addItem_adds_item_and_recalculates_total() {
        Order order = createPendingOrder();
        order.addItem(UUID.randomUUID(), "Widget", unitPrice, 2);
        assertThat(order.getItems()).hasSize(1);
        assertThat(order.getTotalAmount().amount()).isEqualByComparingTo(new BigDecimal("20.00"));
    }

    @Test
    void addItem_merges_duplicate_productId_quantities() {
        Order order = createPendingOrder();
        UUID productId = UUID.randomUUID();
        order.addItem(productId, "Widget", unitPrice, 2);
        order.addItem(productId, "Widget", unitPrice, 3);
        assertThat(order.getItems()).hasSize(1);
        assertThat(order.getItems().get(0).getQuantity()).isEqualTo(5);
        assertThat(order.getTotalAmount().amount()).isEqualByComparingTo(new BigDecimal("50.00"));
    }

    @Test
    void addItem_after_confirm_throws_InvalidOrderStatusTransitionException() {
        Order order = createPendingOrder();
        order.addItem(UUID.randomUUID(), "Widget", unitPrice, 1);
        order.confirm();
        assertThatThrownBy(() -> order.addItem(UUID.randomUUID(), "Gadget", unitPrice, 1))
                .isInstanceOf(InvalidOrderStatusTransitionException.class);
    }

    // --- calculateTotal ---

    @Test
    void calculateTotal_sums_all_item_subtotals() {
        Order order = createPendingOrder();
        order.addItem(UUID.randomUUID(), "Widget", new Money(new BigDecimal("5.00"), "USD"), 2);
        order.addItem(UUID.randomUUID(), "Gadget", new Money(new BigDecimal("3.00"), "USD"), 4);
        assertThat(order.getTotalAmount().amount()).isEqualByComparingTo(new BigDecimal("22.00"));
    }

    @Test
    void total_is_zero_when_no_items() {
        Order order = createPendingOrder();
        assertThat(order.getTotalAmount().amount()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    // --- confirm ---

    @Test
    void confirm_from_pending_sets_status_confirmed() {
        Order order = createPendingOrder();
        order.addItem(UUID.randomUUID(), "Widget", unitPrice, 1);
        order.confirm();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
    }

    @Test
    void confirm_twice_throws_InvalidOrderStatusTransitionException() {
        Order order = createPendingOrder();
        order.addItem(UUID.randomUUID(), "Widget", unitPrice, 1);
        order.confirm();
        assertThatThrownBy(order::confirm)
                .isInstanceOf(InvalidOrderStatusTransitionException.class);
    }

    @Test
    void confirm_with_no_items_throws_IllegalStateException() {
        Order order = createPendingOrder();
        assertThatThrownBy(order::confirm)
                .isInstanceOf(IllegalStateException.class);
    }

    // --- cancel ---

    @Test
    void cancel_from_pending_sets_status_cancelled() {
        Order order = createPendingOrder();
        order.cancel();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void cancel_from_confirmed_sets_status_cancelled() {
        Order order = createPendingOrder();
        order.addItem(UUID.randomUUID(), "Widget", unitPrice, 1);
        order.confirm();
        order.cancel();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void cancel_from_shipped_throws_InvalidOrderStatusTransitionException() {
        Order order = createPendingOrder();
        order.addItem(UUID.randomUUID(), "Widget", unitPrice, 1);
        order.confirm();
        order.ship();
        assertThatThrownBy(order::cancel)
                .isInstanceOf(InvalidOrderStatusTransitionException.class);
    }

    // --- ship ---

    @Test
    void ship_from_confirmed_sets_status_shipped() {
        Order order = createPendingOrder();
        order.addItem(UUID.randomUUID(), "Widget", unitPrice, 1);
        order.confirm();
        order.ship();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.SHIPPED);
    }

    @Test
    void ship_from_pending_throws_InvalidOrderStatusTransitionException() {
        Order order = createPendingOrder();
        assertThatThrownBy(order::ship)
                .isInstanceOf(InvalidOrderStatusTransitionException.class);
    }

    // --- deliver ---

    @Test
    void deliver_from_shipped_sets_status_delivered() {
        Order order = createPendingOrder();
        order.addItem(UUID.randomUUID(), "Widget", unitPrice, 1);
        order.confirm();
        order.ship();
        order.deliver();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.DELIVERED);
    }

    @Test
    void deliver_from_confirmed_throws_InvalidOrderStatusTransitionException() {
        Order order = createPendingOrder();
        order.addItem(UUID.randomUUID(), "Widget", unitPrice, 1);
        order.confirm();
        assertThatThrownBy(order::deliver)
                .isInstanceOf(InvalidOrderStatusTransitionException.class);
    }

    // --- getItems returns unmodifiable copy ---

    @Test
    void getItems_returns_unmodifiable_list() {
        Order order = createPendingOrder();
        order.addItem(UUID.randomUUID(), "Widget", unitPrice, 1);
        assertThatThrownBy(() -> order.getItems().add(
                new OrderItem(UUID.randomUUID(), UUID.randomUUID(), "Gadget", unitPrice, 1)))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
