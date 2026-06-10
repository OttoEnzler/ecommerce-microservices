package com.ecommerce.product.application.usecase;

import com.ecommerce.product.application.dto.ProductDto;
import com.ecommerce.product.domain.model.Category;
import com.ecommerce.product.domain.model.ProductStatus;
import com.ecommerce.product.domain.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ListProductsUseCase {

    private final ProductRepository productRepository;

    public ListProductsUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Page<ProductDto> handle(Category category, ProductStatus status, Pageable pageable) {
        return productRepository.findAll(category, status, pageable)
                .map(ProductDto::from);
    }
}
