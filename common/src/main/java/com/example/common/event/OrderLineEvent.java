package com.example.common.event;

import java.math.BigDecimal;

public record OrderLineEvent(
        String productId,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
}
