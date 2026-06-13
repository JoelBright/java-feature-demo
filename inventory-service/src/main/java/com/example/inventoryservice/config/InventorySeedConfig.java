package com.example.inventoryservice.config;

import com.example.inventoryservice.entity.InventoryItem;
import com.example.inventoryservice.repository.InventoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InventorySeedConfig {

    @Bean
    CommandLineRunner inventorySeeder(InventoryRepository inventoryRepository) {
        return args -> {
            if (inventoryRepository.count() > 0) {
                return;
            }
            inventoryRepository.save(new InventoryItem("SKU-LAPTOP", 5, 0));
            inventoryRepository.save(new InventoryItem("SKU-HEADPHONES", 25, 0));
            inventoryRepository.save(new InventoryItem("SKU-DESK", 10, 0));
        };
    }
}
