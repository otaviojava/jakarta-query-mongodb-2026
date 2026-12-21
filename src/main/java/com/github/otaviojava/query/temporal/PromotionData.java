package com.github.otaviojava.query.temporal;

import com.github.otaviojava.query.basics.ProductData;
import jakarta.nosql.Template;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/**
 * Eight demonstration promotions with fixed ids. Expired promotions use fixed dates, so
 * parameter-based examples are predictable; the other ones are relative to the current date, so
 * examples using {@code LOCAL DATE} always have something to return. Running {@link #populate(Template)}
 * repeatedly upserts by id: no duplicates and no unrelated documents are touched.
 */
public final class PromotionData {

    private PromotionData() {
    }

    public static List<ProductPromotion> promotions() {
        LocalDate today = LocalDate.now();
        List<UUID> products = ProductData.ids();
        return List.of(
                // expired, morning
                promotion(1, products.get(1), "Spring Clearance", LocalDate.of(2025, 3, 1), LocalDate.of(2025, 3, 31),
                        "09:00", "11:59", LocalDateTime.of(2025, 2, 20, 10, 0), true),
                // expired, all day
                promotion(2, products.get(3), "Black Friday 2025", LocalDate.of(2025, 11, 24), LocalDate.of(2025, 11, 30),
                        "08:00", "20:00", LocalDateTime.of(2025, 11, 1, 10, 0), true),
                // current, morning
                promotion(3, products.get(5), "Morning Coffee Deal", today.minusDays(10), today.plusDays(20),
                        "06:00", "11:59", LocalDateTime.of(2026, 11, 1, 10, 0), true),
                // current, afternoon
                promotion(4, products.get(6), "Afternoon Boost", today.minusDays(3), today.plusDays(3),
                        "12:00", "17:59", LocalDateTime.of(2026, 12, 1, 10, 0), true),
                // current, evening
                promotion(5, products.get(7), "Evening Flash Sale", today.minusDays(1), today.plusDays(30),
                        "18:00", "22:59", LocalDateTime.of(2026, 12, 10, 10, 0), true),
                // current, expiring within seven days
                promotion(6, products.get(8), "Last Chance Week", today.minusDays(20), today.plusDays(5),
                        "09:00", "18:00", LocalDateTime.of(2026, 11, 20, 10, 0), true),
                // future
                promotion(7, products.get(9), "Next Month Launch", today.plusDays(14), today.plusDays(28),
                        "10:00", "16:00", LocalDateTime.of(2026, 12, 15, 10, 0), true),
                // current period and hours, but inactive
                promotion(8, products.get(10), "Paused Promotion", today.minusDays(5), today.plusDays(5),
                        "09:00", "17:00", LocalDateTime.of(2026, 12, 5, 10, 0), false));
    }

    public static String summary(ProductPromotion promotion) {
        return String.format("%-20s %s..%s  %s-%s  created=%s active=%s",
                promotion.name(), promotion.startsOn(), promotion.endsOn(), promotion.startsAt(),
                promotion.endsAt(), promotion.createdAt(), promotion.active());
    }

    public static void populate(Template template) {
        for (ProductPromotion promotion : promotions()) {
            if (template.find(ProductPromotion.class, promotion.id()).isPresent()) {
                template.update(promotion);
            } else {
                template.insert(promotion);
            }
        }
    }

    private static ProductPromotion promotion(int number, UUID productId, String name, LocalDate startsOn,
                                              LocalDate endsOn, String startsAt, String endsAt,
                                              LocalDateTime createdAt, boolean active) {
        UUID id = UUID.fromString("10000000-0000-0000-0000-%012d".formatted(number));
        return new ProductPromotion(id, productId, name, startsOn, endsOn,
                LocalTime.parse(startsAt), LocalTime.parse(endsAt), createdAt, active);
    }
}
