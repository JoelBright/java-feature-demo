package com.example.orderservice.service;

import java.math.BigDecimal;

public interface PaymentStrategy {

    String method();

    boolean process(String customerId, BigDecimal amount);
}
