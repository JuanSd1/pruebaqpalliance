package com.example.bom.domain.port.out;

import com.example.bom.domain.model.BomItem;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BomItemRepositoryPort {
    Mono<BomItem> save(BomItem bomItem);
    Flux<BomItem> findByProductId(Long productId);
    Mono<Boolean> existsMaterial(Long productId, String material);
}
