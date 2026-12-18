package com.example.pr11;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {

    // Настройки 2-го варианта:
    private static final String TOPIC = "shop";
    private static final int PRINTER_THREADS = 4;              
    private static final int LINES_PER_THREAD = 8;            

    private static final int RACE_THREADS = 5;                 
    private static final int ITERATIONS_PER_THREAD = 80_000;   
    private static final int EXPECTED_COUNTER = RACE_THREADS * ITERATIONS_PER_THREAD; 

    private static final int POOL_SIZE = 3;                   
    private static final int RANGE_END = 40_000;               
    private static final int SEGMENTS = 4;                     

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        System.out.println("=== ЗАДАНИЕ 1: Потоки и join ===");
        runTask1PrintThreads();

        System.out.println("\n=== ЗАДАНИЕ 2: Гонка и её устранение ===");
        runTask2RaceCondition();

        System.out.println("\n=== ЗАДАНИЕ 3: ExecutorService и Future ===");
        runTask3PrimeSegments();
    }


    public static void runTask1PrintThreads() throws InterruptedException {
        List<Thread> threads = new ArrayList<>(PRINTER_THREADS);

        for (int i = 0; i < PRINTER_THREADS; i++) {
            String threadId = "printer-" + i;
            Thread thread = new Thread(() -> {
                for (int line = 1; line <= LINES_PER_THREAD; line++) {
                    System.out.println(TOPIC + "#" + threadId + "#" + line);
                }
            }, threadId);

            threads.add(thread);
            thread.start();
        }


        for (Thread thread : threads) {
            thread.join();
        }
    }


    public static void runTask2RaceCondition() throws InterruptedException {
        UnsafeCounter unsafeCounter = new UnsafeCounter();
        SynchronizedCounter syncCounter = new SynchronizedCounter();
        AtomicCounter atomicCounter = new AtomicCounter();

        runWorkers(RACE_THREADS, () -> {
            for (int i = 0; i < ITERATIONS_PER_THREAD; i++) {
                unsafeCounter.increment();
            }
        });


        runWorkers(RACE_THREADS, () -> {
            for (int i = 0; i < ITERATIONS_PER_THREAD; i++) {
                syncCounter.increment();
            }
        });

        runWorkers(RACE_THREADS, () -> {
            for (int i = 0; i < ITERATIONS_PER_THREAD; i++) {
                atomicCounter.increment();
            }
        });

        System.out.println("Эталон:        " + EXPECTED_COUNTER);
        System.out.println("Unsafe:        " + unsafeCounter.getValue());
        System.out.println("Synchronized:  " + syncCounter.getValue());
        System.out.println("AtomicInteger: " + atomicCounter.getValue());
    }

    public static void runWorkers(int count, Runnable task) throws InterruptedException {
        List<Thread> workers = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            Thread t = new Thread(task, "worker-" + i);
            workers.add(t);
            t.start();
        }
        for (Thread t : workers) {
            t.join();
        }
    }


    public static void runTask3PrimeSegments() throws InterruptedException, ExecutionException {

        long standardCount = countPrimes(1, RANGE_END);

        ExecutorService pool = Executors.newFixedThreadPool(POOL_SIZE);
        List<Future<Long>> futures = new ArrayList<>(SEGMENTS);

        try {
            int baseSize = RANGE_END / SEGMENTS;
            int remainder = RANGE_END % SEGMENTS;
            int start = 1;

            for (int s = 0; s < SEGMENTS; s++) {
                int extra = (s < remainder) ? 1 : 0;
                int end = start + baseSize + extra - 1;
                final int segStart = start;
                final int segEnd = end;

                Callable<Long> callable = () -> countPrimes(segStart, segEnd);
                futures.add(pool.submit(callable));

                start = end + 1;
            }

            long parallelCount = 0;
            for (Future<Long> future : futures) {
                parallelCount += future.get();
            }

            System.out.println("Однопоточный эталон: " + standardCount);
            System.out.println("Сумма по сегментам:  " + parallelCount);
            System.out.println("Результаты совпали:  " + (standardCount == parallelCount));
        } finally {

            pool.shutdown();
            if (!pool.awaitTermination(10, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
            System.out.println("Пул остановлен:      " + pool.isTerminated());
        }
    }


    public static long countPrimes(int from, int to) {
        if (to < 2 || from > to) {
            return 0;
        }
        int start = Math.max(2, from);
        long count = 0;
        for (int n = start; n <= to; n++) {
            if (isPrime(n)) {
                count++;
            }
        }
        return count;
    }

    private static boolean isPrime(int n) {
        if (n < 2) {
            return false;
        }
        if (n == 2) {
            return true;
        }
        if (n % 2 == 0) {
            return false;
        }
        for (int d = 3; (long) d * d <= n; d += 2) {
            if (n % d == 0) {
                return false;
            }
        }
        return true;
    }
}

class UnsafeCounter {
    private int value = 0;

    void increment() {
        value++;
    }

    int getValue() {
        return value;
    }
}

class SynchronizedCounter {
    private int value = 0;

    synchronized void increment() {
        value++;
    }

    synchronized int getValue() {
        return value;
    }
}

class AtomicCounter {
    private final AtomicInteger value = new AtomicInteger(0);

    void increment() {
        value.incrementAndGet();
    }

    int getValue() {
        return value.get();
    }
}