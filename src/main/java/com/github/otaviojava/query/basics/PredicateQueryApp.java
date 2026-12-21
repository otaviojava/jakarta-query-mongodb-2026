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

/** Predicates: BETWEEN, IN, LIKE, IS NULL and IS NOT NULL. */
public class PredicateQueryApp {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();
            ProductData.populate(template);

            // BETWEEN is inclusive: 100.00 and 500.00 are both returned
            run(template, "FROM Product WHERE price BETWEEN :min AND :max",
                    Map.of("min", new BigDecimal("100"), "max", new BigDecimal("500")));

            run(template, "FROM Product WHERE category IN :categories",
                    Map.of("categories", List.of(Category.MOUSE, Category.HEADPHONES)));

            run(template, "FROM Product WHERE name LIKE :pattern", Map.of("pattern", "Wireless%"));
            run(template, "FROM Product WHERE name LIKE :pattern", Map.of("pattern", "%Monitor"));

            // cost is optional: some products do not have it
            run(template, "FROM Product WHERE cost IS NULL", Map.of());
            run(template, "FROM Product WHERE cost IS NOT NULL AND category = :category",
                    Map.of("category", Category.HEADPHONES));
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

