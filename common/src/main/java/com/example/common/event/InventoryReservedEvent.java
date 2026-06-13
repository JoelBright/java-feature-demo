package com.example.common.event;

import java.time.Instant;

public record InventoryReservedEvent(
        String orderId,
        String productId,
        int quantity,
        Instant reservedAt
) {
}
