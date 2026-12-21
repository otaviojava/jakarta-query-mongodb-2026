package com.github.otaviojava.query.temporal;

import jakarta.enterprise.inject.se.SeContainer;
import jakarta.enterprise.inject.se.SeContainerInitializer;
import jakarta.nosql.Template;
import jakarta.nosql.TypedQuery;

import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * {@code LOCAL TIME} and {@code LocalTime} parameters, used to filter the daily availability window.
 * <p>
 * Like {@code LOCAL DATE}, {@code LOCAL TIME} is resolved in the application (JVM clock and default time
 * zone) before the query reaches MongoDB, so results using it depend on the moment of execution.
 */
public class LocalTimeQueryApp {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();
            PromotionData.populate(template);

            System.out.println("LOCAL TIME resolves to " + LocalTime.now() + " (application clock)");

            run(template, "FROM ProductPromotion WHERE startsAt <= LOCAL TIME", params());

            // Available right now: the daily window is inclusive on both ends.
            run(template, "FROM ProductPromotion WHERE startsAt <= LOCAL TIME AND endsAt >= LOCAL TIME", params());

            // Fixed times give predictable results: morning, afternoon and evening windows.
            for (LocalTime time : List.of(LocalTime.of(9, 30), LocalTime.of(14, 0), LocalTime.of(19, 0))) {
                run(template, "FROM ProductPromotion WHERE startsAt <= :clock AND endsAt >= :clock",
                        params("clock", time));
            }

            run(template, "FROM ProductPromotion WHERE startsAt <= :clock AND endsAt >= :clock AND active = TRUE",
                    params("clock", LocalTime.of(9, 30)));
        }
    }

    private static void run(Template template, String jcql, Map<String, Object> parameters) {
        System.out.println("\nJCQL:       " + jcql);
        if (!parameters.isEmpty()) {
            System.out.println("Parameters: " + parameters);
        }
        TypedQuery<ProductPromotion> query = template.typedQuery(jcql, ProductPromotion.class);
        parameters.forEach(query::bind);
        List<ProductPromotion> results = query.result();
        System.out.println("Results (" + results.size() + "):");
        results.forEach(result -> System.out.println("  " + PromotionData.summary(result)));
    }

    private static Map<String, Object> params(Object... keyValues) {
        Map<String, Object> parameters = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            parameters.put((String) keyValues[i], keyValues[i + 1]);
        }
        return parameters;
    }
}

