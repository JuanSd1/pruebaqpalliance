package com.example.bom.adapter.out.persistence.adapter;

import com.example.bom.adapter.out.persistence.mapper.PersistenceMapper;
import com.example.bom.adapter.out.persistence.repository.ProductR2dbcRepository;
import com.example.bom.domain.model.Product;
import com.example.bom.domain.port.out.ProductRepositoryPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class ProductPersistenceAdapter implements ProductRepositoryPort {

    private final ProductR2dbcRepository repository;

    public ProductPersistenceAdapter(ProductR2dbcRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Product> save(Product product) {
        return repository.save(PersistenceMapper.toEntity(product))
                .map(PersistenceMapper::toDomain)
                .doOnSuccess(saved -> log.info("Product saved in database. id={}, name={}", saved.id(), saved.name()))
                .doOnError(error -> log.error("Error saving product in database. name={}", product.name(), error));
    }

    @Override
    public Mono<Product> findById(Long id) {
        return repository.findById(id)
                .map(PersistenceMapper::toDomain)
                .doOnSuccess(product -> {
                    if (product != null) {
                        log.debug("Product found in database. id={}", id);
                    } else {
                        log.debug("Product not found in database. id={}", id);
                    }
                })
                .doOnError(error -> log.error("Error finding product by id={}", id, error));
    }
}