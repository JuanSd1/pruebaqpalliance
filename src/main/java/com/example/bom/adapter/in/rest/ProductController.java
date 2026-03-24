package com.example.bom.adapter.in.rest;

import com.example.bom.adapter.in.rest.request.AddMaterialRequest;
import com.example.bom.adapter.in.rest.request.CreateProductRequest;
import com.example.bom.adapter.in.rest.response.BomItemResponse;
import com.example.bom.adapter.in.rest.response.ProductResponse;
import com.example.bom.domain.port.in.AddMaterialUseCase;
import com.example.bom.domain.port.in.CreateProductUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;

@Slf4j
@RestController
@RequestMapping("/products")
@Validated
public class ProductController {

    private final CreateProductUseCase createProductUseCase;
    private final AddMaterialUseCase addMaterialUseCase;

    public ProductController(
            CreateProductUseCase createProductUseCase,
            AddMaterialUseCase addMaterialUseCase
    ) {
        this.createProductUseCase = createProductUseCase;
        this.addMaterialUseCase = addMaterialUseCase;
    }

    @PostMapping
    public Mono<ResponseEntity<ProductResponse>> create(@Valid @RequestBody CreateProductRequest request) {
        log.info("Received request to create product with name={}", request.name());

        return createProductUseCase.create(request.name())
                .map(product -> ResponseEntity
                        .created(URI.create("/products/" + product.id()))
                        .body(new ProductResponse(product.id(), product.name())))
                .doOnSuccess(response -> log.info("Product created successfully with id={}", response.getBody().id()))
                .doOnError(error -> log.error("Error creating product with name={}", request.name(), error));
    }

    @PostMapping("/{productId}/materials")
    public Mono<ResponseEntity<BomItemResponse>> addMaterial(
            @PathVariable Long productId,
            @Valid @RequestBody AddMaterialRequest request
    ) {
        log.info("Received request to add material to productId={}, material={}, quantity={}",
                productId, request.material(), request.quantity());

        return addMaterialUseCase.addMaterial(productId, request.material(), request.quantity())
                .map(item -> ResponseEntity
                        .created(URI.create("/products/" + productId + "/materials/" + item.id()))
                        .body(new BomItemResponse(
                                item.id(),
                                item.productId(),
                                item.material(),
                                item.quantityPerUnit()
                        )))
                .doOnSuccess(response -> log.info("Material added successfully to productId={}, materialId={}",
                        productId, response.getBody().id()))
                .doOnError(error -> log.error("Error adding material to productId={}, material={}",
                        productId, request.material(), error));
    }
}
