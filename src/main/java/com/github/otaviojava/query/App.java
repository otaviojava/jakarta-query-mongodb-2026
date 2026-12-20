package com.github.otaviojava.query;

import jakarta.enterprise.inject.se.SeContainer;
import jakarta.enterprise.inject.se.SeContainerInitializer;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class App {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            ProductRepository repository = container.select(ProductRepository.class).get();

            Product keyboard = new Product("Mechanical Keyboard", "Electronics",
                    new BigDecimal("149.90"), new BigDecimal("89.50"),
                    25, 5, LocalDateTime.now());

            Product saved = repository.save(keyboard);
            System.out.println("Saved:     " + saved);

            repository.findById(saved.getId())
                    .ifPresentOrElse(
                            product -> System.out.println("Retrieved: " + product),
                            () -> System.out.println("Product not found: " + saved.getId()));
        }
    }
}
