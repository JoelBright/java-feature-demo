package com.example.common.event;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class OrderCreatedEventSchemaContractTest {

    private final ObjectMapper objectMapper = new ObjectMapper()
            .findAndRegisterModules()
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Test
    void shouldSerializeOrderCreatedEventThatMatchesPublishedSchema() throws Exception {
        OrderCreatedEvent event = new OrderCreatedEvent(
                "ord-1001",
                "cust-101",
                new BigDecimal("1997.00"),
                "CARD",
                List.of(
                        new OrderLineEvent("SKU-LAPTOP", 1, new BigDecimal("1499.00"), new BigDecimal("1499.00")),
                        new OrderLineEvent("SKU-HEADPHONES", 2, new BigDecimal("249.00"), new BigDecimal("498.00"))
                ),
                Instant.parse("2026-05-26T18:30:00Z")
        );

        JsonNode payload = objectMapper.valueToTree(event);
        Set<ValidationMessage> errors = loadSchema().validate(payload);

        assertThat(errors).isEmpty();
        assertThat(payload.get("items").size()).isEqualTo(2);
    }

    @Test
    void shouldRejectPayloadsThatDriftFromSchema() throws Exception {
        JsonNode invalidPayload = objectMapper.readTree("""
                {
                  "orderId": "ord-1002",
                  "customerId": "cust-102",
                  "totalAmount": 1499.00,
                  "paymentMethod": "CARD",
                  "items": [
                    {
                      "productId": "SKU-LAPTOP",
                      "quantity": 0,
                      "unitPrice": 1499.00,
                      "lineTotal": 1499.00
                    }
                  ],
                  "createdAt": "not-a-date"
                }
                """);

        Set<ValidationMessage> errors = loadSchema().validate(invalidPayload);

        assertThat(errors).isNotEmpty();
        assertThat(errors.stream().map(ValidationMessage::getMessage).toList().toString())
                .contains("minimum")
                .contains("date-time");
    }

    private JsonSchema loadSchema() throws Exception {
        try (InputStream schemaStream = getClass().getResourceAsStream("/schemas/order-created-event.schema.json")) {
            assertThat(schemaStream).isNotNull();
            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
            SchemaValidatorsConfig config = SchemaValidatorsConfig.builder()
                    .formatAssertionsEnabled(true)
                    .build();
            return factory.getSchema(schemaStream, config);
        }
    }
}
