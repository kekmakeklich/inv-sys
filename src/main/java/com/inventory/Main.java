package com.inventory;

import com.inventory.service.InventoryService;
import com.inventory.model.Product;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Главный класс приложения с консольным интерфейсом
 */
public class Main {
    private static final InventoryService inventoryService = new InventoryService();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== Система управления запасами для малого предприятия ===\n");

        boolean exit = false;
        while (!exit) {
            printMenu();
            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1" -> addNewProduct();
                    case "2" -> viewAllProducts();
                    case "3" -> viewLowStockProducts();
                    case "4" -> receiveStock();
                    case "5" -> withdrawStock();
                    case "6" -> viewTotalValue();
                    case "7" -> exit = true;
                    default -> System.out.println("Неверный выбор. Попробуйте снова.");
                }
            } catch (SQLException e) {
                System.err.println("Ошибка базы данных: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("Ошибка: " + e.getMessage());
            }
        }

        System.out.println("Работа системы завершена.");
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n=== Главное меню ===");
        System.out.println("1. Добавить новый товар");
        System.out.println("2. Просмотреть все товары");
        System.out.println("3. Просмотреть товары с низким остатком");
        System.out.println("4. Поступление товара");
        System.out.println("5. Списание товара");
        System.out.println("6. Общая стоимость запасов");
        System.out.println("7. Выход");
        System.out.print("Выберите действие: ");
    }

    private static void addNewProduct() throws SQLException {
        System.out.println("\n=== Добавление нового товара ===");

        System.out.print("Наименование: ");
        String name = scanner.nextLine();

        System.out.print("Описание: ");
        String description = scanner.nextLine();

        System.out.print("Цена: ");
        double price = Double.parseDouble(scanner.nextLine());

        System.out.print("Количество: ");
        int quantity = Integer.parseInt(scanner.nextLine());

        System.out.print("Минимальный остаток: ");
        int minQuantity = Integer.parseInt(scanner.nextLine());

        Long productId = inventoryService.addNewProduct(name, description, price, quantity, minQuantity);
        System.out.println("Товар успешно добавлен с ID: " + productId);
    }

    private static void viewAllProducts() throws SQLException {
        System.out.println("\n=== Список всех товаров ===");
        List<Product> products = inventoryService.getAllProducts();

        if (products.isEmpty()) {
            System.out.println("Товары не найдены.");
            return;
        }

        System.out.printf("%-5s %-20s %-10s %-10s %-10s%n",
                "ID", "Наименование", "Кол-во", "Цена", "Статус");
        System.out.println("-".repeat(60));

        for (Product product : products) {
            String status = product.isLowStock() ? "НИЗКИЙ" : "OK";
            System.out.printf("%-5d %-20s %-10d %-10.2f %-10s%n",
                    product.getId(), product.getName(),
                    product.getQuantity(), product.getPrice(), status);
        }
    }

    private static void viewLowStockProducts() throws SQLException {
        System.out.println("\n=== Товары с низким остатком ===");
        List<Product> products = inventoryService.getLowStockProducts();

        if (products.isEmpty()) {
            System.out.println("Товаров с низким остатком нет.");
            return;
        }

        for (Product product : products) {
            System.out.printf("ID: %d, Наименование: %s, Остаток: %d, Мин.: %d%n",
                    product.getId(), product.getName(),
                    product.getQuantity(), product.getMinQuantity());
        }
    }

    private static void receiveStock() throws SQLException {
        System.out.println("\n=== Поступление товара ===");

        System.out.print("ID товара: ");
        Long productId = Long.parseLong(scanner.nextLine());

        System.out.print("Количество: ");
        int quantity = Integer.parseInt(scanner.nextLine());

        System.out.print("Примечание: ");
        String notes = scanner.nextLine();

        if (inventoryService.receiveStock(productId, quantity, notes)) {
            System.out.println("Поступление успешно зарегистрировано.");
        } else {
            System.out.println("Ошибка при регистрации поступления.");
        }
    }

    private static void withdrawStock() throws SQLException {
        System.out.println("\n=== Списание товара ===");

        System.out.print("ID товара: ");
        Long productId = Long.parseLong(scanner.nextLine());

        System.out.print("Количество: ");
        int quantity = Integer.parseInt(scanner.nextLine());

        System.out.print("Примечание: ");
        String notes = scanner.nextLine();

        if (inventoryService.withdrawStock(productId, quantity, notes)) {
            System.out.println("Списание успешно зарегистрировано.");
        } else {
            System.out.println("Ошибка при регистрации списания.");
        }
    }

    private static void viewTotalValue() throws SQLException {
        double totalValue = inventoryService.getTotalInventoryValue();
        System.out.printf("\nОбщая стоимость запасов: %.2f руб.%n", totalValue);
    }
}