package com.ecommerce.order.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

class MoneyTest {

    @Test
    void zero_amount_is_allowed() {
        Money m = Money.zero("USD");
        assertThat(m.amount()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(m.currency()).isEqualTo("USD");
    }

    @Test
    void negative_amount_is_rejected() {
        assertThatThrownBy(() -> new Money(new BigDecimal("-0.01"), "USD"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void null_amount_is_rejected() {
        assertThatThrownBy(() -> new Money(null, "USD"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void blank_currency_is_rejected() {
        assertThatThrownBy(() -> new Money(BigDecimal.ONE, "  "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void null_currency_is_rejected() {
        assertThatThrownBy(() -> new Money(BigDecimal.ONE, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void add_same_currency_returns_sum() {
        Money a = new Money(new BigDecimal("10.00"), "USD");
        Money b = new Money(new BigDecimal("5.50"), "USD");
        Money result = a.add(b);
        assertThat(result.amount()).isEqualByComparingTo(new BigDecimal("15.50"));
        assertThat(result.currency()).isEqualTo("USD");
    }

    @Test
    void add_different_currency_throws() {
        Money usd = new Money(BigDecimal.ONE, "USD");
        Money eur = new Money(BigDecimal.ONE, "EUR");
        assertThatThrownBy(() -> usd.add(eur))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void multiply_scales_amount() {
        Money m = new Money(new BigDecimal("3.00"), "USD");
        Money result = m.multiply(4);
        assertThat(result.amount()).isEqualByComparingTo(new BigDecimal("12.00"));
    }
}
