package com.example.orderservice.service;

import com.example.orderservice.entity.OutboxEvent;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class OutboxPublishService {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public OutboxPublishService(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Retry(name = "kafkaPublisher", fallbackMethod = "publishFallback")
    @CircuitBreaker(name = "kafkaPublisher", fallbackMethod = "publishFallback")
    public void publish(OutboxEvent event) throws Exception {
        kafkaTemplate.send(event.getTopicName(), event.getAggregateId(), event.getPayload()).get();
        event.markPublished(Instant.now());
    }

    @SuppressWarnings("unused")
    public void publishFallback(OutboxEvent event, Exception exception) {
        event.markFailed(exception.getMessage());
    }
}
