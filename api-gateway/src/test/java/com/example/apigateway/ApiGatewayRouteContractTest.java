package com.example.apigateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionLocator;

import java.util.Map;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "management.tracing.sampling.probability=0")
class ApiGatewayRouteContractTest {

    @Autowired
    private RouteDefinitionLocator routeDefinitionLocator;

    @Test
    void shouldExposeExpectedGatewayRouteContracts() {
        Map<String, RouteDefinition> routesById = routeDefinitionLocator.getRouteDefinitions()
                .collectMap(RouteDefinition::getId, Function.identity())
                .block();

        assertThat(routesById)
                .isNotNull()
                .hasSize(6)
                .containsKeys(
                        "auth-service",
                        "product-service",
                        "inventory-service",
                        "order-service",
                        "notification-service",
                        "analytics-service"
                );

        assertPath(routesById, "auth-service", "/api/v1/auth/**");
        assertPath(routesById, "product-service", "/api/v1/products/**");
        assertPath(routesById, "inventory-service", "/api/v1/inventory/**");
        assertPath(routesById, "order-service", "/api/v1/orders/**");
        assertPath(routesById, "notification-service", "/api/v1/notifications/**");
        assertPath(routesById, "analytics-service", "/api/v1/analytics/**");
    }

    private static void assertPath(Map<String, RouteDefinition> routesById, String routeId, String expectedPath) {
        RouteDefinition routeDefinition = routesById.get(routeId);
        assertThat(routeDefinition.getPredicates()).hasSize(1);
        assertThat(routeDefinition.getPredicates().getFirst().getName()).isEqualTo("Path");
        assertThat(routeDefinition.getPredicates().getFirst().getArgs()).containsValue(expectedPath);
    }
}
