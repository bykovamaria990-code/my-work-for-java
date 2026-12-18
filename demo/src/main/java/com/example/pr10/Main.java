package com.example.pr10;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Main {

    public static void main(String[] args) {
        ProductCatalogService service = new ProductCatalogService();
        PromoCalculator promoCalculator = new PromoCalculator();

        List<Product> initialProducts = List.of(
                new Product("Кофеварка капельная", "Техника", 249_900L),
                new Product("Тетрадь в клетку", "Канцелярия", 8_500L),
                new Product("Наушники беспроводные", "Электроника", 429_000L),
                new Product("Рюкзак городской", "Аксессуары", 185_000L),
                new Product("Гелевая ручка", "Канцелярия", 4_500L),
                new Product("Электрический чайник", "Техника", 129_950L),
                new Product("Термос стальной", "Туризм", 95_000L),
                new Product("Настольная лампа", "Дом", 154_000L),
                new Product("Блокнот в линейку", "Канцелярия", 14_000L),
                new Product("Внешний аккумулятор", "Электроника", 210_000L),
                new Product("Плед флисовый", "Дом", 79_000L)
        );

        Path dataFile = Path.of("variant2_products.txt");

        try {
            service.saveToFile(dataFile, initialProducts);
            List<Product> loadedProducts = service.loadFromFile(dataFile);

            System.out.println("=== 1. ДАННЫЕ ИЗ ФАЙЛА (всего: " + loadedProducts.size() + ") ===");
            loadedProducts.forEach(System.out::println);

            System.out.println("\n=== 2. КОНВЕЙЕРЫ STREAM ===");
            List<String> sortedNames = service.getExpensiveProductNamesSorted(loadedProducts);
            System.out.println("Товары дороже 500 руб. (имена по возрастанию): " + sortedNames);

            DoubleSummaryStatistics stats = service.getPriceStatisticsRubles(loadedProducts);
            System.out.printf("Агрегаты по цене (руб.): count=%d, sum=%.2f, average=%.2f%n",
                    stats.getCount(), stats.getSum(), stats.getAverage());

            System.out.println("anyMatch (есть товары дороже 500 руб.): " + service.hasExpensiveProducts(loadedProducts));
            System.out.println("allMatch (у всех товаров непустое имя): " + service.areAllProductsNonEmptyName(loadedProducts));

            System.out.println("\n=== 3. GROUPING BY ПО КАТЕГОРИИ (cat) ===");
            Map<String, List<Product>> byCategory = service.groupByCategory(loadedProducts);
            byCategory.forEach((cat, items) ->
                    System.out.println("Категория [" + cat + "] (" + items.size() + "): " + items)
            );

            System.out.println("\n=== 4. FINDBEST И OPTIONAL ===");
            runOptionalScenario("Непустой список", loadedProducts, service);
            runOptionalScenario("Пустой список", List.of(), service);

            System.out.println("\n=== 5. JAVA.TIME: ДНЕЙ ДО АКЦИИ ===");
            LocalDate today = LocalDate.now();
            LocalDate promoDate = LocalDate.of(2026, 12, 25);
            System.out.println("Текущая дата: " + today);
            System.out.println(promoCalculator.describePromoWindow(today, promoDate));

        } catch (IOException e) {
            System.err.println("Ошибка работы с файлом: " + e.getMessage());
        }
    }

    private static void runOptionalScenario(String label, List<Product> products, ProductCatalogService service) {
        System.out.println("--- Сценарий: " + label + " ---");
        Optional<Product> best = service.findBest(products);

        String reportLine = service.formatBestProductReport(best);
        System.out.println("Отчёт (map + orElse): " + reportLine);

        try {
            Product required = service.requireBestProduct(best);
            System.out.println("Обязательный объект (orElseThrow): " + required);
        } catch (RuntimeException ex) {
            System.out.println("Перехвачено исключение: " + ex.getClass().getName() + " — " + ex.getMessage());
        }
    }
}