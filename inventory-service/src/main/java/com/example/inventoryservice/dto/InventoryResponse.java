package com.example.inventoryservice.dto;

public record InventoryResponse(String productId, int available, int reservedQuantity, long version, boolean reserved) {
}
