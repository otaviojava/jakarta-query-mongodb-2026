package com.github.otaviojava.query.temporal;

import jakarta.enterprise.inject.se.SeContainer;
import jakarta.enterprise.inject.se.SeContainerInitializer;
import jakarta.nosql.Template;
import jakarta.nosql.TypedQuery;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * {@code LOCAL DATE} and {@code LocalDate} parameters.
 * <p>
 * {@code LOCAL DATE} is resolved by Eclipse JNoSQL in the application, from the JVM clock and default
 * time zone, when the statement is prepared. MongoDB receives a plain date value and never evaluates
 * the expression, so the application and database clocks are never compared.
 */
public class LocalDateQueryApp {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();
            PromotionData.populate(template);

            System.out.println("LOCAL DATE resolves to " + LocalDate.now() + " (application clock)");

            run(template, "FROM ProductPromotion WHERE startsOn <= LOCAL DATE", params());
            run(template, "FROM ProductPromotion WHERE endsOn < LOCAL DATE", params());

            // Valid today: the period is inclusive on both ends.
            run(template, "FROM ProductPromotion WHERE startsOn <= LOCAL DATE AND endsOn >= LOCAL DATE AND active = TRUE",
                    params());

            // A LocalDate parameter must match the attribute type: it is the deterministic alternative.
            run(template, "FROM ProductPromotion WHERE startsOn = :day", params("day", LocalDate.of(2025, 3, 1)));
            run(template, "FROM ProductPromotion WHERE startsOn <= :day AND endsOn >= :day AND active = TRUE",
                    params("day", LocalDate.of(2025, 11, 27)));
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

