package com.ecommerce.product.infrastructure.persistence.entity;

import com.ecommerce.product.domain.model.Category;
import com.ecommerce.product.domain.model.ProductStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductEntity {

    @Id
    private UUID id;

    private String name;

    @Column(length = 1000)
    private String description;

    private BigDecimal priceAmount;

    private String priceCurrency;

    private int stockQuantity;

    @Enumerated(EnumType.STRING)
    private Category category;

    @Enumerated(EnumType.STRING)
    private ProductStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
