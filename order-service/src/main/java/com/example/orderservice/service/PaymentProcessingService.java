package com.example.orderservice.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Service
public class PaymentProcessingService {

    private final PaymentStrategyFactory paymentStrategyFactory;
    private final PaymentGatewaySimulator paymentGatewaySimulator;

    public PaymentProcessingService(
            PaymentStrategyFactory paymentStrategyFactory,
            PaymentGatewaySimulator paymentGatewaySimulator
    ) {
        this.paymentStrategyFactory = paymentStrategyFactory;
        this.paymentGatewaySimulator = paymentGatewaySimulator;
    }

    @Retry(name = "paymentGateway", fallbackMethod = "paymentFallback")
    @CircuitBreaker(name = "paymentGateway", fallbackMethod = "paymentFallback")
    public void processPayment(String customerId, String paymentMethod, BigDecimal amount) {
        paymentGatewaySimulator.authorize(customerId, amount);
        boolean paid = paymentStrategyFactory.getStrategy(paymentMethod).process(customerId, amount);
        if (!paid) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Payment declined for method " + paymentMethod);
        }
    }

    @SuppressWarnings("unused")
    public void paymentFallback(String customerId, String paymentMethod, BigDecimal amount, Exception exception) {
        throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Payment temporarily unavailable. Retry later. Root cause: " + exception.getMessage(),
                exception
        );
    }
}
