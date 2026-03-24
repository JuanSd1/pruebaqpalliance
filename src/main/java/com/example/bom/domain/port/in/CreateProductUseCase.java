package com.example.bom.domain.port.in;

import com.example.bom.domain.model.Product;
import reactor.core.publisher.Mono;

public interface CreateProductUseCase {
    Mono<Product> create(String name);
}
