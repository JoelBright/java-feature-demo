package com.example.orderservice.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CreditCardPaymentStrategy implements PaymentStrategy {

    @Override
    public String method() {
        return "CARD";
    }

    @Override
    public boolean process(String customerId, BigDecimal amount) {
        return amount.compareTo(BigDecimal.ZERO) > 0 && !customerId.isBlank();
    }
}
