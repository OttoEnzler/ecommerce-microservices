package com.ecommerce.product.infrastructure.persistence;

import com.ecommerce.product.domain.model.*;
import com.ecommerce.product.infrastructure.persistence.mapper.ProductPersistenceMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({ProductRepositoryAdapter.class, ProductPersistenceMapper.class})
class ProductRepositoryAdapterTest {

    @Autowired
    private ProductRepositoryAdapter adapter;

    @Test
    void saveAndFindById_returnsMatchingProduct() {
        Product product = Product.create(
                "Laptop Pro",
                "High-end laptop",
                new Money(new BigDecimal("1299.99"), "USD"),
                new Stock(15),
                Category.ELECTRONICS
        );

        Product saved = adapter.save(product);

        Optional<Product> found = adapter.findById(saved.getId());

        assertThat(found).isPresent();
        Product p = found.get();
        assertThat(p.getName()).isEqualTo("Laptop Pro");
        assertThat(p.getStock().quantity()).isEqualTo(15);
        assertThat(p.getPrice().amount()).isEqualByComparingTo(new BigDecimal("1299.99"));
        assertThat(p.getPrice().currency()).isEqualTo("USD");
        assertThat(p.getCategory()).isEqualTo(Category.ELECTRONICS);
    }

    @Test
    void findAll_filterByCategory_returnsOnlyMatching() {
        Product electronics = Product.create(
                "Phone",
                "Smartphone",
                new Money(new BigDecimal("699.00"), "USD"),
                new Stock(20),
                Category.ELECTRONICS
        );
        Product clothing = Product.create(
                "T-Shirt",
                "Cotton shirt",
                new Money(new BigDecimal("29.99"), "USD"),
                new Stock(100),
                Category.CLOTHING
        );

        adapter.save(electronics);
        adapter.save(clothing);

        Page<Product> result = adapter.findAll(Category.ELECTRONICS, null, PageRequest.of(0, 10));

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Phone");
        assertThat(result.getContent().get(0).getCategory()).isEqualTo(Category.ELECTRONICS);
    }
}
