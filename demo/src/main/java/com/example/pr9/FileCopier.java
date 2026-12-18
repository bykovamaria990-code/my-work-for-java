package com.example.pr9;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class FileCopier {

    public static void copy(Path src, Path dst) throws IOException {
        if (src == null || dst == null) {
            throw new IllegalArgumentException("Пути src и dst не должны быть null");
        }
        if (!Files.exists(src)) {
            throw new IOException("Исходный файл не существует: " + src.toAbsolutePath());
        }
        if (!Files.isRegularFile(src)) {
            throw new IOException("Источник не является обычным файлом: " + src.toAbsolutePath());
        }

        Path parent = dst.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING);
    }
}