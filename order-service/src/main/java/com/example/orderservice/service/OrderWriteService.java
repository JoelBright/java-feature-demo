package com.example.orderservice.service;

import com.example.common.event.OrderCreatedEvent;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.entity.OrderEntity;
import com.example.orderservice.entity.OrderItemEntity;
import com.example.orderservice.entity.OrderStatus;
import com.example.orderservice.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class OrderWriteService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final OutboxService outboxService;

    public OrderWriteService(OrderRepository orderRepository, OrderMapper orderMapper, OutboxService outboxService) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.outboxService = outboxService;
    }

    public OrderResponse getOrder(String orderId) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown order: " + orderId));
        return orderMapper.toResponse(order, List.of(
                "Order loaded from PostgreSQL",
                "Order version can support optimistic updates later"
        ));
    }

    @Transactional
    public OrderResponse persistConfirmedOrder(
            String orderId,
            String customerId,
            String paymentMethod,
            BigDecimal total,
            List<OrderItemEntity> lines,
            OrderCreatedEvent outboxPayload
    ) {
        OrderEntity order = new OrderEntity(
                orderId,
                customerId,
                paymentMethod,
                OrderStatus.PENDING,
                total,
                Instant.now()
        );
        lines.forEach(order::addItem);
        order.markConfirmed();

        OrderEntity saved = orderRepository.save(order);
        outboxService.storeOrderCreated(saved.getId(), outboxPayload);

        return orderMapper.toResponse(saved, List.of(
                "Validated price and inventory in parallel",
                "Persisted order aggregate with JPA",
                "Processed payment using strategy: " + paymentMethod,
                "Reserved in-memory projection pending dedicated inventory integration",
                "Stored order version " + (saved.getVersion() == null ? 0 : saved.getVersion()),
                "Persisted ORDER_CREATED event to outbox for Kafka publication"
        ));
    }
}
