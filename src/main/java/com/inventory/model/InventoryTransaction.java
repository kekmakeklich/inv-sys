package com.inventory.model;

import java.time.LocalDateTime;

/**
 * Класс, представляющий операцию с товаром на складе
 */
public class InventoryTransaction {
    public enum TransactionType {
        IN, // Поступление
        OUT // Списание
    }

    private Long id;
    private Long productId;
    private TransactionType transactionType;
    private int quantity;
    private LocalDateTime date;
    private String notes;

    public InventoryTransaction() {
        this.date = LocalDateTime.now();
    }

    public InventoryTransaction(Long productId, TransactionType transactionType,
                                int quantity, String notes) {
        this.productId = productId;
        this.transactionType = transactionType;
        this.quantity = quantity;
        this.notes = notes;
        this.date = LocalDateTime.now();
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public TransactionType getTransactionType() { return transactionType; }
    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() {
        return String.format("InventoryTransaction{id=%d, productId=%d, type=%s, quantity=%d}",
                id, productId, transactionType, quantity);
    }
}