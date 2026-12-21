package com.github.otaviojava.query.basics;

import com.github.otaviojava.query.Category;
import com.github.otaviojava.query.Product;
import jakarta.enterprise.inject.se.SeContainer;
import jakarta.enterprise.inject.se.SeContainerInitializer;
import jakarta.nosql.Query;
import jakarta.nosql.Template;
import jakarta.nosql.TypedQuery;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Deleting products with DELETE FROM. Every condition also includes "id IN :ids" with the
 * identifiers of the demonstration dataset, so no other document can be removed. The dataset
 * is restored after each example, keeping the other applications repeatable.
 */
public class DeleteQueryApp {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();
            ProductData.populate(template);

            try {
                delete(template, "active = FALSE AND id IN :ids", Map.of());
                delete(template, "category = :category AND price < :price AND id IN :ids",
                        Map.of("category", Category.ACCESSORIES, "price", new BigDecimal("30")));
            } finally {
                ProductData.populate(template);
                System.out.println("\nDataset restored: " + count(template) + " products.");
            }
        }
    }

    private static void delete(Template template, String condition, Map<String, Object> parameters) {
        Map<String, Object> bindings = new LinkedHashMap<>(parameters);
        bindings.put("ids", ProductData.ids());

        System.out.println("\nJCQL:       DELETE FROM Product WHERE " + condition);
        System.out.println("Parameters: " + parameters + " (plus :ids with the " + ProductData.ids().size()
                + " dataset ids)");

        System.out.println("Before (" + count(template) + " products). Matching the condition:");
        select(template, condition, bindings).forEach(product ->
                System.out.println("  " + ProductData.summary(product)));

        Query delete = template.query("DELETE FROM Product WHERE " + condition);
        bindings.forEach(delete::bind);
        delete.executeUpdate();

        System.out.println("After  (" + count(template) + " products). Matching the condition: "
                + select(template, condition, bindings).size());

        ProductData.populate(template);
    }

    private static List<Product> select(Template template, String condition, Map<String, Object> bindings) {
        TypedQuery<Product> query = template.typedQuery("FROM Product WHERE " + condition, Product.class);
        bindings.forEach(query::bind);
        return query.result();
    }

    private static Object count(Template template) {
        return template.query("SELECT COUNT(this) FROM Product").singleResult().orElseThrow();
    }
}
