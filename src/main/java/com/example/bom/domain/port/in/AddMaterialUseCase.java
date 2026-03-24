package com.example.bom.domain.port.in;

import com.example.bom.domain.model.BomItem;
import reactor.core.publisher.Mono;

public interface AddMaterialUseCase {
    Mono<BomItem> addMaterial(Long productId, String material, Integer quantity);
}
