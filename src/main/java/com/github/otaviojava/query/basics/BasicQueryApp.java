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

/** Selecting products, filtering by an attribute and binding named parameters. */
public class BasicQueryApp {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();
            ProductData.populate(template);

            // Select everything
            run(template, "FROM Product", Map.of());

            // Filter by an attribute using a literal
            run(template, "FROM Product WHERE name = 'Laptop Stand'", Map.of());

            // Named parameters keep values out of the query text
            run(template, "FROM Product WHERE category = :category", Map.of("category", Category.MONITOR));
            run(template, "FROM Product WHERE category = :category AND price > :price",
                    Map.of("category", Category.HEADPHONES, "price", new BigDecimal("100")));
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

