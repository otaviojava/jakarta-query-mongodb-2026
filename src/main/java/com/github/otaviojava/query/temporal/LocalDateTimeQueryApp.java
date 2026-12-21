package com.github.otaviojava.query.temporal;

import com.github.otaviojava.query.Product;
import com.github.otaviojava.query.basics.ProductData;
import jakarta.enterprise.inject.se.SeContainer;
import jakarta.enterprise.inject.se.SeContainerInitializer;
import jakarta.nosql.Template;
import jakarta.nosql.TypedQuery;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * {@code LOCAL DATETIME} and {@code LocalDateTime} parameters over the existing {@link Product} catalog.
 * <p>
 * {@code LOCAL DATETIME} is resolved in the application (JVM clock and default time zone) when the
 * statement is prepared. Stored values carry no time zone, so they are compared as local date-times.
 */
public class LocalDateTimeQueryApp {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();
            ProductData.populate(template);

            System.out.println("LOCAL DATETIME resolves to " + LocalDateTime.now() + " (application clock)");

            run(template, "FROM Product WHERE createdAt <= LOCAL DATETIME", params());
            run(template, "FROM Product WHERE createdAt > LOCAL DATETIME", params());

            run(template, "FROM Product WHERE createdAt >= :moment", params("moment", LocalDateTime.of(2025, 12, 1, 0, 0)));
            run(template, "FROM Product WHERE createdAt < :moment AND active = TRUE",
                    params("moment", LocalDateTime.of(2025, 4, 1, 0, 0)));
        }
    }

    private static void run(Template template, String jcql, Map<String, Object> parameters) {
        System.out.println("\nJCQL:       " + jcql);
        if (!parameters.isEmpty()) {
            System.out.println("Parameters: " + parameters);
        }
        TypedQuery<Product> query = template.typedQuery(jcql, Product.class);
        parameters.forEach(query::bind);
        List<Product> results = query.result();
        System.out.println("Results (" + results.size() + "):");
        results.forEach(result -> System.out.println("  " + ProductData.summary(result)));
    }

    private static Map<String, Object> params(Object... keyValues) {
        Map<String, Object> parameters = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            parameters.put((String) keyValues[i], keyValues[i + 1]);
        }
        return parameters;
    }
}

