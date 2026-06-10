package com.ecommerce.product.application.usecase;

import com.ecommerce.product.application.command.CreateProductCommand;
import com.ecommerce.product.application.dto.ProductDto;
import com.ecommerce.product.domain.model.Category;
import com.ecommerce.product.domain.model.Product;
import com.ecommerce.product.domain.model.ProductStatus;
import com.ecommerce.product.domain.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateProductUseCaseTest {

    @Mock
    private ProductRepository productRepository;

    private CreateProductUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateProductUseCase(productRepository);
    }

    @Test
    void handle_happyPath_returnsCorrectDto() {
        // Arrange
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateProductCommand cmd = new CreateProductCommand(
                "Laptop",
                "A powerful laptop",
                new BigDecimal("999.99"),
                "USD",
                10,
                Category.ELECTRONICS
        );

        // Act
        ProductDto dto = useCase.handle(cmd);

        // Assert
        assertThat(dto.name()).isEqualTo("Laptop");
        assertThat(dto.description()).isEqualTo("A powerful laptop");
        assertThat(dto.price()).isEqualByComparingTo(new BigDecimal("999.99"));
        assertThat(dto.currency()).isEqualTo("USD");
        assertThat(dto.stock()).isEqualTo(10);
        assertThat(dto.category()).isEqualTo(Category.ELECTRONICS);
        assertThat(dto.status()).isEqualTo(ProductStatus.ACTIVE);
        assertThat(dto.id()).isNotNull();
        assertThat(dto.createdAt()).isNotNull();
        assertThat(dto.updatedAt()).isNotNull();
    }

    @Test
    void handle_blankName_throwsIllegalArgumentException() {
        CreateProductCommand cmd = new CreateProductCommand(
                "  ",
                "description",
                new BigDecimal("10.00"),
                "USD",
                5,
                Category.OTHER
        );

        assertThatThrownBy(() -> useCase.handle(cmd))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
