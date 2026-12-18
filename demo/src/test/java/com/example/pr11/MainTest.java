package com.example.pr11;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    @Test
    void task1PrintsExpectedLinesInValidFormat() throws InterruptedException {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));

        try {
            Main.runTask1PrintThreads();
        } finally {
            System.setOut(originalOut);
        }

        String output = buffer.toString().trim();
        List<String> lines = Arrays.asList(output.split("\\R"));

        assertEquals(32, lines.size());

        for (String line : lines) {
            assertTrue(
                    line.matches("shop#printer-[0-3]#[1-8]"),
                    "Неожиданный формат строки: " + line
            );
        }
    }

    @Test
    void task2SynchronizedAndAtomicMatchExpected400000() throws InterruptedException {
        SynchronizedCounter syncCounter = new SynchronizedCounter();
        AtomicCounter atomicCounter = new AtomicCounter();

        Main.runWorkers(5, () -> {
            for (int i = 0; i < 80_000; i++) {
                syncCounter.increment();
                atomicCounter.increment();
            }
        });

        assertEquals(400_000, syncCounter.getValue());
        assertEquals(400_000, atomicCounter.getValue());
    }

    @Test
    void countPrimesHandlesEdgeCasesAndRanges() {
        assertEquals(0, Main.countPrimes(-10, 1));
        assertEquals(0, Main.countPrimes(10, 5));
        assertEquals(4, Main.countPrimes(1, 10)); // 2, 3, 5, 7
        assertEquals(25, Main.countPrimes(1, 100));
    }

    @Test
    void task3CompletesWithoutHangingAndMatchesSingleThreadStandard()
            throws InterruptedException, ExecutionException {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));

        try {
            Main.runTask3PrimeSegments();
        } finally {
            System.setOut(originalOut);
        }

        String console = buffer.toString();
        assertTrue(console.contains("Результаты совпали:  true"));
        assertTrue(console.contains("Пул остановлен:      true"));
    }
}