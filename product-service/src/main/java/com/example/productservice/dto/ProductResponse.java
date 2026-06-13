package com.example.productservice.dto;

public record ProductResponse(
        String id,
        String name,
        String category,
        Double price,
        boolean hotProduct
) {
}
