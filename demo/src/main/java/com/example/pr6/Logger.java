package com.example.pr6;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

public class Logger {
    private static final String LOG_FILE = "log.txt";

    public static void log(String message) {
        String logEntry = "[" + LocalDateTime.now() + "] " + message + System.lineSeparator();
        try {
            Files.writeString(
                Path.of(LOG_FILE), 
                logEntry, 
                StandardOpenOption.CREATE, 
                StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.err.println("Ошибка записи в лог-файл: " + e.getMessage());
        }
    }
}