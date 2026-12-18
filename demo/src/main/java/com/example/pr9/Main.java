package com.example.pr9;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        Path variantDir = Path.of("data", "v02");
        Path inputCsv = variantDir.resolve("prices.csv");
        Path copiedCsv = variantDir.resolve("prices_copy.csv");
        Path outputTxt = variantDir.resolve("output.txt");

        try {

            FileCopier.copy(inputCsv, copiedCsv);
            System.out.println("1. Файл скопирован: " + inputCsv + " -> " + copiedCsv);


            FileStatsAnalyzer.Stats stats = FileStatsAnalyzer.analyze(inputCsv);
            System.out.println("2. Статистика входного файла (" + inputCsv + "):");
            System.out.println("   Строк: " + stats.lineCount());
            System.out.println("   Слов: " + stats.wordCount());
            System.out.println("   Символов: " + stats.charCount());
            System.out.println("   Метрика варианта (цена > 100): " + stats.itemsOver100Count());

            int filteredCount = PriceLineFilter.filterToFile(inputCsv, outputTxt, 100.0);
            System.out.println("3. Отфильтровано строк (цена > 100): " + filteredCount + " -> записано в " + outputTxt);

            List<Path> nonRecursiveCsv = DirectoryScanner.listByExtensionNonRecursive(variantDir, ".csv");
            System.out.println("4a. Нерекурсивный список *.csv в " + variantDir + ":");
            nonRecursiveCsv.forEach(p -> System.out.println("   - " + p.getFileName()));

            List<Path> walkedCsv = DirectoryScanner.listByExtensionWalk(variantDir, ".csv");
            System.out.println("4b. Обход через Files.walk (*.csv) в " + variantDir + ":");
            walkedCsv.forEach(p -> System.out.println("   - " + p));

        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Ошибка выполнения: " + e.getMessage());
        }
    }
}