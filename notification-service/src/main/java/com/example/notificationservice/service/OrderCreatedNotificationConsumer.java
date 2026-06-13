package com.example.notificationservice.service;

import com.example.common.event.OrderCreatedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderCreatedNotificationConsumer {

    private final NotificationInbox notificationInbox;

    public OrderCreatedNotificationConsumer(NotificationInbox notificationInbox) {
        this.notificationInbox = notificationInbox;
    }

    @KafkaListener(topics = "order-created", groupId = "notification-service", containerFactory = "orderCreatedKafkaListenerContainerFactory")
    public void onOrderCreated(OrderCreatedEvent event) {
        notificationInbox.add("Email queued for order " + event.orderId() + " customer " + event.customerId()
                + " amount " + event.totalAmount());
    }
}
