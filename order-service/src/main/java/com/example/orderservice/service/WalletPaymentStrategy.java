package com.example.orderservice.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class WalletPaymentStrategy implements PaymentStrategy {

    @Override
    public String method() {
        return "WALLET";
    }

    @Override
    public boolean process(String customerId, BigDecimal amount) {
        return amount.compareTo(new BigDecimal("1500")) <= 0;
    }
}
