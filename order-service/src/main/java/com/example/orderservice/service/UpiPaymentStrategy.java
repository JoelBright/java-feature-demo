package com.example.orderservice.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class UpiPaymentStrategy implements PaymentStrategy {

    @Override
    public String method() {
        return "UPI";
    }

    @Override
    public boolean process(String customerId, BigDecimal amount) {
        return amount.compareTo(new BigDecimal("5000")) <= 0 && !customerId.isBlank();
    }
}
