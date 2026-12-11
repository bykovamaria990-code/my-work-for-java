package com.example.pr8;


import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class Main {

    public static void main(String[] args) {
        Path dataPath = args.length > 0 ? Path.of(args[0]) : Path.of("products.txt");
        ProductProcessor processor = new ProductProcessor();

        try {
            List<Product> products = processor.readProducts(dataPath);
            System.out.println("\n--- Прочитано корректных товаров: " + products.size() + " ---");

            Map<String, List<Product>> byCategory = processor.groupByCategory(products);
            System.out.println("\n--- Группировка по category ---");
            for (Map.Entry<String, List<Product>> entry : byCategory.entrySet()) {
                System.out.println("Категория [" + entry.getKey() + "]: " + entry.getValue().size() + " шт.");
                for (Product p : entry.getValue()) {
                    System.out.println("   " + p);
                }
            }

            Set<String> uniqueSkus = processor.collectUniqueSkus(products);
            System.out.println("\n--- Уникальные SKU ---");
            System.out.println("Размер списка: " + products.size() + ", размер Set уникальных SKU: " + uniqueSkus.size());
            if (uniqueSkus.size() < products.size()) {
                System.out.println("В списке встречались повторяющиеся артикулы (SKU).");
            } else {
                System.out.println("Все артикулы (SKU) в списке уникальны.");
            }

            Comparator<Product> priceDescComparator = Comparator.comparingDouble(Product::getPrice).reversed();
            List<Product> top3 = processor.topThreeByPriceDesc(products, priceDescComparator);
            System.out.println("\n--- Топ-3 по цене (price ↓) ---");
            for (int i = 0; i < top3.size(); i++) {
                System.out.println((i + 1) + ". " + top3.get(i));
            }


            double highThreshold = 4000.0;
            double impossibleThreshold = 1_000_000.0;

            Predicate<Product> priceAboveHighThreshold = p -> p.getPrice() > highThreshold;
            Predicate<Product> priceAboveImpossibleThreshold = p -> p.getPrice() > impossibleThreshold;

            List<Product> filteredHigh = filterProducts(products, priceAboveHighThreshold);
            List<Product> filteredEmpty = filterProducts(products, priceAboveImpossibleThreshold);


            Function<Product, String> reportFormatter =
                    p -> "Товар [" + p.getSku() + "] (" + p.getName() + ") — цена: " + p.getPrice();
            Consumer<String> printer = System.out::println;

            System.out.println("\n--- Отобранные товары (цена > " + highThreshold + ") ---");
            for (Product p : filteredHigh) {
                String line = reportFormatter.apply(p);
                printer.accept(line);
            }

            System.out.println("\n--- Отобранные товары (цена > " + impossibleThreshold + ") ---");
            System.out.println("Количество элементов: " + filteredEmpty.size());
            for (Product p : filteredEmpty) {
                printer.accept(reportFormatter.apply(p));
            }

            Calculation<Product> priceCalculation = p -> p.getPrice();
            double totalAllPrices = processor.sum(products, priceCalculation);
            double totalFilteredPrices = processor.sum(filteredHigh, priceCalculation);
            double totalEmptyList = processor.sum(new ArrayList<>(), priceCalculation);

            System.out.println("\n--- Суммы по полю price (Calculation<Product>) ---");
            System.out.println("Сумма всех товаров: " + totalAllPrices);
            System.out.println("Сумма отобранных товаров: " + totalFilteredPrices);
            System.out.println("Сумма пустого списка: " + totalEmptyList);

        } catch (IOException e) {
            System.err.println("Ошибка чтения файла: " + e.getMessage());
        }
    }

    private static List<Product> filterProducts(List<Product> source, Predicate<Product> predicate) {
        List<Product> result = new ArrayList<>();
        for (Product product : source) {
            if (predicate.test(product)) {
                result.add(product);
            }
        }
        return result;
    }
}