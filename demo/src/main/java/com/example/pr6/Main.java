package com.example.pr6;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // Проверка режима debug (например, если передан аргумент --debug)
        boolean debugMode = false;
        for (String arg : args) {
            if ("--debug".equalsIgnoreCase(arg)) {
                debugMode = true;
                break;
            }
        }

        Scanner scanner = new Scanner(System.in);
        System.out.println("Программа запущенна. Доступные команды: addProduct, parseSku, exit");

        while (true) {
            System.out.print("\nВведите команду: ");
            String command = scanner.nextLine().trim();

            if ("exit".equalsIgnoreCase(command)) {
                System.out.println("Выход из программы.");
                break;
            }

            try {
                if ("addProduct".equalsIgnoreCase(command)) {
                    System.out.print("Введите SKU: ");
                    String sku = scanner.nextLine();

                    System.out.print("Введите название товара: ");
                    String name = scanner.nextLine();

                    System.out.print("Введите цену: ");
                    double price = Double.parseDouble(scanner.nextLine()); // Может бросить NumberFormatException

                    Product product = new Product(sku, name, price); // Может бросить InvalidPriceException
                    
                    Logger.log("Успешно добавлен товар: " + product);
                    System.out.println("Товар успешно создан: " + product);

                } else if ("parseSku".equalsIgnoreCase(command)) {
                    System.out.print("Введите строку для парсинга SKU (число): ");
                    String input = scanner.nextLine();
                    
                    int parsedSku = Parser.parseSku(input); // Может бросить IllegalArgumentException
                    
                    Logger.log("Успешно распарсен SKU: " + parsedSku);
                    System.out.println("Успешно! Распарсенное значение: " + parsedSku);

                } else {
                    System.out.println("Неизвестная команда. Попробуйте снова (addProduct, parseSku, exit).");
                }

            } catch (InvalidPriceException | IllegalArgumentException e) {
                // Обработка бизнес-ошибок и ошибок парсинга (программа НЕ падает)
                System.out.println("Ошибка: " + e.getMessage());
                if (debugMode) {
                    e.printStackTrace();
                }
            } catch (Exception e) {
                // Любые другие непредвиденные ошибки (например, неверный формат ввода double)
                System.out.println("Произошла непредвиденная ошибка: " + e.getMessage());
                if (debugMode) {
                    e.printStackTrace();
                }
            }
        }
        scanner.close();
    }
}