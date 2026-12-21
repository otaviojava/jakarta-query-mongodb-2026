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

/** Comparisons between entity attributes. */
public class AttributeComparisonApp {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();
            ProductData.populate(template);

            // Replenishment: stock fell below the minimum stock.
            run(template, "FROM Product WHERE stock < minimumStock", params());

            // Stock is healthy: at or above the minimum.
            run(template, "FROM Product WHERE stock >= minimumStock", params());

            // Replenish only what is still sold.
            run(template, "FROM Product WHERE stock < minimumStock AND active = TRUE", params());

            // Pricing sanity: products priced above their cost. Products without a cost are not returned...
            run(template, "FROM Product WHERE price > cost", params());
            // ...so review them separately.
            run(template, "FROM Product WHERE cost IS NULL", params());

            // Products sold at cost (none in the catalog).
            run(template, "FROM Product WHERE price = cost", params());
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
