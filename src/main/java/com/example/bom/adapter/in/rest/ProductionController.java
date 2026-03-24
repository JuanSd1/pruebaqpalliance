package com.example.bom.adapter.in.rest;

import com.example.bom.adapter.in.rest.response.MaterialRequiredResponse;
import com.example.bom.adapter.in.rest.response.ProductionCalculationResponse;
import com.example.bom.domain.port.in.CalculateProductionUseCase;
import jakarta.validation.constraints.Positive;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/production")
@Validated
public class ProductionController {

    private final CalculateProductionUseCase calculateProductionUseCase;

    public ProductionController(CalculateProductionUseCase calculateProductionUseCase) {
        this.calculateProductionUseCase = calculateProductionUseCase;
    }

    @GetMapping("/calculate")
    public Mono<ProductionCalculationResponse> calculate(
            @RequestParam Long productId,
            @RequestParam @Positive(message = "quantity must be greater than zero") Integer quantity
    ) {
        log.info("Received production calculation request for productId={}, quantity={}", productId, quantity);

        return calculateProductionUseCase.calculate(productId, quantity)
                .map(result -> new ProductionCalculationResponse(
                        result.product(),
                        result.quantity(),
                        result.materials().stream()
                                .map(material -> new MaterialRequiredResponse(
                                        material.material(),
                                        material.required()
                                ))
                                .toList()
                ))
                .doOnSuccess(response -> log.info("Production calculation completed for productId={}, quantity={}",
                        productId, quantity))
                .doOnError(error -> log.error("Error calculating production for productId={}, quantity={}",
                        productId, quantity, error));
    }
}
