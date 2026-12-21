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

/** String functions: LOWER, UPPER, LENGTH, LEFT and RIGHT on literals, parameters and attributes. */
public class StringFunctionApp {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();
            ProductData.populate(template);

            // Case-normalized comparison: the function is applied to the attribute (database side).
            run(template, "FROM Product WHERE LOWER(name) = 'laptop stand'", params());
            run(template, "FROM Product WHERE LOWER(name) = :name", params("name", "laptop stand"));

            // The right-hand function is applied to the parameter (application side), so the
            // caller may pass any casing.
            run(template, "FROM Product WHERE LOWER(name) = LOWER(:name)", params("name", "LAPTOP STAND"));
            run(template, "FROM Product WHERE UPPER(name) = UPPER(:name)", params("name", "usb-c hub"));

            // Name length
            run(template, "FROM Product WHERE LENGTH(name) > :length", params("length", 20));
            run(template, "FROM Product WHERE LENGTH(name) = :length", params("length", 12));

            // Prefix and suffix comparisons
            run(template, "FROM Product WHERE LEFT(name, 8) = :prefix", params("prefix", "Wireless"));
            run(template, "FROM Product WHERE LEFT(name, :size) = :prefix", params("size", 5, "prefix", "USB-C"));
            run(template, "FROM Product WHERE RIGHT(name, 7) = :suffix", params("suffix", "Monitor"));

            // Limitation: a function over a literal cannot be the left operand.
            unsupported(template, "FROM Product WHERE LOWER('ABC') = 'abc'");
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
