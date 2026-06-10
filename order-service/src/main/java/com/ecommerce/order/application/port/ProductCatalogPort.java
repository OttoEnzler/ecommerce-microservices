package com.ecommerce.order.application.port;

import com.ecommerce.order.application.dto.ProductSnapshot;

import java.util.UUID;

public interface ProductCatalogPort {

    ProductSnapshot getProduct(UUID productId);

    void reserveStock(UUID productId, int quantity);

    void releaseStock(UUID productId, int quantity);
}
