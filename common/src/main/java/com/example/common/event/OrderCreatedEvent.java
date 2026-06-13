package com.example.common.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderCreatedEvent(
        String orderId,
        String customerId,
        BigDecimal totalAmount,
        String paymentMethod,
        List<OrderLineEvent> items,
        Instant createdAt
) {
}
