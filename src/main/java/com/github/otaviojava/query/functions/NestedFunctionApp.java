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

/** Composing functions, operators and predicates, and comparing simple against composed expressions. */
public class NestedFunctionApp {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();
            ProductData.populate(template);

            // Simple expression: LEFT is case-sensitive, so a lowercase prefix finds nothing.
            run(template, "FROM Product WHERE LEFT(name, 8) = :prefix", params("prefix", "wireless"));

            // Composed expression: the database normalizes the case before comparing.
            // Without it, the application would have to load every product and filter it.
            run(template, "FROM Product WHERE LOWER(LEFT(name, 8)) = :prefix", params("prefix", "wireless"));

            run(template, "FROM Product WHERE LENGTH(UPPER(name)) > :length", params("length", 20));

            // Parameter-side function (application side) next to an attribute-side function (database side).
            run(template, "FROM Product WHERE LOWER(name) = LOWER(:name)", params("name", "LAPTOP STAND"));

            run(template, "FROM Product WHERE ABS(price - cost) > :margin", params("margin", new BigDecimal("50")));

            // Functions, operators and predicates in one condition.
            run(template, "FROM Product WHERE LOWER(RIGHT(name, 7)) = :suffix AND ABS(price - cost) > :margin AND stock > 0",
                    params("suffix", "monitor", "margin", new BigDecimal("170")));
            run(template, "FROM Product WHERE LENGTH(name) - LENGTH(category) > :difference", params("difference", 10));
            run(template, "FROM Product WHERE LOWER(name || ' ' || category) LIKE :pattern", params("pattern", "%usb-c%"));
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

    private static Map<String, Object> params(Object... keyValues) {
        Map<String, Object> parameters = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            parameters.put((String) keyValues[i], keyValues[i + 1]);
        }
        return parameters;
    }
}
