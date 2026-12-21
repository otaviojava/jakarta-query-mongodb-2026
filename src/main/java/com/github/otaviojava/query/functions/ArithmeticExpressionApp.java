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

/** Arithmetic expressions: + - * /, unary operators, parentheses, precedence, nulls and division by zero. */
public class ArithmeticExpressionApp {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();
            ProductData.populate(template);

            // Margin: price minus cost. Products without a cost are never returned by this comparison.
            run(template, "FROM Product WHERE price - cost > :margin", params("margin", new BigDecimal("50")));

            // Inventory value: price times stock.
            run(template, "FROM Product WHERE price * stock > :inventoryValue", params("inventoryValue", new BigDecimal("3000")));

            // Adjusted price: price plus an additional cost, compared against a limit.
            run(template, "FROM Product WHERE price + :additionalCost > :limit",
                    params("additionalCost", new BigDecimal("10"), "limit", new BigDecimal("500")));
            run(template, "FROM Product WHERE price / :divisor > :limit",
                    params("divisor", new BigDecimal("2"), "limit", new BigDecimal("200")));

            // Total profit potential: (price - cost) * stock
            run(template, "FROM Product WHERE (price - cost) * stock > :profit", params("profit", new BigDecimal("1000")));

            // Unary minus
            run(template, "FROM Product WHERE -price < :negativeLimit", params("negativeLimit", new BigDecimal("-400")));

            // Precedence: * binds tighter than +, parentheses override it.
            run(template, "FROM Product WHERE price + 10 * 2 > :limit", params("limit", new BigDecimal("120")));
            run(template, "FROM Product WHERE (price + 10) * 2 > :limit", params("limit", new BigDecimal("120")));

            // Precision: Decimal128 compares by value, so 40 and 40.00 are the same margin.
            run(template, "FROM Product WHERE price - cost = :margin", params("margin", new BigDecimal("40")));
            run(template, "FROM Product WHERE price - cost = :margin", params("margin", new BigDecimal("40.00")));

            // Nulls: price - cost is null when cost is null, and null never satisfies <=.
            // NOT (...) returns them; state the intent explicitly with IS NULL / IS NOT NULL.
            run(template, "FROM Product WHERE price - cost <= :margin", params("margin", new BigDecimal("50")));
            run(template, "FROM Product WHERE NOT price - cost > :margin", params("margin", new BigDecimal("50")));
            run(template, "FROM Product WHERE cost IS NULL OR price - cost <= :margin", params("margin", new BigDecimal("50")));

            // Division by zero is rejected by the MongoDB integration instead of returning a result.
            divideBy(template, new BigDecimal("2"));
            divideBy(template, BigDecimal.ZERO);
        }
    }

    private static void divideBy(Template template, BigDecimal divisor) {
        try {
            run(template, "FROM Product WHERE price / :divisor > :limit", params("divisor", divisor, "limit", new BigDecimal("1")));
        } catch (RuntimeException e) {
            System.out.println("Rejected: " + e.getMessage());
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
