package com.example.bom.domain.model;

public record BomItem(
        Long id,
        Long productId,
        String material,
        Integer quantityPerUnit
) {
}
