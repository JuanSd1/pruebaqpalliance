package com.example.bom.adapter.in.rest.request;

import jakarta.validation.constraints.NotBlank;

public record CreateProductRequest(
        @NotBlank(message = "name is required")
        String name
) {
}
