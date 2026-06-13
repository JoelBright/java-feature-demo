package com.example.analyticsservice.service;

import com.example.common.event.OrderCreatedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class OrderCreatedAnalyticsConsumer {

    private final AnalyticsProjection analyticsProjection;

    public OrderCreatedAnalyticsConsumer(AnalyticsProjection analyticsProjection) {
        this.analyticsProjection = analyticsProjection;
    }

    @KafkaListener(topics = "order-created", groupId = "analytics-service", containerFactory = "analyticsOrderCreatedKafkaListenerContainerFactory")
    public void onOrderCreated(OrderCreatedEvent event) {
        analyticsProjection.recordOrder(
                event.totalAmount(),
                event.items().stream()
                        .collect(Collectors.toMap(item -> item.productId(), item -> item.quantity()))
        );
    }
}
