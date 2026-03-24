package com.example.bom.application.service;

import com.example.bom.domain.exception.ProductNotFoundException;
import com.example.bom.domain.model.MaterialRequirement;
import com.example.bom.domain.model.ProductionCalculation;
import com.example.bom.domain.port.in.CalculateProductionUseCase;
import com.example.bom.domain.port.out.BomItemRepositoryPort;
import com.example.bom.domain.port.out.ProductRepositoryPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class ProductionApplicationService implements CalculateProductionUseCase {

    private final ProductRepositoryPort productRepositoryPort;
    private final BomItemRepositoryPort bomItemRepositoryPort;

    public ProductionApplicationService(
            ProductRepositoryPort productRepositoryPort,
            BomItemRepositoryPort bomItemRepositoryPort
    ) {
        this.productRepositoryPort = productRepositoryPort;
        this.bomItemRepositoryPort = bomItemRepositoryPort;
    }

    @Override
    public Mono<ProductionCalculation> calculate(Long productId, Integer quantity) {
        log.info("Calculating production requirements for productId={}, quantity={}", productId, quantity);

        return productRepositoryPort.findById(productId)
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Product not found for production calculation. productId={}", productId);
                    return Mono.error(new ProductNotFoundException(productId));
                }))
                .flatMap(product -> bomItemRepositoryPort.findByProductId(productId)
                        .map(item -> new MaterialRequirement(
                                item.material(),
                                Math.multiplyExact(item.quantityPerUnit(), quantity)
                        ))
                        .collectList()
                        .map(materials -> new ProductionCalculation(
                                product.name(),
                                quantity,
                                materials
                        )))
                .doOnSuccess(result -> log.info("Production calculation successful for product={}, quantity={}, materialsCount={}",
                        result.product(), result.quantity(), result.materials().size()))
                .doOnError(error -> log.error("Error during production calculation for productId={}, quantity={}",
                        productId, quantity, error));
    }
}
