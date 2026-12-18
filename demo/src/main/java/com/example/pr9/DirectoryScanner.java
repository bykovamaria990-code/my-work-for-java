package com.example.pr9;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public class DirectoryScanner {

    public static List<Path> listByExtensionNonRecursive(Path dir, String extension) throws IOException {
        if (!Files.exists(dir) || !Files.isDirectory(dir)) {
            throw new IOException("Каталог не существует или не является директорией: " + dir.toAbsolutePath());
        }

        String normalizedExt = extension.startsWith(".") ? extension.toLowerCase() : ("." + extension.toLowerCase());

        try (Stream<Path> stream = Files.list(dir)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().toLowerCase().endsWith(normalizedExt))
                    .sorted()
                    .toList();
        }
    }

    public static List<Path> listByExtensionWalk(Path dir, String extension) throws IOException {
        if (!Files.exists(dir) || !Files.isDirectory(dir)) {
            throw new IOException("Каталог не существует или не является директорией: " + dir.toAbsolutePath());
        }

        String normalizedExt = extension.startsWith(".") ? extension.toLowerCase() : ("." + extension.toLowerCase());

        try (Stream<Path> stream = Files.walk(dir)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().toLowerCase().endsWith(normalizedExt))
                    .sorted()
                    .toList();
        }
    }
}