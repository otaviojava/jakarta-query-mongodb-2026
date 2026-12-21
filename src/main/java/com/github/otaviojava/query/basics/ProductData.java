package com.github.otaviojava.query.basics;

import com.github.otaviojava.query.Category;
import com.github.otaviojava.query.Product;
import jakarta.enterprise.inject.se.SeContainer;
import jakarta.enterprise.inject.se.SeContainerInitializer;
import jakarta.nosql.Template;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Deterministic catalog used by the Jakarta Query basics article.
 * Running it repeatedly upserts the same 14 products by id: no duplicates,
 * and any other document in the database is left untouched.
 */
public final class ProductData {

    private ProductData() {
    }

    public static List<Product> products() {
        return List.of(
                // Wireless * share a prefix; Mouse has a null cost and is unavailable.
                product(1, "Wireless Mouse", Category.MOUSE, "49.90", null, 0, 10, false, 2025, 1, 10),
                product(2, "Wireless Keyboard", Category.KEYBOARD, "89.90", "50.00", 40, 10, true, 2025, 2, 15),
                product(3, "Wireless Headphones", Category.HEADPHONES, "100.00", "60.00", 25, 5, true, 2025, 3, 20),
                // Mechanical * share a prefix.
                product(4, "Mechanical Keyboard", Category.KEYBOARD, "149.90", "89.50", 25, 5, true, 2025, 4, 5),
                product(5, "Mechanical Switch Set", Category.ACCESSORIES, "29.90", "12.00", 3, 8, true, 2025, 5, 12),
                // USB-C * share a prefix.
                product(6, "USB-C Hub", Category.ACCESSORIES, "39.90", "18.00", 60, 10, true, 2025, 6, 1),
                product(7, "USB-C Cable", Category.ACCESSORIES, "12.50", null, 0, 20, false, 2025, 7, 18),
                // Boundary prices: exactly 100.00 (product 3) and 500.00 (below).
                product(8, "Ergonomic Mouse", Category.MOUSE, "100.01", "55.00", 15, 5, true, 2025, 8, 9),
                product(9, "4K Monitor", Category.MONITOR, "499.99", "320.00", 8, 3, true, 2025, 9, 22),
                product(10, "Ultrawide Monitor", Category.MONITOR, "500.00", "340.00", 5, 3, true, 2025, 10, 3),
                product(11, "Curved Gaming Monitor", Category.MONITOR, "799.00", "520.00", 0, 2, false, 2025, 11, 14),
                product(12, "Noise-Cancelling Headphones", Category.HEADPHONES, "349.00", "190.00", 12, 4, true, 2025, 12, 8),
                product(13, "Studio Headphones", Category.HEADPHONES, "99.99", null, 7, 5, true, 2026, 1, 6),
                product(14, "Laptop Stand", Category.ACCESSORIES, "29.90", "12.00", 30, 8, true, 2026, 2, 2));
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

    private static Product product(int number, String name, Category category, String price, String cost,
                                   int stock, int minimumStock, boolean active,
                                   int year, int month, int day) {
        return new Product(
                UUID.fromString(String.format("00000000-0000-0000-0000-%012d", number)),
                name, category, new BigDecimal(price), cost == null ? null : new BigDecimal(cost),
                stock, minimumStock, LocalDateTime.of(year, month, day, 9, 0), active);
    }
}
