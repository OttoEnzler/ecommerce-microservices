package com.ecommerce.product.application.usecase;

import com.ecommerce.product.application.command.UpdateProductCommand;
import com.ecommerce.product.application.dto.ProductDto;
import com.ecommerce.product.domain.exception.ProductNotFoundException;
import com.ecommerce.product.domain.model.Money;
import com.ecommerce.product.domain.model.Product;
import com.ecommerce.product.domain.model.ProductId;
import com.ecommerce.product.domain.repository.ProductRepository;
import org.springframework.stereotype.Service;

@Service
public class UpdateProductUseCase {

    private final ProductRepository productRepository;

    public UpdateProductUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductDto handle(UpdateProductCommand cmd) {
        ProductId id = new ProductId(cmd.id());
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        product.update(cmd.name(), cmd.description(), cmd.category());
        product.updatePrice(new Money(cmd.price(), cmd.currency()));
        Product saved = productRepository.save(product);
        return ProductDto.from(saved);
    }
}
