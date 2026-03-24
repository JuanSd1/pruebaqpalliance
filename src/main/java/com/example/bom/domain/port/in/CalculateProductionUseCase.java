package com.example.bom.domain.port.in;

import com.example.bom.domain.model.ProductionCalculation;
import reactor.core.publisher.Mono;

public interface CalculateProductionUseCase {
    Mono<ProductionCalculation> calculate(Long productId, Integer quantity);
}
