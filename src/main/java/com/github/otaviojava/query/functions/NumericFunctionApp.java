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

/** Numeric functions: ABS on literals, parameters and attributes, plus the numeric functions this implementation does not support. */
public class NumericFunctionApp {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();
            ProductData.populate(template);

            // ABS on a literal and on a bound parameter. These are evaluated by the application
            // before the query is sent, so they must appear on the right-hand side.
            run(template, "FROM Product WHERE price = ABS(-100)", params());
            run(template, "FROM Product WHERE price = ABS(:value)", params("value", new BigDecimal("-100")));

            // ABS on entity attributes is translated into a MongoDB expression.
            run(template, "FROM Product WHERE ABS(price) > :price", params("price", new BigDecimal("400")));
            run(template, "FROM Product WHERE ABS(stock - minimumStock) > :difference", params("difference", 20));

            // ABS combined with a comparison: stock within a tolerance of the minimum.
            run(template, "FROM Product WHERE ABS(stock - minimumStock) <= :tolerance", params("tolerance", 2));

            // A function on each side: attribute-based on the left, parameter-based on the right.
            run(template, "FROM Product WHERE ABS(price - cost) > ABS(:margin)", params("margin", new BigDecimal("-100")));

            // Limitations: a function over a literal or parameter cannot be the left operand.
            unsupported(template, "FROM Product WHERE ABS(-50) = 50");
            unsupported(template, "FROM Product WHERE ABS(:value) = 50");

            // Numeric functions of the Jakarta Query specification missing from this grammar.
            unsupported(template, "FROM Product WHERE MOD(stock, 2) = 0");
            unsupported(template, "FROM Product WHERE SQRT(stock) > 3");
            unsupported(template, "FROM Product WHERE POWER(stock, 2) > 100");
            unsupported(template, "FROM Product WHERE ROUND(price) = 100");
            unsupported(template, "FROM Product WHERE FLOOR(price) = 99");
            unsupported(template, "FROM Product WHERE CEILING(price) = 100");
            unsupported(template, "FROM Product WHERE EXP(stock) > 1");
            unsupported(template, "FROM Product WHERE LN(stock) > 1");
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
