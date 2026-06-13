package com.example.inventoryservice.controller;

import com.example.common.api.ApiResponse;
import com.example.inventoryservice.dto.InventoryReservationRequest;
import com.example.inventoryservice.dto.InventoryResponse;
import com.example.inventoryservice.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/{productId}")
    public ApiResponse<InventoryResponse> getInventory(@PathVariable String productId) {
        return new ApiResponse<>("Inventory fetched", inventoryService.getStock(productId));
    }

    @PostMapping("/reserve")
    public ApiResponse<InventoryResponse> reserve(@Valid @RequestBody InventoryReservationRequest request) {
        return new ApiResponse<>("Inventory reserved", inventoryService.reserveStock(request));
    }
}
