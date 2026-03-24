package com.example.bom.domain.port.out;

import com.example.bom.domain.model.Product;
import reactor.core.publisher.Mono;

public interface ProductRepositoryPort {
    Mono<Product> save(Product product);
    Mono<Product> findById(Long id);
}
