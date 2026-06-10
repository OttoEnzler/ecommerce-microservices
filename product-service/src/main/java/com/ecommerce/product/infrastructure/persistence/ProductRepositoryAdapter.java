package com.ecommerce.product.infrastructure.persistence;

import com.ecommerce.product.domain.model.Category;
import com.ecommerce.product.domain.model.Product;
import com.ecommerce.product.domain.model.ProductId;
import com.ecommerce.product.domain.model.ProductStatus;
import com.ecommerce.product.domain.repository.ProductRepository;
import com.ecommerce.product.infrastructure.persistence.entity.ProductEntity;
import com.ecommerce.product.infrastructure.persistence.mapper.ProductPersistenceMapper;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class ProductRepositoryAdapter implements ProductRepository {

    private final SpringDataProductRepository springDataRepo;
    private final ProductPersistenceMapper mapper;

    public ProductRepositoryAdapter(SpringDataProductRepository springDataRepo,
                                    ProductPersistenceMapper mapper) {
        this.springDataRepo = springDataRepo;
        this.mapper = mapper;
    }

    @Override
    public Product save(Product product) {
        ProductEntity entity = mapper.toEntity(product);
        ProductEntity saved = springDataRepo.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Product> findById(ProductId id) {
        return springDataRepo.findById(id.value())
                .map(mapper::toDomain);
    }

    @Override
    public Page<Product> findAll(Category category, ProductStatus status, Pageable pageable) {
        Specification<ProductEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return springDataRepo.findAll(spec, pageable).map(mapper::toDomain);
    }

    @Override
    public void deleteById(ProductId id) {
        springDataRepo.deleteById(id.value());
    }

    @Override
    public boolean existsById(ProductId id) {
        return springDataRepo.existsById(id.value());
    }
}
