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
                    Product.of("Mechanical Keyboard", Category.KEYBOARD, "149.90", "89.50", 25, 5),
                    Product.of("Wireless Mouse", Category.MOUSE, "59.90", "30.00", 3, 10),
                    Product.of("4K Monitor", Category.MONITOR, "399.00", "250.00", 8, 2),
                    Product.of("Noise-Cancelling Headphones", Category.HEADPHONES, "249.00", "140.00", 12, 4),
                    Product.of("USB-C Hub", Category.ACCESSORIES, "39.90", "18.00", 40, 10),
                    Product.of("Laptop Stand", Category.ACCESSORIES, "29.90", "12.00", 30, 8)));

            List<Product> accessories = template
                    .typedQuery("FROM Product WHERE category = :category ORDER BY name", Product.class)
                    .bind("category", Category.ACCESSORIES)
                    .result();

            System.out.println("Accessories:");
            accessories.forEach(product -> System.out.println("  " + product));
        }
    }
}
