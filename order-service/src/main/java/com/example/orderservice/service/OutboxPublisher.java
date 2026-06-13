package com.example.orderservice.service;

import com.example.orderservice.entity.OutboxEvent;
import com.example.orderservice.entity.OutboxStatus;
import com.example.orderservice.repository.OutboxEventRepository;
import jakarta.transaction.Transactional;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class OutboxPublisher {

    private final OutboxEventRepository outboxEventRepository;
    private final OutboxPublishService outboxPublishService;

    public OutboxPublisher(
            OutboxEventRepository outboxEventRepository,
            OutboxPublishService outboxPublishService
    ) {
        this.outboxEventRepository = outboxEventRepository;
        this.outboxPublishService = outboxPublishService;
    }

    @Scheduled(fixedDelayString = "${application.outbox.publish-delay-ms:3000}")
    @Transactional
    public void publishPendingEvents() {
        List<OutboxEvent> events = outboxEventRepository.findTop20ByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);
        for (OutboxEvent event : events) {
            try {
                outboxPublishService.publish(event);
            } catch (Exception exception) {
                event.markFailed(exception.getMessage());
            }
        }
    }

    @Scheduled(fixedDelayString = "${application.outbox.retry-delay-ms:10000}")
    @Transactional
    public void retryFailedEvents() {
        List<OutboxEvent> failedEvents = outboxEventRepository.findTop20ByStatusOrderByCreatedAtAsc(OutboxStatus.FAILED);
        for (OutboxEvent event : failedEvents) {
            event.markPending();
        }
    }
}
