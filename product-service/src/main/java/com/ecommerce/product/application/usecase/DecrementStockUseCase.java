package com.ecommerce.product.application.usecase;

import com.ecommerce.product.application.command.StockChangeCommand;
import com.ecommerce.product.domain.exception.ProductNotFoundException;
import com.ecommerce.product.domain.model.Product;
import com.ecommerce.product.domain.model.ProductId;
import com.ecommerce.product.domain.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DecrementStockUseCase {

    private final ProductRepository productRepository;

    public DecrementStockUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public void handle(StockChangeCommand cmd) {
        ProductId productId = new ProductId(cmd.productId());
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        product.decrementStock(cmd.quantity());
        productRepository.save(product);
    }
}
