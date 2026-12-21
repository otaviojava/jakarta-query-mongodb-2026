package com.github.otaviojava.query.basics;

import com.github.otaviojava.query.Category;
import com.github.otaviojava.query.Product;
import jakarta.enterprise.inject.se.SeContainer;
import jakarta.enterprise.inject.se.SeContainerInitializer;
import jakarta.nosql.Template;
import jakarta.nosql.TypedQuery;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Ordering by one or more attributes and limiting the number of results. */
public class SortingQueryApp {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();
            ProductData.populate(template);

            run(template, "FROM Product ORDER BY price ASC", Map.of());
            run(template, "FROM Product ORDER BY price DESC", Map.of());
            run(template, "FROM Product ORDER BY category ASC, price DESC", Map.of());

            // Eclipse JNoSQL 2.0.0-M2 has no LIMIT clause in the query string:
            // the limit is applied to the stream returned by the Template.
            String jcql = "FROM Product WHERE active = TRUE ORDER BY price DESC";
            System.out.println("\nJCQL:       " + jcql);
            System.out.println("Execution:  stream().limit(3)");
            System.out.println("Results (3):");
            template.typedQuery(jcql, Product.class).stream().limit(3)
                    .forEach(product -> System.out.println("  " + ProductData.summary(product)));
        }
    }

    private static void run(Template template, String jcql, Map<String, Object> parameters) {
        System.out.println("\nJCQL:       " + jcql);
        if (!parameters.isEmpty()) {
            System.out.println("Parameters: " + parameters);
        }
        TypedQuery<Product> query = template.typedQuery(jcql, Product.class);
        parameters.forEach(query::bind);
        List<Product> products = query.result();
        System.out.println("Results (" + products.size() + "):");
        products.forEach(product -> System.out.println("  " + ProductData.summary(product)));
    }
}

