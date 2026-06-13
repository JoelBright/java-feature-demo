package com.example.inventoryservice;

import com.example.inventoryservice.entity.InventoryItem;
import com.example.inventoryservice.repository.InventoryRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.TimeZone;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(properties = {
        "management.tracing.sampling.probability=0",
        "spring.main.lazy-initialization=true"
})
@Testcontainers(disabledWithoutDocker = true)
class InventoryOptimisticLockingIntegrationTest {

    private static TimeZone originalTimeZone;

    static {
        originalTimeZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("inventory_test")
            .withUsername("test")
            .withPassword("test");

    @AfterAll
    static void restoreTimezone() {
        TimeZone.setDefault(originalTimeZone);
    }

    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> postgres.getJdbcUrl() + "&options=-c%20TimeZone=UTC");
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.properties.hibernate.jdbc.time_zone", () -> "UTC");
    }

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldRejectStaleInventoryUpdateWithOptimisticLocking() {
        InventoryItem firstCopy = inventoryRepository.findByProductId("SKU-LAPTOP").orElseThrow();
        entityManager.detach(firstCopy);

        InventoryItem secondCopy = inventoryRepository.findByProductId("SKU-LAPTOP").orElseThrow();
        entityManager.detach(secondCopy);

        firstCopy.reserve(1);
        InventoryItem saved = inventoryRepository.saveAndFlush(firstCopy);
        assertThat(saved.getVersion()).isGreaterThanOrEqualTo(1);

        secondCopy.reserve(1);
        assertThrows(ObjectOptimisticLockingFailureException.class, () -> inventoryRepository.saveAndFlush(secondCopy));
    }
}
