package com.github.otaviojava.query;

import jakarta.nosql.Column;
import jakarta.nosql.Entity;
import jakarta.nosql.Id;

import org.bson.types.ObjectId;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class Product {

    @Id("_id")
    private ObjectId id;

    @Column
    private String name;

    @Column
    private String category;

    @Column
    private BigDecimal price;

    @Column
    private BigDecimal cost;

    @Column
    private int stock;

    @Column
    private int minimumStock;

    @Column
    private LocalDateTime createdAt;

    public Product() {
    }

    public Product(String name, String category, BigDecimal price, BigDecimal cost,
                   int stock, int minimumStock, LocalDateTime createdAt) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.cost = cost;
        this.stock = stock;
        this.minimumStock = minimumStock;
        this.createdAt = createdAt;
    }

    public ObjectId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public int getStock() {
        return stock;
    }

    public int getMinimumStock() {
        return minimumStock;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "Product{id='" + id + "', name='" + name + "', category='" + category
                + "', price=" + price + ", cost=" + cost + ", stock=" + stock
                + ", minimumStock=" + minimumStock + ", createdAt=" + createdAt + '}';
    }
}
