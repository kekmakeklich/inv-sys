package com.inventory.model;

import java.time.LocalDateTime;

/**
 * Класс, представляющий товар в системе управления запасами
 */
public class Product {
    private Long id;
    private String name;
    private String description;
    private Long categoryId;
    private Double price;
    private Integer quantity;
    private Integer minQuantity;
    private String sku;
    private String location;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Product() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.quantity = 0;
        this.minQuantity = 0;
    }

    public Product(String name, String description, Double price,
                   Integer quantity, Integer minQuantity) {
        this();
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
        this.minQuantity = minQuantity;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) {
        this.name = name;
        this.updatedAt = LocalDateTime.now();
    }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = description;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
        this.updatedAt = LocalDateTime.now();
    }

    public Double getPrice() { return price; }
    public void setPrice(Double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        }
        this.price = price;
        this.updatedAt = LocalDateTime.now();
    }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Количество не может быть отрицательным");
        }
        this.quantity = quantity;
        this.updatedAt = LocalDateTime.now();
    }

    public Integer getMinQuantity() { return minQuantity; }
    public void setMinQuantity(Integer minQuantity) {
        this.minQuantity = minQuantity;
        this.updatedAt = LocalDateTime.now();
    }

    public String getSku() { return sku; }
    public void setSku(String sku) {
        this.sku = sku;
        this.updatedAt = LocalDateTime.now();
    }

    public String getLocation() { return location; }
    public void setLocation(String location) {
        this.location = location;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    /**
     * Проверяет, является ли остаток критически низким
     */
    public boolean isLowStock() {
        return quantity <= minQuantity;
    }

    /**
     * Проверяет, достаточно ли товара для списания
     */
    public boolean hasSufficientStock(int requiredQuantity) {
        return quantity >= requiredQuantity;
    }

    /**
     * Увеличивает количество товара
     */
    public void increaseQuantity(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Количество должно быть положительным");
        }
        this.quantity += amount;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Уменьшает количество товара
     */
    public void decreaseQuantity(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Количество должно быть положительным");
        }
        if (this.quantity < amount) {
            throw new IllegalArgumentException("Недостаточно товара на складе");
        }
        this.quantity -= amount;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Рассчитывает общую стоимость товара на складе
     */
    public Double getTotalValue() {
        return price * quantity;
    }

    @Override
    public String toString() {
        return String.format("Product{id=%d, name='%s', sku='%s', quantity=%d, price=%.2f, location='%s'}",
                id, name, sku, quantity, price, location);
    }
}