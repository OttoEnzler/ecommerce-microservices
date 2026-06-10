package com.ecommerce.product.domain.model;

import com.ecommerce.product.domain.exception.StockInsufficientException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

class ProductTest {

    private static final Money PRICE = new Money(new BigDecimal("99.99"), "USD");
    private static final Stock STOCK_10 = new Stock(10);
    private static final Category CATEGORY = Category.ELECTRONICS;

    private Product makeProduct() {
        return Product.create("Widget", "A widget", PRICE, STOCK_10, CATEGORY);
    }

    @Test
    void createWithBlankNameThrows() {
        assertThatThrownBy(() -> Product.create("  ", "desc", PRICE, STOCK_10, CATEGORY))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void createWithNullNameThrows() {
        assertThatThrownBy(() -> Product.create(null, "desc", PRICE, STOCK_10, CATEGORY))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void createSetsStatusActiveWhenStockPositive() {
        Product p = makeProduct();
        assertThat(p.getStatus()).isEqualTo(ProductStatus.ACTIVE);
    }

    @Test
    void createSetsStatusOutOfStockWhenZeroStock() {
        Product p = Product.create("Widget", "desc", PRICE, new Stock(0), CATEGORY);
        assertThat(p.getStatus()).isEqualTo(ProductStatus.OUT_OF_STOCK);
    }

    @Test
    void reserveReducesStock() {
        Product p = makeProduct();
        p.reserve(3);
        assertThat(p.getStock().quantity()).isEqualTo(7);
    }

    @Test
    void reserveBeyondStockThrowsStockInsufficientException() {
        Product p = makeProduct();
        assertThatThrownBy(() -> p.reserve(20))
                .isInstanceOf(StockInsufficientException.class);
    }

    @Test
    void releaseIncreasesStock() {
        Product p = makeProduct();
        p.release(5);
        assertThat(p.getStock().quantity()).isEqualTo(15);
    }

    @Test
    void decrementStockInsufficientThrows() {
        Product p = makeProduct();
        assertThatThrownBy(() -> p.decrementStock(50))
                .isInstanceOf(StockInsufficientException.class);
    }

    @Test
    void decrementStockReducesStock() {
        Product p = makeProduct();
        p.decrementStock(4);
        assertThat(p.getStock().quantity()).isEqualTo(6);
    }

    @Test
    void stockReachingZeroSetsOutOfStock() {
        Product p = makeProduct();
        p.reserve(10);
        assertThat(p.getStatus()).isEqualTo(ProductStatus.OUT_OF_STOCK);
    }

    @Test
    void updatePriceReplacesPrice() {
        Product p = makeProduct();
        Money newPrice = new Money(new BigDecimal("149.99"), "USD");
        p.updatePrice(newPrice);
        assertThat(p.getPrice()).isEqualTo(newPrice);
    }

    @Test
    void deactivateSetsInactive() {
        Product p = makeProduct();
        p.deactivate();
        assertThat(p.getStatus()).isEqualTo(ProductStatus.INACTIVE);
    }

    @Test
    void releaseAfterDeactivateKeepsInactive() {
        Product p = makeProduct();
        p.deactivate();
        p.release(5);
        // INACTIVE should not flip back to ACTIVE
        assertThat(p.getStatus()).isEqualTo(ProductStatus.INACTIVE);
    }

    @Test
    void updateChangesNameDescriptionCategory() {
        Product p = makeProduct();
        p.update("NewName", "NewDesc", Category.CLOTHING);
        assertThat(p.getName()).isEqualTo("NewName");
        assertThat(p.getDescription()).isEqualTo("NewDesc");
        assertThat(p.getCategory()).isEqualTo(Category.CLOTHING);
    }

    @Test
    void updateWithBlankNameThrows() {
        Product p = makeProduct();
        assertThatThrownBy(() -> p.update("", "desc", CATEGORY))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void reserveZeroThrowsIllegalArgument() {
        Product p = makeProduct();
        assertThatThrownBy(() -> p.reserve(0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void reserveNegativeThrowsIllegalArgument() {
        Product p = makeProduct();
        assertThatThrownBy(() -> p.reserve(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void decrementStockNegativeThrowsIllegalArgument() {
        Product p = makeProduct();
        assertThatThrownBy(() -> p.decrementStock(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void releaseNegativeThrowsIllegalArgument() {
        Product p = makeProduct();
        assertThatThrownBy(() -> p.release(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void decrementStockToZeroSetsOutOfStock() {
        Product p = makeProduct();
        p.decrementStock(10);
        assertThat(p.getStatus()).isEqualTo(ProductStatus.OUT_OF_STOCK);
    }
}
