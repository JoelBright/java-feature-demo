package com.example.analyticsservice.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class AnalyticsProjection {

    private final AtomicInteger processedOrders = new AtomicInteger();
    private final AtomicReference<BigDecimal> totalRevenue = new AtomicReference<>(BigDecimal.ZERO);
    private final Map<String, AtomicInteger> productCounts = new ConcurrentHashMap<>();

    public void recordOrder(BigDecimal amount, Map<String, Integer> itemQuantities) {
        processedOrders.incrementAndGet();
        totalRevenue.updateAndGet(current -> current.add(amount));
        itemQuantities.forEach((productId, quantity) ->
                productCounts.computeIfAbsent(productId, ignored -> new AtomicInteger()).addAndGet(quantity));
    }

    public Map<String, Object> summary() {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("processedOrders", processedOrders.get());
        summary.put("totalRevenue", totalRevenue.get());
        summary.put("productCounts", productCounts.entrySet().stream()
                .collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().get())));
        return summary;
    }
}
