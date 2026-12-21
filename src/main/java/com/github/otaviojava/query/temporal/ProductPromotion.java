package com.github.otaviojava.query.temporal;

import jakarta.nosql.Column;
import jakarta.nosql.Entity;
import jakarta.nosql.Id;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

/**
 * A promotion for a demonstration product.
 * {@code startsOn}/{@code endsOn} define the validity period (inclusive), while
 * {@code startsAt}/{@code endsAt} define the daily availability window (never crossing midnight).
 */
@Entity
public record ProductPromotion(
        @Id UUID id,
        @Column UUID productId,
        @Column String name,
        @Column LocalDate startsOn,
        @Column LocalDate endsOn,
        @Column LocalTime startsAt,
        @Column LocalTime endsAt,
        @Column LocalDateTime createdAt,
        @Column boolean active) {
}
