package com.inventory.dao;

import com.inventory.model.InventoryTransaction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object для работы с операциями запасов
 */
public class InventoryTransactionDAO {

    /**
     * Добавляет новую операцию в базу данных
     */
    public void addTransaction(InventoryTransaction transaction) throws SQLException {
        String sql = "INSERT INTO inventory_transactions (product_id, transaction_type, quantity, notes) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, transaction.getProductId());
            pstmt.setString(2, transaction.getTransactionType().toString());
            pstmt.setInt(3, transaction.getQuantity());
            pstmt.setString(4, transaction.getNotes());

            pstmt.executeUpdate();
        }
    }

    /**
     * Получает все операции по ID товара
     */
    public List<InventoryTransaction> getTransactionsByProductId(Long productId) throws SQLException {
        List<InventoryTransaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM inventory_transactions WHERE product_id = ? ORDER BY date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, productId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }
        }
        return transactions;
    }

    /**
     * Получает все операции за указанный период
     */
    public List<InventoryTransaction> getTransactionsByDateRange(java.util.Date startDate, java.util.Date endDate)
            throws SQLException {
        List<InventoryTransaction> transactions = new ArrayList<>();

        // SQL запрос с правильным синтаксисом
        String sql = """
        SELECT * FROM inventory_transactions 
        WHERE date >= ? AND date <= ? 
        ORDER BY date DESC
    """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Преобразуем java.util.Date в java.sql.Date или java.sql.Timestamp
            pstmt.setTimestamp(1, new java.sql.Timestamp(startDate.getTime()));
            pstmt.setTimestamp(2, new java.sql.Timestamp(endDate.getTime()));

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }
        }
        return transactions;
    }

    /**
     * Преобразует ResultSet в объект InventoryTransaction
     */
    private InventoryTransaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setId(rs.getLong("id"));
        transaction.setProductId(rs.getLong("product_id"));
        transaction.setTransactionType(
                InventoryTransaction.TransactionType.valueOf(rs.getString("transaction_type"))
        );
        transaction.setQuantity(rs.getInt("quantity"));
        transaction.setDate(rs.getTimestamp("date").toLocalDateTime());
        transaction.setNotes(rs.getString("notes"));
        return transaction;
    }
}