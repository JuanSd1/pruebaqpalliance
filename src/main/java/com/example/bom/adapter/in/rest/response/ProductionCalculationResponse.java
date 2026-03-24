package com.example.bom.adapter.in.rest.response;

import java.util.List;

public record ProductionCalculationResponse(
        String product,
        Integer quantity,
        List<MaterialRequiredResponse> materials
) {
}
