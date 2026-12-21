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

/** Logical operators: AND, OR, NOT, parentheses and operator precedence. */
public class LogicalQueryApp {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();
            ProductData.populate(template);

            BigDecimal limit = new BigDecimal("500");

            run(template, "FROM Product WHERE category = :category AND active = TRUE",
                    Map.of("category", Category.MONITOR));
            run(template, "FROM Product WHERE category = :first OR category = :second",
                    Map.of("first", Category.MOUSE, "second", Category.KEYBOARD));
            run(template, "FROM Product WHERE NOT category = :category", Map.of("category", Category.ACCESSORIES));

            // AND binds tighter than OR: this reads as  MOUSE OR (MONITOR AND price >= 500)
            run(template, "FROM Product WHERE category = :first OR category = :second AND price >= :price",
                    Map.of("first", Category.MOUSE, "second", Category.MONITOR, "price", limit));

            // Parentheses change the meaning: (MOUSE OR MONITOR) AND price >= 500
            run(template, "FROM Product WHERE (category = :first OR category = :second) AND price >= :price",
                    Map.of("first", Category.MOUSE, "second", Category.MONITOR, "price", limit));

            run(template, "FROM Product WHERE NOT (category = :category OR price > :price)",
                    Map.of("category", Category.ACCESSORIES, "price", new BigDecimal("100")));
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

