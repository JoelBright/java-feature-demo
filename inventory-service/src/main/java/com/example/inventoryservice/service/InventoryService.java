package com.example.inventoryservice.service;

import com.example.inventoryservice.dto.InventoryReservationRequest;
import com.example.inventoryservice.dto.InventoryResponse;
import com.example.inventoryservice.entity.InventoryItem;
import com.example.inventoryservice.repository.InventoryRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryMapper inventoryMapper;

    public InventoryService(InventoryRepository inventoryRepository, InventoryMapper inventoryMapper) {
        this.inventoryRepository = inventoryRepository;
        this.inventoryMapper = inventoryMapper;
    }

    public InventoryResponse getStock(String productId) {
        InventoryItem item = findInventory(productId);
        return inventoryMapper.toResponse(item, false);
    }

    @Transactional
    public InventoryResponse reserveStock(InventoryReservationRequest request) {
        try {
            InventoryItem item = findInventory(request.productId());
            item.reserve(request.quantity());
            InventoryItem saved = inventoryRepository.saveAndFlush(item);
            return inventoryMapper.toResponse(saved, true);
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage(), exception);
        } catch (ObjectOptimisticLockingFailureException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Optimistic locking conflict while reserving " + request.productId() + ". Retry the request.",
                    exception
            );
        }
    }

    private InventoryItem findInventory(String productId) {
        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown product: " + productId));
    }
}
