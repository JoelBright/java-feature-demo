package com.example.orderservice.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PaymentGatewaySimulator {

    private final Map<String, Integer> attemptCounters = new ConcurrentHashMap<>();

    public void authorize(String customerId, BigDecimal amount) {
        if (customerId.startsWith("fail-pay")) {
            throw new PaymentGatewayException("Payment gateway unavailable for customer " + customerId);
        }

        if (customerId.startsWith("flaky-pay")) {
            int attempt = attemptCounters.merge(customerId + ":" + amount, 1, Integer::sum);
            if (attempt <= 2) {
                throw new PaymentGatewayException("Transient payment gateway timeout on attempt " + attempt);
            }
        }
    }
}
