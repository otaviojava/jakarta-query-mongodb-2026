package com.github.otaviojava.query;

import jakarta.nosql.Column;
import jakarta.nosql.Entity;
import jakarta.nosql.Id;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
public record Product(
        @Id UUID id,
        @Column String name,
        @Column Category category,
        @Column BigDecimal price,
        @Column BigDecimal cost,
        @Column int stock,
        @Column int minimumStock,
        @Column LocalDateTime createdAt,
        @Column boolean active) {

    public static Product of(String name, Category category, String price, String cost,
                             int stock, int minimumStock, boolean active) {
        return new Product(UUID.randomUUID(), name, category, new BigDecimal(price),
                new BigDecimal(cost), stock, minimumStock, LocalDateTime.now(), active);
    }
}
