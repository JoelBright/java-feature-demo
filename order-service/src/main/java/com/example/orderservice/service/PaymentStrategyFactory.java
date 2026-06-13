package com.example.orderservice.service;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class PaymentStrategyFactory {

    private final Map<String, PaymentStrategy> strategies;

    public PaymentStrategyFactory(List<PaymentStrategy> strategies) {
        this.strategies = strategies.stream()
                .collect(Collectors.toMap(strategy -> strategy.method().toUpperCase(), Function.identity()));
    }

    public PaymentStrategy getStrategy(String paymentMethod) {
        return strategies.getOrDefault(paymentMethod.toUpperCase(), strategies.get("CARD"));
    }
}
