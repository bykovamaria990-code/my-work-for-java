package com.example.pr8;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ProductProcessor {

    public List<Product> readProducts(Path filePath) throws IOException {
        List<Product> products = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                Product parsed = parseLine(trimmed, lineNumber);
                if (parsed != null) {
                    products.add(parsed);
                }
            }
        }
        return products;
    }

    private Product parseLine(String line, int lineNumber) {
        String[] parts = line.split(";", -1);
        if (parts.length != 4) {
            System.out.println("Пропуск битой строки #" + lineNumber + " (ожидалось 4 поля): " + line);
            return null;
        }

        String sku = parts[0].trim();
        String name = parts[1].trim();
        String category = parts[2].trim();
        String priceRaw = parts[3].trim().replace(',', '.');

        if (sku.isEmpty() || name.isEmpty() || category.isEmpty()) {
            System.out.println("Пропуск битой строки #" + lineNumber + " (пустое текстовое поле): " + line);
            return null;
        }

        try {
            double price = Double.parseDouble(priceRaw);
            if (Double.isNaN(price) || Double.isInfinite(price) || price < 0.0) {
                System.out.println("Пропуск битой строки #" + lineNumber + " (некорректная цена): " + line);
                return null;
            }
            return new Product(sku, name, category, price);
        } catch (NumberFormatException e) {
            System.out.println("Пропуск битой строки #" + lineNumber + " (ошибка числа price): " + line);
            return null;
        }
    }

    public Map<String, List<Product>> groupByCategory(List<Product> products) {
        Map<String, List<Product>> grouped = new LinkedHashMap<>();
        for (Product product : products) {
            List<Product> bucket = grouped.get(product.getCategory());
            if (bucket == null) {
                bucket = new ArrayList<>();
                grouped.put(product.getCategory(), bucket);
            }
            bucket.add(product);
        }
        return grouped;
    }

    public Set<String> collectUniqueSkus(List<Product> products) {
        Set<String> uniqueSkus = new HashSet<>();
        for (Product product : products) {
            uniqueSkus.add(product.getSku());
        }
        return uniqueSkus;
    }

    public List<Product> topThreeByPriceDesc(List<Product> products, Comparator<Product> comparator) {
        List<Product> sorted = new ArrayList<>(products);
        sorted.sort(comparator);
        int limit = Math.min(3, sorted.size());
        return new ArrayList<>(sorted.subList(0, limit));
    }

    public <T> double sum(List<T> values, Calculation<T> calculation) {
        if (values == null || values.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (T item : values) {
            total += calculation.calculate(item);
        }
        return total;
    }
}
