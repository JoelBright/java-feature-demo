package com.example.productservice;

import com.example.productservice.dto.ProductRequest;
import com.example.productservice.dto.ProductResponse;
import com.example.productservice.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.interceptor.SimpleKey;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "management.tracing.sampling.probability=0",
        "spring.main.lazy-initialization=true",
        "logging.level.io.lettuce.core.protocol.ConnectionWatchdog=ERROR"
})
@Testcontainers(disabledWithoutDocker = true)
class ProductServiceRedisIntegrationTest {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:7")
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void redisProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
    }

    @Autowired
    private ProductService productService;

    @Autowired
    private CacheManager cacheManager;

    @Test
    void shouldCacheAndEvictHotProducts() {
        List<ProductResponse> initialHotProducts = productService.findHotProducts();

        Cache hotProductsCache = cacheManager.getCache("hotProducts");
        assertThat(hotProductsCache).isNotNull();
        assertThat(hotProductsCache.get(SimpleKey.EMPTY)).isNotNull();
        assertThat(initialHotProducts).extracting(ProductResponse::name).contains("Gaming Laptop");

        productService.createProduct(new ProductRequest("Premium Monitor", "electronics", 1799.0));

        List<ProductResponse> refreshedHotProducts = productService.findHotProducts();
        assertThat(refreshedHotProducts).extracting(ProductResponse::name).contains("Premium Monitor");
    }
}
