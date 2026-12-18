package com.example.pr10;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class Variant02Test {

    private ProductCatalogService service;
    private PromoCalculator promoCalculator;
    private List<Product> sampleProducts;

    @BeforeEach
    void setUp() {
        service = new ProductCatalogService();
        promoCalculator = new PromoCalculator();

        sampleProducts = List.of(
                new Product("Кофеварка капельная", "Техника", 249_900L),
                new Product("Тетрадь в клетку", "Канцелярия", 8_500L),
                new Product("Наушники беспроводные", "Электроника", 429_000L),
                new Product("Рюкзак городской", "Аксессуары", 185_000L),
                new Product("Гелевая ручка", "Канцелярия", 4_500L),
                new Product("Электрический чайник", "Техника", 129_950L),
                new Product("Термос стальной", "Туризм", 95_000L),
                new Product("Настольная лампа", "Дом", 154_000L),
                new Product("Блокнот в линейку", "Канцелярия", 14_000L),
                new Product("Внешний аккумулятор", "Электроника", 210_000L)
        );
    }

    @Test
    void shouldFilterByPriceAbove500AndSortNamesAscending() {
        List<String> result = service.getExpensiveProductNamesSorted(sampleProducts);

        List<String> expected = List.of(
                "Внешний аккумулятор",
                "Кофеварка капельная",
                "Настольная лампа",
                "Наушники беспроводные",
                "Рюкзак городской",
                "Термос стальной",
                "Электрический чайник"
        );

        assertEquals(expected, result);
    }

    @Test
    void shouldCalculatePriceAggregatesCorrectly() {
        DoubleSummaryStatistics stats = service.getPriceStatisticsRubles(sampleProducts);

        assertEquals(10, stats.getCount());
        assertEquals(14_798.50, stats.getSum(), 0.001);
        assertEquals(1_479.85, stats.getAverage(), 0.001);
    }

    @Test
    void shouldVerifyAnyMatchAndAllMatch() {
        assertTrue(service.hasExpensiveProducts(sampleProducts));
        assertTrue(service.areAllProductsNonEmptyName(sampleProducts));

        List<Product> onlyCheap = List.of(
                new Product("Ручка", "Канцелярия", 5_000L),
                new Product("Ластик", "Канцелярия", 3_000L)
        );
        assertFalse(service.hasExpensiveProducts(onlyCheap));
        assertFalse(service.areAllProductsNonEmptyName(List.of()));
    }

    @Test
    void shouldGroupProductsByCategory() {
        Map<String, List<Product>> grouped = service.groupByCategory(sampleProducts);

        assertEquals(6, grouped.size());
        assertEquals(3, grouped.get("Канцелярия").size());
        assertEquals(2, grouped.get("Техника").size());
        assertEquals(2, grouped.get("Электроника").size());
    }

    @Test
    void shouldFindBestProductAndHandleOptionalOnNonEmptyList() {
        Optional<Product> bestOpt = service.findBest(sampleProducts);

        assertTrue(bestOpt.isPresent());
        Product best = service.requireBestProduct(bestOpt);
        assertEquals("Наушники беспроводные", best.getName());
        assertEquals(429_000L, best.getPriceKopecks());

        String report = service.formatBestProductReport(bestOpt);
        assertEquals("Лидер по цене: Наушники беспроводные [Электроника] — 4290.00 руб.", report);
    }

    @Test
    void shouldReturnEmptyOptionalAndThrowOnEmptyList() {
        Optional<Product> bestOpt = service.findBest(List.of());

        assertTrue(bestOpt.isEmpty());
        assertEquals("Нет данных", service.formatBestProductReport(bestOpt));

        NoSuchElementException ex = assertThrows(
                NoSuchElementException.class,
                () -> service.requireBestProduct(bestOpt)
        );
        assertEquals("Нет данных для выбора лучшего объекта", ex.getMessage());
    }

    @Test
    void shouldCalculateDaysUntilPromoDate() {
        LocalDate current = LocalDate.of(2026, 12, 14);
        LocalDate futurePromo = LocalDate.of(2026, 12, 25);
        LocalDate pastPromo = LocalDate.of(2026, 12, 10);

        assertEquals(11L, promoCalculator.daysUntilPromo(current, futurePromo));
        assertEquals(0L, promoCalculator.daysUntilPromo(current, current));
        assertEquals(-4L, promoCalculator.daysUntilPromo(current, pastPromo));
    }

    @Test
    void shouldSaveAndLoadProductsViaFilesLines(@TempDir Path tempDir) throws IOException {
        Path testFile = tempDir.resolve("products_test.txt");

        service.saveToFile(testFile, sampleProducts);
        List<Product> loaded = service.loadFromFile(testFile);

        assertEquals(sampleProducts, loaded);
    }
}
