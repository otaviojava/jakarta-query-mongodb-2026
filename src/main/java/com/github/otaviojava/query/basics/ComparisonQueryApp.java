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

/** Comparison operators: =, <>, >, >=, <, <= and boolean literals. */
public class ComparisonQueryApp {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();
            ProductData.populate(template);

            BigDecimal hundred = new BigDecimal("100");

            run(template, "FROM Product WHERE category = :category", Map.of("category", Category.KEYBOARD));
            run(template, "FROM Product WHERE category <> :category", Map.of("category", Category.ACCESSORIES));

            // 100.00 sits exactly on the boundary: compare > with >= and < with <=
            run(template, "FROM Product WHERE price > :price", Map.of("price", hundred));
            run(template, "FROM Product WHERE price >= :price", Map.of("price", hundred));
            run(template, "FROM Product WHERE price < :price", Map.of("price", hundred));
            run(template, "FROM Product WHERE price <= :price", Map.of("price", hundred));

            run(template, "FROM Product WHERE stock = :stock", Map.of("stock", 0));
            run(template, "FROM Product WHERE active = TRUE", Map.of());
            run(template, "FROM Product WHERE active = FALSE", Map.of());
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

