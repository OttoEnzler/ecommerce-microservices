package com.ecommerce.product.infrastructure.persistence.mapper;

import com.ecommerce.product.domain.model.*;
import com.ecommerce.product.infrastructure.persistence.entity.ProductEntity;
import org.springframework.stereotype.Component;

@Component
public class ProductPersistenceMapper {

    public ProductEntity toEntity(Product product) {
        return ProductEntity.builder()
                .id(product.getId().value())
                .name(product.getName())
                .description(product.getDescription())
                .priceAmount(product.getPrice().amount())
                .priceCurrency(product.getPrice().currency())
                .stockQuantity(product.getStock().quantity())
                .category(product.getCategory())
                .status(product.getStatus())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    public Product toDomain(ProductEntity entity) {
        return Product.reconstitute(
                new ProductId(entity.getId()),
                entity.getName(),
                entity.getDescription(),
                new Money(entity.getPriceAmount(), entity.getPriceCurrency()),
                new Stock(entity.getStockQuantity()),
                entity.getCategory(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
