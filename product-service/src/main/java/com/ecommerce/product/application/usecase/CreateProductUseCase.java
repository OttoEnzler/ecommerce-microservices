package com.ecommerce.product.application.usecase;

import com.ecommerce.product.application.command.CreateProductCommand;
import com.ecommerce.product.application.dto.ProductDto;
import com.ecommerce.product.domain.model.Money;
import com.ecommerce.product.domain.model.Product;
import com.ecommerce.product.domain.model.Stock;
import com.ecommerce.product.domain.repository.ProductRepository;
import org.springframework.stereotype.Service;

@Service
public class CreateProductUseCase {

    private final ProductRepository productRepository;

    public CreateProductUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductDto handle(CreateProductCommand cmd) {
        Money price = new Money(cmd.price(), cmd.currency());
        Stock stock = new Stock(cmd.stock());
        Product product = Product.create(cmd.name(), cmd.description(), price, stock, cmd.category());
        Product saved = productRepository.save(product);
        return ProductDto.from(saved);
    }
}
