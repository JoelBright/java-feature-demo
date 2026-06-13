package com.example.productservice.service;

import com.example.productservice.dto.ProductRequest;
import com.example.productservice.dto.ProductResponse;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ProductService {

    private final Map<String, ProductResponse> products = new ConcurrentHashMap<>();

    public ProductService() {
        seedProducts();
    }

    @Cacheable(cacheNames = "productsByFilter", key = "T(java.lang.String).valueOf(#category) + ':' + T(java.lang.String).valueOf(#minPrice) + ':' + T(java.lang.String).valueOf(#maxPrice)")
    public List<ProductResponse> findProducts(String category, Double minPrice, Double maxPrice) {
        return products.values().stream()
                .filter(product -> category == null || product.category().equalsIgnoreCase(category))
                .filter(product -> minPrice == null || product.price() >= minPrice)
                .filter(product -> maxPrice == null || product.price() <= maxPrice)
                .sorted(Comparator.comparing(ProductResponse::price))
                .toList();
    }

    @Cacheable(cacheNames = "productById", key = "#id")
    public ProductResponse findById(String id) {
        return products.get(id);
    }

    @Cacheable(cacheNames = "hotProducts")
    public List<ProductResponse> findHotProducts() {
        return products.values().stream()
                .filter(ProductResponse::hotProduct)
                .sorted(Comparator.comparing(ProductResponse::price).reversed())
                .limit(5)
                .toList();
    }

    @CacheEvict(cacheNames = {"productsByFilter", "hotProducts"}, allEntries = true)
    public ProductResponse createProduct(ProductRequest request) {
        ProductResponse response = new ProductResponse(
                UUID.randomUUID().toString(),
                request.name(),
                request.category(),
                request.price(),
                request.price() > 1000
        );
        products.put(response.id(), response);
        return response;
    }

    private void seedProducts() {
        createProduct(new ProductRequest("Gaming Laptop", "electronics", 1499.0));
        createProduct(new ProductRequest("Noise Cancelling Headphones", "electronics", 249.0));
        createProduct(new ProductRequest("Standing Desk", "furniture", 599.0));
    }
}
