package com.example.pr9;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileStatsAnalyzer {

    public record Stats(
            long lineCount,
            long wordCount,
            long charCount,
            long itemsOver100Count
    ) {}

    public static Stats analyze(Path filePath) throws IOException {
        if (!Files.exists(filePath)) {
            throw new IOException("Файл для анализа не найден: " + filePath.toAbsolutePath());
        }

        long lines = 0;
        long words = 0;
        long chars = 0;
        long over100 = 0;

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines++;
                chars += line.length();

                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    words += trimmed.split("\\s+").length;
                }

                if (PriceLineFilter.matchesPriceGreaterThan(line, 100.0)) {
                    over100++;
                }
            }
        }

        return new Stats(lines, words, chars, over100);
    }
}