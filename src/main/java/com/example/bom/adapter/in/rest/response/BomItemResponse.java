package com.example.bom.adapter.in.rest.response;

public record BomItemResponse(
        Long id,
        Long productId,
        String material,
        Integer quantity
) {
}
