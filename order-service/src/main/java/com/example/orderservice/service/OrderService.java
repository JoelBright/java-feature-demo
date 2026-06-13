package com.example.orderservice.service;

import com.example.common.event.OrderCreatedEvent;
import com.example.common.event.OrderLineEvent;
import com.example.orderservice.dto.OrderItemRequest;
import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.entity.OrderItemEntity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;

@Service
public class OrderService {

    private final ExecutorService orderExecutor;
    private final PaymentProcessingService paymentProcessingService;
    private final OrderWriteService orderWriteService;
    private final Map<String, BigDecimal> priceCatalog = new ConcurrentHashMap<>();
    private final Map<String, Integer> inventoryProjection = new ConcurrentHashMap<>();

    public OrderService(
            ExecutorService orderExecutor,
            PaymentProcessingService paymentProcessingService,
            OrderWriteService orderWriteService
    ) {
        this.orderExecutor = orderExecutor;
        this.paymentProcessingService = paymentProcessingService;
        this.orderWriteService = orderWriteService;
        priceCatalog.put("SKU-LAPTOP", new BigDecimal("1499.00"));
        priceCatalog.put("SKU-HEADPHONES", new BigDecimal("249.00"));
        priceCatalog.put("SKU-DESK", new BigDecimal("599.00"));
        inventoryProjection.put("SKU-LAPTOP", 5);
        inventoryProjection.put("SKU-HEADPHONES", 25);
        inventoryProjection.put("SKU-DESK", 10);
    }

    public CompletableFuture<OrderResponse> placeOrder(OrderRequest request) {
        String orderId = UUID.randomUUID().toString();

        CompletableFuture<PricingResult> pricingFuture = CompletableFuture.supplyAsync(
                () -> calculatePricing(request.items()),
                orderExecutor
        );
        CompletableFuture<Void> inventoryFuture = CompletableFuture.runAsync(
                () -> validateInventory(request.items()),
                orderExecutor
        );

        return pricingFuture.thenCombine(inventoryFuture, (pricing, ignored) -> pricing)
                .thenApply(pricing -> createConfirmedOrder(orderId, request, pricing));
    }

    public OrderResponse getOrder(String orderId) {
        return orderWriteService.getOrder(orderId);
    }

    private OrderResponse createConfirmedOrder(String orderId, OrderRequest request, PricingResult pricing) {
        paymentProcessingService.processPayment(request.customerId(), request.paymentMethod().toUpperCase(), pricing.total());

        reserveProjection(request.items());
        return orderWriteService.persistConfirmedOrder(
                orderId,
                request.customerId(),
                request.paymentMethod().toUpperCase(),
                pricing.total(),
                pricing.lines(),
                new OrderCreatedEvent(
                        orderId,
                        request.customerId(),
                        pricing.total(),
                        request.paymentMethod().toUpperCase(),
                        pricing.lines().stream()
                                .map(item -> new OrderLineEvent(
                                        item.getProductId(),
                                        item.getQuantity(),
                                        item.getUnitPrice(),
                                        item.getLineTotal()
                                ))
                                .toList(),
                        Instant.now()
                )
        );
    }

    private PricingResult calculatePricing(List<OrderItemRequest> items) {
        List<OrderItemEntity> lines = items.stream()
                .map(item -> {
                    BigDecimal unitPrice = priceCatalog.get(item.productId());
                    if (unitPrice == null) {
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown product: " + item.productId());
                    }
                    BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.quantity()));
                    return new OrderItemEntity(item.productId(), item.quantity(), unitPrice, lineTotal);
                })
                .toList();

        BigDecimal total = lines.stream()
                .map(OrderItemEntity::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PricingResult(total, lines);
    }

    private void validateInventory(List<OrderItemRequest> items) {
        for (OrderItemRequest item : items) {
            Integer available = inventoryProjection.get(item.productId());
            if (available == null || available < item.quantity()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient projected inventory for " + item.productId());
            }
        }
    }

    private synchronized void reserveProjection(List<OrderItemRequest> items) {
        validateInventory(items);
        for (OrderItemRequest item : items) {
            inventoryProjection.computeIfPresent(item.productId(), (ignored, available) -> available - item.quantity());
        }
    }

    private record PricingResult(BigDecimal total, List<OrderItemEntity> lines) {
    }
}
