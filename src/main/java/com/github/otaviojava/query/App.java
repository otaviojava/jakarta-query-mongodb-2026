package com.github.otaviojava.query;

import jakarta.enterprise.inject.se.SeContainer;
import jakarta.enterprise.inject.se.SeContainerInitializer;
import jakarta.nosql.Template;

import java.util.List;

public class App {

    public static void main(String[] args) {
        try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
            Template template = container.select(Template.class).get();

            template.query("DELETE FROM Product").executeUpdate();

            template.insert(List.of(
                    Product.of("Mechanical Keyboard", "Electronics", "149.90", "89.50", 25, 5),
                    Product.of("Wireless Mouse", "Electronics", "59.90", "30.00", 3, 10),
                    Product.of("Office Chair", "Furniture", "399.00", "250.00", 8, 2)));

            List<Product> electronics = template
                    .typedQuery("FROM Product WHERE category = :category ORDER BY name", Product.class)
                    .bind("category", "Electronics")
                    .result();

            System.out.println("Electronics products:");
            electronics.forEach(product -> System.out.println("  " + product));
        }
    }
}
