package com.ecommerce.product.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

class MoneyTest {

    @Test
    void rejectsNullAmount() {
        assertThatThrownBy(() -> new Money(null, "USD"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsZeroAmount() {
        assertThatThrownBy(() -> new Money(BigDecimal.ZERO, "USD"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNegativeAmount() {
        assertThatThrownBy(() -> new Money(new BigDecimal("-1.00"), "USD"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNullCurrency() {
        assertThatThrownBy(() -> new Money(BigDecimal.ONE, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsBlankCurrency() {
        assertThatThrownBy(() -> new Money(BigDecimal.ONE, "  "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void multiplyScalesAmount() {
        Money price = new Money(new BigDecimal("10.00"), "USD");
        Money result = price.multiply(3);
        assertThat(result.amount()).isEqualByComparingTo(new BigDecimal("30.00"));
        assertThat(result.currency()).isEqualTo("USD");
    }

    @Test
    void addSameCurrencyWorks() {
        Money a = new Money(new BigDecimal("5.00"), "USD");
        Money b = new Money(new BigDecimal("3.00"), "USD");
        Money result = a.add(b);
        assertThat(result.amount()).isEqualByComparingTo(new BigDecimal("8.00"));
    }

    @Test
    void addDifferentCurrencyThrows() {
        Money usd = new Money(new BigDecimal("5.00"), "USD");
        Money eur = new Money(new BigDecimal("3.00"), "EUR");
        assertThatThrownBy(() -> usd.add(eur))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void multiplyByZeroThrowsIllegalArgument() {
        Money price = new Money(new BigDecimal("10.00"), "USD");
        assertThatThrownBy(() -> price.multiply(0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void multiplyByNegativeThrowsIllegalArgument() {
        Money price = new Money(new BigDecimal("10.00"), "USD");
        assertThatThrownBy(() -> price.multiply(-2))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
