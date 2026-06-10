package com.ecommerce.order.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class OrderItemTest {

    private static final UUID PRODUCT_ID = UUID.randomUUID();
    private static final Money UNIT_PRICE = new Money(new BigDecimal("10.00"), "USD");

    @Test
    void subtotal_is_unit_price_times_quantity() {
        OrderItem item = new OrderItem(UUID.randomUUID(), PRODUCT_ID, "Widget", UNIT_PRICE, 3);
        assertThat(item.subtotal().amount()).isEqualByComparingTo(new BigDecimal("30.00"));
    }

    @Test
    void blank_product_name_is_rejected() {
        assertThatThrownBy(() -> new OrderItem(UUID.randomUUID(), PRODUCT_ID, "  ", UNIT_PRICE, 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void null_product_name_is_rejected() {
        assertThatThrownBy(() -> new OrderItem(UUID.randomUUID(), PRODUCT_ID, null, UNIT_PRICE, 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void zero_quantity_is_rejected() {
        assertThatThrownBy(() -> new OrderItem(UUID.randomUUID(), PRODUCT_ID, "Widget", UNIT_PRICE, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void negative_quantity_is_rejected() {
        assertThatThrownBy(() -> new OrderItem(UUID.randomUUID(), PRODUCT_ID, "Widget", UNIT_PRICE, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void withAddedQuantity_returns_new_item_with_merged_quantity() {
        OrderItem item = new OrderItem(UUID.randomUUID(), PRODUCT_ID, "Widget", UNIT_PRICE, 2);
        OrderItem merged = item.withAddedQuantity(3);
        assertThat(merged.getQuantity()).isEqualTo(5);
        assertThat(merged.subtotal().amount()).isEqualByComparingTo(new BigDecimal("50.00"));
    }
}
