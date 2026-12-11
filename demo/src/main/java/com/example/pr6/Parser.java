package com.example.pr6;

public class Parser {
    // Пример метода парсинга артикула или числовых данных
    public static int parseSku(String input) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            // Оборачиваем/выбрасываем IllegalArgumentException согласно условию №3
            throw new IllegalArgumentException("Неверный формат SKU (ожидалось число): " + input, e);
        }
    }
}