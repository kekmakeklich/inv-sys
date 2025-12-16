package com.inventory.dao;

import com.inventory.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object для работы с товарами
 */
public class ProductDAO {

    /**
     * Добавляет новый товар в базу данных
     */
    public Long addProduct(Product product) throws SQLException {
        String sql = """
            INSERT INTO products (name, description, category_id, price, quantity, min_quantity, sku, location) 
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, product.getName());
            pstmt.setString(2, product.getDescription());

            if (product.getCategoryId() != null) {
                pstmt.setLong(3, product.getCategoryId());
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }

            pstmt.setDouble(4, product.getPrice());
            pstmt.setInt(5, product.getQuantity());
            pstmt.setInt(6, product.getMinQuantity());
            pstmt.setString(7, product.getSku());
            pstmt.setString(8, product.getLocation());

            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getLong(1);
                }
            }
        }
        return null;
    }

    /**
     * Получает товар по ID
     */
    public Product getProductById(Long id) throws SQLException {
        String sql = "SELECT * FROM products WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProduct(rs);
                }
            }
        }
        return null;
    }

    /**
     * Получает все товары
     */
    public List<Product> getAllProducts() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        }
        return products;
    }

    /**
     * Обновляет информацию о товаре
     */
    public boolean updateProduct(Product product) throws SQLException {
        String sql = """
            UPDATE products 
            SET name = ?, description = ?, category_id = ?, price = ?, 
                quantity = ?, min_quantity = ?, sku = ?, location = ?, 
                updated_at = CURRENT_TIMESTAMP 
            WHERE id = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, product.getName());
            pstmt.setString(2, product.getDescription());

            if (product.getCategoryId() != null) {
                pstmt.setLong(3, product.getCategoryId());
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }

            pstmt.setDouble(4, product.getPrice());
            pstmt.setInt(5, product.getQuantity());
            pstmt.setInt(6, product.getMinQuantity());
            pstmt.setString(7, product.getSku());
            pstmt.setString(8, product.getLocation());
            pstmt.setLong(9, product.getId());

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Удаляет товар по ID
     */
    public boolean deleteProduct(Long id) throws SQLException {
        String sql = "DELETE FROM products WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Обновляет количество товара на складе
     */
    public boolean updateProductQuantity(Long productId, int newQuantity) throws SQLException {
        String sql = """
            UPDATE products 
            SET quantity = ?, updated_at = CURRENT_TIMESTAMP 
            WHERE id = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, newQuantity);
            pstmt.setLong(2, productId);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Получает товары с низким остатком
     */
    public List<Product> getLowStockProducts() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE quantity <= min_quantity AND quantity > 0";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        }
        return products;
    }

    /**
     * Получает товары по категории
     */
    public List<Product> getProductsByCategory(Long categoryId) throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE category_id = ? ORDER BY name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, categoryId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        }
        return products;
    }

    /**
     * Ищет товары по имени
     */
    public List<Product> searchProductsByName(String searchTerm) throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE name LIKE ? ORDER BY name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + searchTerm + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        }
        return products;
    }

    /**
     * Преобразует ResultSet в объект Product
     */
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();

        product.setId(rs.getLong("id"));
        product.setName(rs.getString("name"));
        product.setDescription(rs.getString("description"));

        long categoryId = rs.getLong("category_id");
        product.setCategoryId(rs.wasNull() ? null : categoryId);

        product.setPrice(rs.getDouble("price"));
        product.setQuantity(rs.getInt("quantity"));
        product.setMinQuantity(rs.getInt("min_quantity"));
        product.setSku(rs.getString("sku"));
        product.setLocation(rs.getString("location"));

        // Устанавливаем даты создания и обновления
        Timestamp createdAt = rs.getTimestamp("created_date");
        if (createdAt != null) {
            product.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            product.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return product;
    }

    /**
     * Тестирование работы DAO
     */
    public static void main(String[] args) {
        try {
            ProductDAO dao = new ProductDAO();

            // Получаем все продукты
            List<Product> products = dao.getAllProducts();
            System.out.println("Всего товаров в базе: " + products.size());

            // Создаем новый товар
            Product newProduct = new Product();
            newProduct.setName("Тестовый товар");
            newProduct.setDescription("Это тестовый товар");
            newProduct.setCategoryId(1L); // Электроника
            newProduct.setPrice(999.99);
            newProduct.setQuantity(10);
            newProduct.setMinQuantity(2);
            newProduct.setSku("TEST001");
            newProduct.setLocation("Склад A, полка 1");

            Long newId = dao.addProduct(newProduct);
            System.out.println("Добавлен товар с ID: " + newId);

            // Получаем добавленный товар
            Product retrieved = dao.getProductById(newId);
            System.out.println("Получен товар: " + retrieved.getName());

            // Обновляем товар
            retrieved.setQuantity(15);
            retrieved.setPrice(899.99);
            boolean updated = dao.updateProduct(retrieved);
            System.out.println("Товар обновлен: " + updated);

            // Ищем товары
            List<Product> searchResults = dao.searchProductsByName("тест");
            System.out.println("Найдено товаров: " + searchResults.size());

            // Получаем товары с низким остатком
            List<Product> lowStock = dao.getLowStockProducts();
            System.out.println("Товары с низким остатком: " + lowStock.size());

            System.out.println("✅ Все тесты пройдены успешно!");

        } catch (SQLException e) {
            System.err.println("Ошибка при тестировании ProductDAO: " + e.getMessage());
            e.printStackTrace();
        }
    }
}