package com.github.otaviojava.query.functions;

import com.github.otaviojava.query.Product;
import com.github.otaviojava.query.basics.ProductData;
import jakarta.enterprise.inject.se.SeContainer;
import jakarta.enterprise.inject.se.SeContainerInitializer;
import jakarta.nosql.Template;
import jakarta.nosql.TypedQuery;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** String concatenation with the || operator, combined with equality and LIKE. */
public class StringExpressionApp {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();
            ProductData.populate(template);

            // Literals and attributes
            run(template, "FROM Product WHERE name || ' ' || category = 'Laptop Stand ACCESSORIES'", params());

            // Parameters
            run(template, "FROM Product WHERE name || ' - ' || category = :label", params("label", "USB-C Hub - ACCESSORIES"));

            // Concatenation combined with LIKE
            run(template, "FROM Product WHERE name || ' - ' || category LIKE :pattern", params("pattern", "%- MONITOR"));

            // Concatenation inside a function
            run(template, "FROM Product WHERE LOWER(name || ' ' || category) = :label", params("label", "laptop stand accessories"));

            // Limitation: CONCAT is not part of this grammar; use ||.
            unsupported(template, "FROM Product WHERE CONCAT(name, ' ', category) = 'Laptop Stand ACCESSORIES'");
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

    /** Reports a query the current implementation rejects, instead of emulating it in Java. */
    private static void unsupported(Template template, String jcql) {
        System.out.println("\nJCQL:       " + jcql);
        try {
            template.typedQuery(jcql, Product.class).result();
            System.out.println("Supported.");
        } catch (RuntimeException e) {
            String message = String.valueOf(e.getMessage()).split("\n")[0];
            System.out.println("Not supported by Eclipse JNoSQL 2.0.0-M2 + MongoDB: " + message);
        }
    }

    private static Map<String, Object> params(Object... keyValues) {
        Map<String, Object> parameters = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            parameters.put((String) keyValues[i], keyValues[i + 1]);
        }
        return parameters;
    }
}
