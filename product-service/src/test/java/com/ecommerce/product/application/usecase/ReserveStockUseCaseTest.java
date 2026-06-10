package com.ecommerce.product.application.usecase;

import com.ecommerce.product.application.command.StockChangeCommand;
import com.ecommerce.product.domain.exception.ProductNotFoundException;
import com.ecommerce.product.domain.model.*;
import com.ecommerce.product.domain.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReserveStockUseCaseTest {

    @Mock
    private ProductRepository productRepository;

    private ReserveStockUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ReserveStockUseCase(productRepository);
    }

    @Test
    void handle_productNotFound_throwsProductNotFoundException() {
        UUID id = UUID.randomUUID();
        when(productRepository.findById(any(ProductId.class))).thenReturn(Optional.empty());

        StockChangeCommand cmd = new StockChangeCommand(id, 3);

        assertThatThrownBy(() -> useCase.handle(cmd))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void handle_happyPath_stockDecreased() {
        // Arrange
        Product product = Product.create(
                "Laptop",
                "A laptop",
                new Money(new BigDecimal("999.99"), "USD"),
                new Stock(10),
                Category.ELECTRONICS
        );

        when(productRepository.findById(any(ProductId.class))).thenReturn(Optional.of(product));

        ArgumentCaptor<Product> savedCaptor = ArgumentCaptor.forClass(Product.class);
        when(productRepository.save(savedCaptor.capture())).thenAnswer(inv -> inv.getArgument(0));

        StockChangeCommand cmd = new StockChangeCommand(product.getId().value(), 3);

        // Act
        useCase.handle(cmd);

        // Assert
        Product saved = savedCaptor.getValue();
        assertThat(saved.getStock().quantity()).isEqualTo(7);
    }
}
