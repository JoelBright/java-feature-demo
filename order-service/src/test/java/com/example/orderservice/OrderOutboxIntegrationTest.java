package com.example.orderservice;

import com.example.common.event.OrderCreatedEvent;
import com.example.orderservice.dto.OrderItemRequest;
import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.entity.OutboxStatus;
import com.example.orderservice.repository.OutboxEventRepository;
import com.example.orderservice.service.OrderService;
import com.example.orderservice.service.OutboxPublisher;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "management.tracing.sampling.probability=0",
        "application.outbox.scheduling.enabled=false",
        "application.outbox.publish-delay-ms=250",
        "application.outbox.retry-delay-ms=5000"
})
@Testcontainers(disabledWithoutDocker = true)
class OrderOutboxIntegrationTest {

    private static TimeZone originalTimeZone;

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("order_test")
            .withUsername("test")
            .withPassword("test");

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.6.1"));

    @BeforeAll
    static void forceUtcTimezone() {
        originalTimeZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterAll
    static void restoreTimezone() {
        TimeZone.setDefault(originalTimeZone);
    }

    @DynamicPropertySource
    static void containerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @Autowired
    private OrderService orderService;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private OutboxPublisher outboxPublisher;

    @Test
    void shouldPersistAndPublishOrderCreatedEvent() {
        OrderResponse response = orderService.placeOrder(new OrderRequest(
                "tc-order-user",
                "CARD",
                List.of(new OrderItemRequest("SKU-HEADPHONES", 1))
        )).join();

        outboxPublisher.publishPendingEvents();

        Awaitility.await()
                .atMost(10, TimeUnit.SECONDS)
                .untilAsserted(() -> assertThat(outboxEventRepository.findAll())
                        .anyMatch(event -> event.getAggregateId().equals(response.orderId())
                                && event.getStatus() == OutboxStatus.PUBLISHED));

        ConsumerRecord<String, OrderCreatedEvent> record = consumeOneOrderCreatedEvent();
        assertThat(record.key()).isEqualTo(response.orderId());
        assertThat(record.value().orderId()).isEqualTo(response.orderId());
        assertThat(record.value().customerId()).isEqualTo("tc-order-user");
        assertThat(record.value().items()).hasSize(1);
    }

    private ConsumerRecord<String, OrderCreatedEvent> consumeOneOrderCreatedEvent() {
        Map<String, Object> consumerProps = new HashMap<>();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, "order-outbox-test");
        consumerProps.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "true");
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        JsonDeserializer<OrderCreatedEvent> jsonDeserializer = new JsonDeserializer<>(OrderCreatedEvent.class);
        jsonDeserializer.addTrustedPackages("com.example.common.event");

        ConsumerFactory<String, OrderCreatedEvent> consumerFactory = new DefaultKafkaConsumerFactory<>(
                consumerProps,
                new StringDeserializer(),
                jsonDeserializer
        );

        try (var consumer = consumerFactory.createConsumer()) {
            consumer.subscribe(List.of("order-created"));

            long timeoutAt = System.nanoTime() + Duration.ofSeconds(10).toNanos();
            while (System.nanoTime() < timeoutAt) {
                var records = consumer.poll(Duration.ofMillis(250));
                for (ConsumerRecord<String, OrderCreatedEvent> record : records) {
                    if ("order-created".equals(record.topic())) {
                        return record;
                    }
                }
            }

            throw new AssertionError("Timed out waiting for an order-created Kafka record");
        }
    }
}
