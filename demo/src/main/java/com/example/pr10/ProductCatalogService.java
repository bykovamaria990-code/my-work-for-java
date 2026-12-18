package com.example.pr10;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ProductCatalogService {

    public static final long THRESHOLD_KOPECKS = 50_000L; // 500.00 руб.


    public List<String> getExpensiveProductNamesSorted(List<Product> products) {
        return products.stream()
                .filter(p -> p.getPriceKopecks() > THRESHOLD_KOPECKS)
                .map(Product::getName)
                .sorted(Comparator.naturalOrder())
                .toList();
    }

    public DoubleSummaryStatistics getPriceStatisticsRubles(List<Product> products) {
        return products.stream()
                .collect(Collectors.summarizingDouble(Product::getPriceRubles));
    }

    public boolean hasExpensiveProducts(List<Product> products) {
        return products.stream()
                .anyMatch(p -> p.getPriceKopecks() > THRESHOLD_KOPECKS);
    }

    public boolean areAllProductsNonEmptyName(List<Product> products) {
        return !products.isEmpty() && products.stream()
                .allMatch(p -> !p.getName().isBlank());
    }

    public Map<String, List<Product>> groupByCategory(List<Product> products) {
        return products.stream()
                .collect(Collectors.groupingBy(Product::getCat));
    }

    public Optional<Product> findBest(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return Optional.empty();
        }
        return products.stream()
                .max(Comparator.comparingLong(Product::getPriceKopecks));
    }


    public String formatBestProductReport(Optional<Product> bestOptional) {
        return bestOptional
                .map(p -> "Лидер по цене: " + p.getName() + " [" + p.getCat() + "] — " + p.formatPriceRubles())
                .orElse("Нет данных");
    }

    public Product requireBestProduct(Optional<Product> bestOptional) {
        return bestOptional.orElseThrow(
                () -> new NoSuchElementException("Нет данных для выбора лучшего объекта")
        );
    }

    // Чтение файла варианта через Files.lines + Stream
    // Формат строки в файле: name;cat;priceKopecks
    public List<Product> loadFromFile(Path filePath) throws IOException {
        try (Stream<String> lines = Files.lines(filePath, StandardCharsets.UTF_8)) {
            return lines
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .map(this::parseProductLine)
                    .toList();
        }
    }

    public void saveToFile(Path filePath, List<Product> products) throws IOException {
        List<String> lines = products.stream()
                .map(p -> p.getName() + ";" + p.getCat() + ";" + p.getPriceKopecks())
                .toList();
        Files.write(filePath, lines, StandardCharsets.UTF_8);
    }

    private Product parseProductLine(String line) {
        String[] parts = line.split(";");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Некорректная строка файла: " + line);
        }
        String name = parts[0].trim();
        String cat = parts[1].trim();
        long priceKopecks = Long.parseLong(parts[2].trim());
        return new Product(name, cat, priceKopecks);
    }
}