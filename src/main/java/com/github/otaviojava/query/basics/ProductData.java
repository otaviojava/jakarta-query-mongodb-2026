package com.github.otaviojava.query.basics;

import com.github.otaviojava.query.Product;
import jakarta.enterprise.inject.se.SeContainer;
import jakarta.enterprise.inject.se.SeContainerInitializer;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.nosql.Template;

import java.io.InputStream;
import java.util.List;
import java.util.UUID;

/**
 * Deterministic catalog used by the Jakarta Query basics article, loaded from
 * {@code src/main/resources/data/products.json}. To add scenarios, add entries to that file
 * with new fixed ids. Running {@link #populate(Template)} repeatedly upserts the products by
 * id: no duplicates, and any other document in the database is left untouched.
 */
public final class ProductData {

    private static final String RESOURCE = "/data/products.json";

    private ProductData() {
    }

    public static List<Product> products() {
        try (InputStream input = ProductData.class.getResourceAsStream(RESOURCE);
             Jsonb jsonb = JsonbBuilder.create()) {
            if (input == null) {
                throw new IllegalStateException("Resource not found: " + RESOURCE);
            }
            return List.of(jsonb.fromJson(input, Product[].class));
        } catch (Exception e) {
            throw new IllegalStateException("Could not load " + RESOURCE, e);
        }
    }

    public static List<UUID> ids() {
        return products().stream().map(Product::id).toList();
    }

    public static String summary(Product product) {
        return String.format("%-28s %-11s price=%-7s cost=%-6s stock=%-2d active=%s",
                product.name(), product.category(), product.price(), product.cost(),
                product.stock(), product.active());
    }

    public static void populate(Template template) {
        for (Product product : products()) {
            if (template.find(Product.class, product.id()).isPresent()) {
                template.update(product);
            } else {
                template.insert(product);
            }
        }
    }

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();
            populate(template);
            System.out.println("Catalog ready: " + products().size() + " products upserted.");
        }
    }
}
