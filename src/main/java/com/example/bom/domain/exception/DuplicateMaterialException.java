package com.example.bom.domain.exception;

public class DuplicateMaterialException extends RuntimeException {

    public DuplicateMaterialException(Long productId, String material) {
        super("Material already exists for product " + productId + ": " + material);
    }
}
