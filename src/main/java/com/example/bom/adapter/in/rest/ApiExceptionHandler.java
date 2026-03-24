package com.example.bom.adapter.in.rest;

import com.example.bom.adapter.in.rest.response.ErrorResponse;
import com.example.bom.domain.exception.DuplicateMaterialException;
import com.example.bom.domain.exception.ProductNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebInputException;
import java.time.OffsetDateTime;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleProductNotFound(
            ProductNotFoundException ex,
            ServerHttpRequest request
    ) {
        log.warn("Product not found. path={}, message={}", request.getURI().getPath(), ex.getMessage());
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage(), request.getURI().getPath());
    }

    @ExceptionHandler(DuplicateMaterialException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateMaterial(
            DuplicateMaterialException ex,
            ServerHttpRequest request
    ) {
        log.warn("Duplicate material. path={}, message={}", request.getURI().getPath(), ex.getMessage());
        return buildError(HttpStatus.CONFLICT, ex.getMessage(), request.getURI().getPath());
    }

    @ExceptionHandler({
            WebExchangeBindException.class,
            ConstraintViolationException.class,
            ServerWebInputException.class
    })
    public ResponseEntity<ErrorResponse> handleBadRequest(
            Exception ex,
            ServerHttpRequest request
    ) {
        log.warn("Bad request. path={}, message={}", request.getURI().getPath(), ex.getMessage());
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getURI().getPath());
    }

    private ResponseEntity<ErrorResponse> buildError(
            HttpStatus status,
            String message,
            String path
    ) {
        return ResponseEntity.status(status).body(
                new ErrorResponse(
                        OffsetDateTime.now(),
                        status.value(),
                        status.getReasonPhrase(),
                        message,
                        path
                )
        );
    }
}
