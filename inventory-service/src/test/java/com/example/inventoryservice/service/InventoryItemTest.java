package com.example.inventoryservice.service;

import com.example.inventoryservice.entity.InventoryItem;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InventoryItemTest {

    @Test
    void reserveShouldMoveUnitsFromAvailableToReserved() {
        InventoryItem item = new InventoryItem("SKU-LAPTOP", 5, 1);

        item.reserve(2);

        assertThat(item.getAvailableQuantity()).isEqualTo(3);
        assertThat(item.getReservedQuantity()).isEqualTo(3);
    }

    @Test
    void reserveShouldRejectWhenStockIsInsufficient() {
        InventoryItem item = new InventoryItem("SKU-LAPTOP", 1, 0);

        assertThatThrownBy(() -> item.reserve(2))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Insufficient stock for SKU-LAPTOP");
    }
}
