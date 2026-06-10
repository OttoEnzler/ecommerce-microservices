package com.ecommerce.product.domain.repository;

import com.ecommerce.product.domain.model.Category;
import com.ecommerce.product.domain.model.Product;
import com.ecommerce.product.domain.model.ProductId;
import com.ecommerce.product.domain.model.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ProductRepository {

    Product save(Product product);

    Optional<Product> findById(ProductId id);

    /**
     * @param category nullable — when null, no filter on category
     * @param status   nullable — when null, no filter on status
     */
    Page<Product> findAll(Category category, ProductStatus status, Pageable pageable);

    void deleteById(ProductId id);

    boolean existsById(ProductId id);
}
