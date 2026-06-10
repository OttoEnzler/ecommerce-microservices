package com.ecommerce.product.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class StockTest {

    @Test
    void rejectsNegativeConstruction() {
        assertThatThrownBy(() -> new Stock(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void zeroStockIsAllowed() {
        Stock s = new Stock(0);
        assertThat(s.isZero()).isTrue();
    }

    @Test
    void decreaseBeyondAvailableThrows() {
        Stock s = new Stock(5);
        assertThatThrownBy(() -> s.decrease(10))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void decreaseNegativeThrows() {
        Stock s = new Stock(5);
        assertThatThrownBy(() -> s.decrease(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void decreaseHappyPath() {
        Stock s = new Stock(10);
        Stock result = s.decrease(3);
        assertThat(result.quantity()).isEqualTo(7);
    }

    @Test
    void increaseHappyPath() {
        Stock s = new Stock(5);
        Stock result = s.increase(5);
        assertThat(result.quantity()).isEqualTo(10);
    }

    @Test
    void increaseNegativeThrows() {
        Stock s = new Stock(5);
        assertThatThrownBy(() -> s.increase(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void isZeroReturnsTrueWhenEmpty() {
        assertThat(new Stock(0).isZero()).isTrue();
    }

    @Test
    void isZeroReturnsFalseWhenNonEmpty() {
        assertThat(new Stock(1).isZero()).isFalse();
    }
}
