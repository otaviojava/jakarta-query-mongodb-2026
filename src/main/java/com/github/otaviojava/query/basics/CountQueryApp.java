package com.github.otaviojava.query.basics;

import com.github.otaviojava.query.Category;
import jakarta.enterprise.inject.se.SeContainer;
import jakarta.enterprise.inject.se.SeContainerInitializer;
import jakarta.nosql.Query;
import jakarta.nosql.Template;

import java.math.BigDecimal;
import java.util.Map;

/** Counting products with SELECT COUNT(this). */
public class CountQueryApp {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();
            ProductData.populate(template);

            count(template, "SELECT COUNT(this) FROM Product", Map.of());
            count(template, "SELECT COUNT(this) FROM Product WHERE active = TRUE", Map.of());
            count(template, "SELECT COUNT(this) FROM Product WHERE category = :category",
                    Map.of("category", Category.MONITOR));
            count(template, "SELECT COUNT(this) FROM Product WHERE category = :category AND price >= :price",
                    Map.of("category", Category.HEADPHONES, "price", new BigDecimal("100")));
            count(template, "SELECT COUNT(this) FROM Product WHERE active = :active AND stock = :stock",
                    Map.of("active", false, "stock", 0));
        }
    }

    private static void count(Template template, String jcql, Map<String, Object> parameters) {
        System.out.println("\nJCQL:       " + jcql);
        if (!parameters.isEmpty()) {
            System.out.println("Parameters: " + parameters);
        }
        Query query = template.query(jcql);
        parameters.forEach(query::bind);
        Object total = query.singleResult().orElseThrow();
        System.out.println("Count:      " + total);
    }
}
