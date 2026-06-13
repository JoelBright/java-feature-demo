package com.example.inventoryservice.service;

import com.example.inventoryservice.dto.InventoryResponse;
import com.example.inventoryservice.entity.InventoryItem;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class InventoryMapperTest {

    private final InventoryMapper inventoryMapper = new InventoryMapper();

    @Test
    void toResponseShouldDefaultVersionToZeroWhenEntityVersionIsNull() {
        InventoryItem item = new InventoryItem("SKU-HEADPHONES", 8, 2);

        InventoryResponse response = inventoryMapper.toResponse(item, false);

        assertThat(recordValues(response)).containsExactly("SKU-HEADPHONES", 8, 2, 0L, false);
    }

    @Test
    void toResponseShouldExposeExistingEntityVersion() {
        InventoryItem item = new InventoryItem("SKU-MONITOR", 4, 1);
        ReflectionTestUtils.setField(item, "version", 7L);

        InventoryResponse response = inventoryMapper.toResponse(item, true);

        assertThat(recordValues(response)).containsExactly("SKU-MONITOR", 4, 1, 7L, true);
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
