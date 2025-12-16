package com.inventory.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Класс для управления подключением к базе данных
 */
public class DatabaseConnection {
    private static final String DATABASE_URL = "jdbc:sqlite:inventory.db";
    private static Connection connection;

    private DatabaseConnection() {}

    /**
     * Получает соединение с базой данных
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DATABASE_URL);
            initializeDatabase();
        }
        return connection;
    }

    /**
     * Инициализирует базу данных (создает таблицы, если они не существуют)
     */
    private static void initializeDatabase() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            // Включаем поддержку внешних ключей
            stmt.execute("PRAGMA foreign_keys = ON");

            // Создаем таблицу categories
            String createCategoriesTable = """
                CREATE TABLE IF NOT EXISTS categories (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL UNIQUE,
                    description TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """;
            stmt.execute(createCategoriesTable);

            // Создаем таблицу products
            String createProductsTable = """
                CREATE TABLE IF NOT EXISTS products (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL,
                    description TEXT,
                    category_id INTEGER,
                    price REAL NOT NULL CHECK (price >= 0),
                    quantity INTEGER NOT NULL DEFAULT 0 CHECK (quantity >= 0),
                    min_quantity INTEGER DEFAULT 0 CHECK (min_quantity >= 0),
                    sku TEXT UNIQUE,
                    location TEXT,
                    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
                )
            """;
            stmt.execute(createProductsTable);

            // Создаем таблицу транзакций
            String createTransactionsTable = """
                CREATE TABLE IF NOT EXISTS inventory_transactions (
                    id INTEGER PRIMARY KEY,
                    product_id INTEGER NOT NULL,
                    transaction_type TEXT NOT NULL CHECK (transaction_type IN ('IN', 'OUT', 'ADJUST')),
                    quantity INTEGER NOT NULL,
                    date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    notes TEXT,
                    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
                )
            """;
            stmt.execute(createTransactionsTable);

            // Добавляем базовые категории, если таблица пустая
            String checkCategories = "SELECT COUNT(*) as count FROM categories";
            var rs = stmt.executeQuery(checkCategories);
            if (rs.next() && rs.getInt("count") == 0) {
                System.out.println("Добавление базовых категорий...");
                String[] categories = {
                        "INSERT OR IGNORE INTO categories (name, description) VALUES ('Электроника', 'Электронные устройства и гаджеты')",
                        "INSERT OR IGNORE INTO categories (name, description) VALUES ('Одежда', 'Одежда и аксессуары')",
                        "INSERT OR IGNORE INTO categories (name, description) VALUES ('Книги', 'Книги и литература')",
                        "INSERT OR IGNORE INTO categories (name, description) VALUES ('Продукты', 'Продукты питания')",
                        "INSERT OR IGNORE INTO categories (name, description) VALUES ('Мебель', 'Мебель и интерьер')",
                        "INSERT OR IGNORE INTO categories (name, description) VALUES ('Другое', 'Прочие товары')"
                };

                for (String insert : categories) {
                    stmt.execute(insert);
                }
            }
        }
    }

    /**
     * Закрывает соединение с базой данных
     */
    public static void closeConnection() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}