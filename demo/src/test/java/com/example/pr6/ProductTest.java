package com.example.pr6;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тестирование лабораторной №6")
public class ProductTest {

    @Test
    @DisplayName("1. Проверка успешного создания товара")
    public void testValidProductCreation() {
        assertDoesNotThrow(() -> {
            Product product = new Product("123", "Laptop", 50000.0);
            assertEquals("123", product.getSku());
            assertEquals("Laptop", product.getName());
            assertEquals(50000.0, product.getPrice());
        });
    }

    @Test
    @DisplayName("2. Проверка выброса исключения для невалидной цены")
    public void testInvalidPriceThrowsException() {
        assertThrows(InvalidPriceException.class, () -> {
            new Product("124", "Phone", 0.0);
        });

        assertThrows(InvalidPriceException.class, () -> {
            new Product("125", "Tablet", -150.0);
        });
    }

    @Test
    @DisplayName("3. Проверка корректного парсинга SKU")
    public void testParseSkuValid() {
        int parsed = Parser.parseSku("777");
        assertEquals(777, parsed);
    }

    @Test
    @DisplayName("4. Проверка исключения при неверном формате SKU")
    public void testParseSkuInvalidThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            Parser.parseSku("abc");
        });
    }
}