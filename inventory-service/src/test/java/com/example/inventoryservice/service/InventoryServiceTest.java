package com.example.inventoryservice.service;

import com.example.inventoryservice.dto.InventoryReservationRequest;
import com.example.inventoryservice.dto.InventoryResponse;
import com.example.inventoryservice.entity.InventoryItem;
import com.example.inventoryservice.repository.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService(inventoryRepository, new InventoryMapper());
    }

    @Test
    void getStockShouldReturnMappedInventoryDetails() {
        InventoryItem item = new InventoryItem("SKU-LAPTOP", 6, 1);
        when(inventoryRepository.findByProductId("SKU-LAPTOP")).thenReturn(Optional.of(item));

        InventoryResponse response = inventoryService.getStock("SKU-LAPTOP");

        assertThat(recordValues(response)).containsExactly("SKU-LAPTOP", 6, 1, 0L, false);
    }

    @Test
    void getStockShouldReturnNotFoundForUnknownProduct() {
        when(inventoryRepository.findByProductId("SKU-UNKNOWN")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inventoryService.getStock("SKU-UNKNOWN"))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(exception -> {
                    ResponseStatusException responseStatusException = (ResponseStatusException) exception;
                    assertThat(responseStatusException.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(responseStatusException.getReason()).isEqualTo("Unknown product: SKU-UNKNOWN");
                });
    }

    @Test
    void reserveStockShouldPersistReservationAndReturnReservedResponse() {
        InventoryItem item = new InventoryItem("SKU-HEADPHONES", 5, 0);
        InventoryReservationRequest request = new InventoryReservationRequest("ord-101", "SKU-HEADPHONES", 2);

        when(inventoryRepository.findByProductId("SKU-HEADPHONES")).thenReturn(Optional.of(item));
        when(inventoryRepository.saveAndFlush(item)).thenReturn(item);

        InventoryResponse response = inventoryService.reserveStock(request);

        assertThat(recordValues(response)).containsExactly("SKU-HEADPHONES", 3, 2, 0L, true);
        verify(inventoryRepository).saveAndFlush(item);
    }

    @Test
    void reserveStockShouldTranslateInsufficientStockToConflict() {
        InventoryItem item = new InventoryItem("SKU-LAPTOP", 1, 0);
        InventoryReservationRequest request = new InventoryReservationRequest("ord-102", "SKU-LAPTOP", 2);
        when(inventoryRepository.findByProductId("SKU-LAPTOP")).thenReturn(Optional.of(item));

        assertThatThrownBy(() -> inventoryService.reserveStock(request))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(exception -> {
                    ResponseStatusException responseStatusException = (ResponseStatusException) exception;
                    assertThat(responseStatusException.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(responseStatusException.getReason()).isEqualTo("Insufficient stock for SKU-LAPTOP");
                });
    }

    @Test
    void reserveStockShouldTranslateOptimisticLockingConflict() {
        InventoryItem item = new InventoryItem("SKU-LAPTOP", 5, 0);
        InventoryReservationRequest request = new InventoryReservationRequest("ord-103", "SKU-LAPTOP", 1);

        when(inventoryRepository.findByProductId("SKU-LAPTOP")).thenReturn(Optional.of(item));
        when(inventoryRepository.saveAndFlush(any(InventoryItem.class)))
                .thenThrow(new ObjectOptimisticLockingFailureException(InventoryItem.class, 1L));

        assertThatThrownBy(() -> inventoryService.reserveStock(request))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(exception -> {
                    ResponseStatusException responseStatusException = (ResponseStatusException) exception;
                    assertThat(responseStatusException.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(responseStatusException.getReason())
                            .isEqualTo("Optimistic locking conflict while reserving SKU-LAPTOP. Retry the request.");
                });
    }

    private Object[] recordValues(InventoryResponse response) {
        return java.util.Arrays.stream(response.getClass().getRecordComponents())
                .map(component -> {
                    try {
                        return component.getAccessor().invoke(response);
                    } catch (ReflectiveOperationException exception) {
                        throw new AssertionError("Failed to read record component " + component.getName(), exception);
                    }
                })
                .toArray();
    }
}
