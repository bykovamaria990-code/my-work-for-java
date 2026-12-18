package com.example.pr9;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PriceLineFilter {

    public static boolean matchesPriceGreaterThan(String line, double threshold) {
        if (line == null || line.isBlank()) {
            return false;
        }


        String delimiter = line.contains(";") && !line.contains(",") ? ";" : ",";
        String[] parts = line.split(delimiter, -1);
        String lastField = parts[parts.length - 1].trim().replace("\"", "").replace(",", ".");

        try {
            double price = Double.parseDouble(lastField);
            return price > threshold;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static int filterToFile(Path inputFile, Path outputFile, double threshold) throws IOException {
        if (!Files.exists(inputFile)) {
            throw new IOException("Входной файл не найден: " + inputFile.toAbsolutePath());
        }

        List<String> matchedLines = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(inputFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (matchesPriceGreaterThan(line, threshold)) {
                    matchedLines.add(line);
                }
            }
        }

        Path parent = outputFile.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(outputFile, StandardCharsets.UTF_8)) {
            for (String matched : matchedLines) {
                writer.write(matched);
                writer.newLine();
            }
        }

        return matchedLines.size();
    }
}