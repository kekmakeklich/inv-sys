package com.inventory.service;

import com.inventory.dao.ProductDAO;
import com.inventory.dao.InventoryTransactionDAO;
import com.inventory.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class InventoryServiceTest {

    private ProductDAO productDAO;
    private InventoryTransactionDAO transactionDAO;
    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        productDAO = Mockito.mock(ProductDAO.class);
        transactionDAO = Mockito.mock(InventoryTransactionDAO.class);
        inventoryService = new InventoryService();
        // Здесь можно использовать рефлексию для инъекции моков, если конструктор это позволяет
    }

    @Test
    void testGetAllProducts() throws SQLException {
        // Подготовка
        Product product1 = new Product("Товар 1", "Описание 1", 100.0, 10, 2);
        product1.setId(1L);
        Product product2 = new Product("Товар 2", "Описание 2", 200.0, 5, 1);
        product2.setId(2L);
        List<Product> expectedProducts = Arrays.asList(product1, product2);

        when(productDAO.getAllProducts()).thenReturn(expectedProducts);

        // Выполнение и проверка
        List<Product> actualProducts = inventoryService.getAllProducts();

        assertEquals(expectedProducts.size(), actualProducts.size());
        assertEquals("Товар 1", actualProducts.get(0).getName());
    }

    @Test
    void testGetLowStockProducts() throws SQLException {
        // Подготовка
        Product lowStockProduct = new Product("Товар", "Описание", 100.0, 1, 5);
        lowStockProduct.setId(1L);
        List<Product> expectedProducts = List.of(lowStockProduct);

        when(productDAO.getLowStockProducts()).thenReturn(expectedProducts);

        // Выполнение и проверка
        List<Product> actualProducts = inventoryService.getLowStockProducts();

        assertEquals(1, actualProducts.size());
        assertTrue(actualProducts.get(0).isLowStock());
    }
}

class ProductTest {

    @Test
    void testIsLowStock() {
        Product product = new Product("Тестовый товар", "Описание", 100.0, 3, 5);
        assertTrue(product.isLowStock());

        product.setQuantity(10);
        assertFalse(product.isLowStock());
    }

    @Test
    void testToString() {
        Product product = new Product("Товар", "Описание", 150.0, 10, 2);
        product.setId(1L);

        String result = product.toString();
        assertTrue(result.contains("Product{id=1"));
        assertTrue(result.contains("name='Товар'"));
        assertTrue(result.contains("quantity=10"));
    }
}