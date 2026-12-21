package com.github.otaviojava.query.temporal;

import com.github.otaviojava.query.Product;
import com.github.otaviojava.query.basics.ProductData;
import jakarta.enterprise.inject.se.SeContainer;
import jakarta.enterprise.inject.se.SeContainerInitializer;
import jakarta.nosql.Template;
import jakarta.nosql.TypedQuery;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Temporal ranges: fixed intervals with predictable results, and dynamic intervals whose boundaries are
 * calculated with {@code java.time} and bound as named parameters.
 * <p>
 * The relative arithmetic ({@code minusDays}, {@code plusMonths}, ...) is plain Java executed in the
 * application. It is not Jakarta Query functionality: the query only receives the resulting values.
 */
public class TemporalRangeQueryApp {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();
            ProductData.populate(template);
            PromotionData.populate(template);

            System.out.println("=== Fixed ranges (predictable results) ===");
            fixedRanges(template);

            System.out.println("\n=== Dynamic ranges (results depend on " + LocalDate.now() + ") ===");
            dynamicRanges(template);
        }
    }

    private static void fixedRanges(Template template) {
        LocalDateTime start = LocalDateTime.of(2025, 3, 20, 9, 0);
        LocalDateTime end = LocalDateTime.of(2025, 5, 12, 9, 0);

        // BETWEEN is inclusive on both boundaries: products created exactly at start and end are returned.
        runProducts(template, "FROM Product WHERE createdAt BETWEEN :start AND :end",
                params("start", start, "end", end));

        // Half-open interval [start, end): the end instant is excluded, so consecutive intervals never
        // overlap. This is the safest form for timestamps, where "end of day" has no exact value.
        runProducts(template, "FROM Product WHERE createdAt >= :start AND createdAt < :end",
                params("start", start, "end", end));

        // Parameters must have the type of the attribute (LocalDateTime for createdAt, LocalDate for
        // startsOn/endsOn): the mapping converts java.time values to the stored representation.
        // A promotion overlaps a requested period when it starts before the period ends and ends
        // after the period starts.
        String overlap = "FROM ProductPromotion WHERE startsOn <= :end AND endsOn >= :start";
        runPromotions(template, overlap, params("start", LocalDate.of(2025, 3, 15), "end", LocalDate.of(2025, 4, 15)));

        // endsOn is inclusive, so a period starting on 2025-11-30 still overlaps Black Friday...
        runPromotions(template, overlap, params("start", LocalDate.of(2025, 11, 30), "end", LocalDate.of(2025, 12, 5)));
        // ...while a period starting one day later does not.
        runPromotions(template, overlap, params("start", LocalDate.of(2025, 12, 1), "end", LocalDate.of(2025, 12, 5)));
    }

    private static void dynamicRanges(Template template) {
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = LocalDate.now();

        // Last seven days, calculated in Java.
        runProducts(template, "FROM Product WHERE createdAt >= :start AND createdAt < :end",
                params("start", now.minusDays(7), "end", now));

        // Current month as a half-open interval: first day (inclusive) to first day of next month (exclusive).
        LocalDateTime monthStart = today.withDayOfMonth(1).atStartOfDay();
        runProducts(template, "FROM Product WHERE createdAt >= :start AND createdAt < :end",
                params("start", monthStart, "end", monthStart.plusMonths(1)));

        // Promotions expiring within the next seven days (inclusive), still active.
        runPromotions(template, "FROM ProductPromotion WHERE endsOn >= :today AND endsOn <= :limit AND active = TRUE",
                params("today", today, "limit", today.plusDays(7)));
    }

    private static void runProducts(Template template, String jcql, Map<String, Object> parameters) {
        run(template, Product.class, ProductData::summary, jcql, parameters);
    }

    private static void runPromotions(Template template, String jcql, Map<String, Object> parameters) {
        run(template, ProductPromotion.class, PromotionData::summary, jcql, parameters);
    }

    private static <T> void run(Template template, Class<T> type, Function<T, String> summary, String jcql,
                                Map<String, Object> parameters) {
        System.out.println("\nJCQL:       " + jcql);
        System.out.println("Parameters: " + parameters);
        TypedQuery<T> query = template.typedQuery(jcql, type);
        parameters.forEach(query::bind);
        List<T> results = query.result();
        System.out.println("Results (" + results.size() + "):");
        results.forEach(result -> System.out.println("  " + summary.apply(result)));
    }

    private static Map<String, Object> params(Object... keyValues) {
        Map<String, Object> parameters = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            parameters.put((String) keyValues[i], keyValues[i + 1]);
        }
        return parameters;
    }
}
