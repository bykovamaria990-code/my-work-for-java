package com.example.pr9;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Variant02Test {

    @TempDir
    Path tempDir;

    @Test
    void copyShouldCopyExistingFile() throws IOException {
        Path src = tempDir.resolve("prices.csv");
        Path dst = tempDir.resolve("backup/prices_copy.csv");
        Files.writeString(src, "1,Хлеб,55.0\n", StandardCharsets.UTF_8);

        FileCopier.copy(src, dst);

        assertTrue(Files.exists(dst));
        assertEquals("1,Хлеб,55.0\n", Files.readString(dst, StandardCharsets.UTF_8));
    }

    @Test
    void copyShouldThrowWhenSourceMissing() {
        Path missing = tempDir.resolve("no_such_file.csv");
        Path dst = tempDir.resolve("out.csv");

        assertThrows(IOException.class, () -> FileCopier.copy(missing, dst));
    }

    @Test
    void statsShouldCountLinesWordsCharsAndVariantMetric() throws IOException {
        Path file = tempDir.resolve("prices.csv");
        String content = String.join(System.lineSeparator(),
                "id,product,price",
                "1,Хлеб,55.0",
                "2,Кофе,480.5",
                "3,Чай,100.0",
                "4,Сыр,100.01"
        ) + System.lineSeparator();
        Files.writeString(file, content, StandardCharsets.UTF_8);

        FileStatsAnalyzer.Stats stats = FileStatsAnalyzer.analyze(file);

        assertEquals(5, stats.lineCount());
        assertTrue(stats.wordCount() > 0);
        assertEquals(content.replace("\r\n", "\n").length(),
                stats.charCount() + 5); // без учёта символов переноса строки
        assertEquals(2, stats.itemsOver100Count()); // 480.5 и 100.01; 100.0 не > 100
    }

    @Test
    void filterToFileShouldWriteOnlyLinesWithPriceGreaterThan100() throws IOException {
        Path input = tempDir.resolve("prices.csv");
        Path output = tempDir.resolve("output.txt");

        List<String> lines = List.of(
                "id,product,price",
                "1,Хлеб,55.0",
                "2,Кофе,480.5",
                "3,Чай,100.0",
                "4,Сыр,150.0"
        );
        Files.write(input, lines, StandardCharsets.UTF_8);

        int count = PriceLineFilter.filterToFile(input, output, 100.0);

        assertEquals(2, count);
        List<String> result = Files.readAllLines(output, StandardCharsets.UTF_8);
        assertEquals(List.of("2,Кофе,480.5", "4,Сыр,150.0"), result);
    }

    @Test
    void scannerShouldFindCsvFilesNonRecursivelyAndWithWalk() throws IOException {
        Path root = tempDir.resolve("v02");
        Path subDir = root.resolve("archive");
        Files.createDirectories(subDir);

        Files.writeString(root.resolve("prices.csv"), "a,b,200\n", StandardCharsets.UTF_8);
        Files.writeString(root.resolve("notes.txt"), "hello\n", StandardCharsets.UTF_8);
        Files.writeString(subDir.resolve("old_prices.csv"), "a,b,300\n", StandardCharsets.UTF_8);

        List<Path> nonRecursive = DirectoryScanner.listByExtensionNonRecursive(root, ".csv");
        List<Path> walked = DirectoryScanner.listByExtensionWalk(root, ".csv");

        assertEquals(1, nonRecursive.size());
        assertEquals("prices.csv", nonRecursive.get(0).getFileName().toString());

        assertEquals(2, walked.size());
    }
}