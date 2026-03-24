package com.example.bom.application.service;

import com.example.bom.domain.exception.DuplicateMaterialException;
import com.example.bom.domain.exception.ProductNotFoundException;
import com.example.bom.domain.model.BomItem;
import com.example.bom.domain.model.Product;
import com.example.bom.domain.port.in.AddMaterialUseCase;
import com.example.bom.domain.port.in.CreateProductUseCase;
import com.example.bom.domain.port.out.BomItemRepositoryPort;
import com.example.bom.domain.port.out.ProductRepositoryPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class ProductApplicationService implements CreateProductUseCase, AddMaterialUseCase {

    private final ProductRepositoryPort productRepositoryPort;
    private final BomItemRepositoryPort bomItemRepositoryPort;

    public ProductApplicationService(
            ProductRepositoryPort productRepositoryPort,
            BomItemRepositoryPort bomItemRepositoryPort
    ) {
        this.productRepositoryPort = productRepositoryPort;
        this.bomItemRepositoryPort = bomItemRepositoryPort;
    }

    @Override
    public Mono<Product> create(String name) {
        String normalizedName = normalize(name);
        log.info("Creating product with normalizedName={}", normalizedName);

        return productRepositoryPort.save(new Product(null, normalizedName))
                .doOnSuccess(product -> log.info("Product persisted successfully with id={}, name={}",
                        product.id(), product.name()))
                .doOnError(error -> log.error("Error persisting product with name={}", normalizedName, error));
    }

    @Override
    public Mono<BomItem> addMaterial(Long productId, String material, Integer quantity) {
        String normalizedMaterial = normalize(material);

        log.info("Adding material to productId={}, material={}, quantity={}",
                productId, normalizedMaterial, quantity);

        return productRepositoryPort.findById(productId)
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Product not found while adding material. productId={}", productId);
                    return Mono.error(new ProductNotFoundException(productId));
                }))
                .flatMap(product -> bomItemRepositoryPort.existsMaterial(productId, normalizedMaterial)
                        .flatMap(exists -> {
                            if (Boolean.TRUE.equals(exists)) {
                                log.warn("Duplicate material detected for productId={}, material={}",
                                        productId, normalizedMaterial);
                                return Mono.error(new DuplicateMaterialException(productId, normalizedMaterial));
                            }

                            return bomItemRepositoryPort.save(
                                            new BomItem(null, productId, normalizedMaterial, quantity)
                                    )
                                    .doOnSuccess(item -> log.info(
                                            "Material persisted successfully. productId={}, materialId={}, material={}",
                                            productId, item.id(), item.material()
                                    ));
                        }))
                .doOnError(error -> log.error("Error adding material to productId={}, material={}",
                        productId, normalizedMaterial, error));
    }

    private String normalize(String value) {
        return value == null ? null : value.trim().replaceAll("\\s+", " ");
    }
}
