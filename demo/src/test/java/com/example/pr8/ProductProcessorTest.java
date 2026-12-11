package com.example.pr8;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ProductProcessorTest {

    @TempDir
    Path tempDir;

    private Path writeSampleFile() throws IOException {
        String content = String.join(System.lineSeparator(),
                "SKU-101;Mechanical Keyboard;Peripherals;4590.00",
                "SKU-102;Wireless Mouse;Peripherals;2150.50",
                "SKU-103;USB-C Hub;Accessories;1890.00",
                "SKU-104;27-inch Monitor;Displays;19990.00",
                "SKU-105;Desk Lamp;Lighting;1450.00",
                "SKU-102;Wireless Mouse Duplicate;Peripherals;2150.50",
                "SKU-106;Gaming Headset;Audio;5290.00",
                "BROKEN_LINE_WITHOUT_ENOUGH_FIELDS;Mouse;Peripherals",
                "SKU-107;Webcam FullHD;Peripherals;3490.00",
                "SKU-108;Studio Microphone;Audio;7800.00",
                "SKU-109;Monitor Arm;Accessories;-500.00",
                "SKU-110;Laptop Stand;Accessories;1650.00"
        );
        Path file = tempDir.resolve("products_test.txt");
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }

    @Test
    void shouldReadValidProductsAndSkipBrokenLines() throws IOException {
        ProductProcessor processor = new ProductProcessor();
        List<Product> products = processor.readProducts(writeSampleFile());

        assertEquals(10, products.size());
        assertEquals("SKU-101", products.get(0).getSku());
        assertEquals(4590.00, products.get(0).getPrice(), 0.0001);
    }

    @Test
    void shouldGroupByCategoryAndCollectUniqueSkus() throws IOException {
        ProductProcessor processor = new ProductProcessor();
        List<Product> products = processor.readProducts(writeSampleFile());

        Map<String, List<Product>> grouped = processor.groupByCategory(products);
        assertEquals(5, grouped.size());
        assertEquals(4, grouped.get("Peripherals").size());
        assertEquals(2, grouped.get("Accessories").size());

        Set<String> uniqueSkus = processor.collectUniqueSkus(products);
        assertEquals(9, uniqueSkus.size());
        assertTrue(uniqueSkus.size() < products.size());
    }

    @Test
    void shouldReturnTopThreeByPriceDescending() throws IOException {
        ProductProcessor processor = new ProductProcessor();
        List<Product> products = processor.readProducts(writeSampleFile());

        Comparator<Product> priceDesc = Comparator.comparingDouble(Product::getPrice).reversed();
        List<Product> top3 = processor.topThreeByPriceDesc(products, priceDesc);

        assertEquals(3, top3.size());
        assertEquals("SKU-104", top3.get(0).getSku());
        assertEquals("SKU-108", top3.get(1).getSku());
        assertEquals("SKU-106", top3.get(2).getSku());
    }

    @Test
    void shouldFilterFormatPrintAndCalculateSums() throws IOException {
        ProductProcessor processor = new ProductProcessor();
        List<Product> products = processor.readProducts(writeSampleFile());

        Predicate<Product> expensive = p -> p.getPrice() > 5000.0;
        Predicate<Product> tooExpensive = p -> p.getPrice() > 1_000_000.0;

        List<Product> expensiveList = new ArrayList<>();
        for (Product p : products) {
            if (expensive.test(p)) {
                expensiveList.add(p);
            }
        }

        List<Product> emptyFiltered = new ArrayList<>();
        for (Product p : products) {
            if (tooExpensive.test(p)) {
                emptyFiltered.add(p);
            }
        }

        assertEquals(2, expensiveList.size());
        assertTrue(emptyFiltered.isEmpty());

        Function<Product, String> formatter = p -> p.getSku() + ": " + p.getPrice();
        List<String> printedLines = new ArrayList<>();
        Consumer<String> collectorConsumer = printedLines::add;

        for (Product p : expensiveList) {
            collectorConsumer.accept(formatter.apply(p));
        }

        assertEquals(List.of("SKU-104: 19990.0", "SKU-108: 7800.0"), printedLines);

        Calculation<Product> priceCalc = Product::getPrice;
        double allSum = processor.sum(products, priceCalc);
        double filteredSum = processor.sum(expensiveList, priceCalc);
        double emptySum = processor.sum(List.of(), priceCalc);

        assertEquals(48290.5, allSum, 0.0001);
        assertEquals(27790.0, filteredSum, 0.0001);
        assertEquals(0.0, emptySum, 0.0001);
    }
}