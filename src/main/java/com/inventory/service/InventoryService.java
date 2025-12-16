package com.inventory.service;

import com.inventory.dao.InventoryTransactionDAO;
import com.inventory.dao.ProductDAO;
import com.inventory.model.InventoryTransaction;
import com.inventory.model.Product;

import java.sql.SQLException;
import java.util.List;

/**
 * Сервис для управления операциями с товарами
 */
public class InventoryService {
    private final ProductDAO productDAO;
    private final InventoryTransactionDAO transactionDAO;

    public InventoryService() {
        this.productDAO = new ProductDAO();
        this.transactionDAO = new InventoryTransactionDAO();
    }

    /**
     * Добавляет новый товар в систему
     */
    public Long addNewProduct(String name, String description, double price,
                              int quantity, int minQuantity) throws SQLException {
        Product product = new Product(name, description, price, quantity, minQuantity);
        Long productId = productDAO.addProduct(product);

        if (productId != null && quantity > 0) {
            transactionDAO.addTransaction(new InventoryTransaction(
                    productId,
                    InventoryTransaction.TransactionType.IN,
                    quantity,
                    "Initial stock"
            ));
        }

        return productId;
    }

    /**
     * Выполняет операцию поступления товара
     */
    public boolean receiveStock(Long productId, int quantity, String notes) throws SQLException {
        Product product = productDAO.getProductById(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found");
        }

        int newQuantity = product.getQuantity() + quantity;
        if (productDAO.updateProductQuantity(productId, newQuantity)) {
            transactionDAO.addTransaction(new InventoryTransaction(
                    productId,
                    InventoryTransaction.TransactionType.IN,
                    quantity,
                    notes
            ));
            return true;
        }
        return false;
    }

    /**
     * Выполняет операцию списания товара
     */
    public boolean withdrawStock(Long productId, int quantity, String notes) throws SQLException {
        Product product = productDAO.getProductById(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found");
        }

        if (product.getQuantity() < quantity) {
            throw new IllegalArgumentException("Insufficient stock");
        }

        int newQuantity = product.getQuantity() - quantity;
        if (productDAO.updateProductQuantity(productId, newQuantity)) {
            transactionDAO.addTransaction(new InventoryTransaction(
                    productId,
                    InventoryTransaction.TransactionType.OUT,
                    quantity,
                    notes
            ));
            return true;
        }
        return false;
    }

    /**
     * Получает все товары
     */
    public List<Product> getAllProducts() throws SQLException {
        return productDAO.getAllProducts();
    }

    /**
     * Получает товары с низким остатком
     */
    public List<Product> getLowStockProducts() throws SQLException {
        return productDAO.getLowStockProducts();
    }

    /**
     * Получает историю операций по товару
     */
    public List<InventoryTransaction> getProductTransactions(Long productId) throws SQLException {
        return transactionDAO.getTransactionsByProductId(productId);
    }

    /**
     * Получает общую стоимость всех товаров на складе
     */
    public double getTotalInventoryValue() throws SQLException {
        List<Product> products = productDAO.getAllProducts();
        return products.stream()
                .mapToDouble(p -> p.getPrice() * p.getQuantity())
                .sum();
    }
}