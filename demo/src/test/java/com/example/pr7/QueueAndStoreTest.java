package com.example.pr7;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QueueAndStoreTest {

    @Test
    void shouldEnqueueDequeueAndWrapAroundRingBuffer() {
        Queue<String> queue = new Queue<>(3);
        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());

        queue.enqueue("Покупатель 1");
        queue.enqueue("Покупатель 2");
        queue.enqueue("Покупатель 3");
        assertEquals("Покупатель 1", queue.peek());
        assertEquals(3, queue.size());

        // Кольцевой сдвиг (tail переходит через 0) и расширение массива (resize)
        assertEquals("Покупатель 1", queue.dequeue());
        queue.enqueue("Покупатель 4");
        queue.enqueue("Покупатель 5");
        queue.enqueue("Покупатель 6");

        assertEquals(5, queue.size());
        assertEquals("Покупатель 2", queue.dequeue());
        assertEquals("Покупатель 3", queue.dequeue());
        assertEquals("Покупатель 4", queue.dequeue());
        assertEquals("Покупатель 5", queue.dequeue());
        assertEquals("Покупатель 6", queue.dequeue());
        assertTrue(queue.isEmpty());
    }

    @Test
    void shouldThrowEmptyQueueExceptionOnEmptyQueue() {
        Queue<Product> queue = new Queue<>();

        assertThrows(EmptyQueueException.class, queue::dequeue);
        assertThrows(EmptyQueueException.class, queue::peek);
    }

    @Test
    void shouldFindMinimumWithStoreUtilsMin() {
        Product milk = new Product("Молоко", 95);
        Product bread = new Product("Хлеб", 48);
        Product coffee = new Product("Кофе", 650);

        Product cheapest = StoreUtils.min(Arrays.asList(milk, bread, coffee));
        assertEquals(bread, cheapest);
        assertEquals(48, cheapest.getPriceRub());

        assertThrows(IllegalArgumentException.class, () -> StoreUtils.min(Collections.emptyList()));
    }

    @Test
    void shouldCreatePairWithFactoryMethodOf() {
        Product apple = new Product("Яблоки", 120);
        Pair<Product, Integer> itemWithStock = Pair.of(apple, 25);

        assertEquals(apple, itemWithStock.getFirst());
        assertEquals(25, itemWithStock.getSecond());
    }

    @Test
    void shouldSupportPecsMethodsEnqueueAllAndDrainTo() {
        // Producer Extends (? extends T)
        List<Product> products = Arrays.asList(
                new Product("Вода", 35),
                new Product("Чай", 180)
        );
        Queue<Object> generalQueue = new Queue<>();
        generalQueue.enqueueAll(products);

        assertEquals(2, generalQueue.size());
        assertEquals("Вода (35 руб.)", generalQueue.peek().toString());

        // Consumer Super (? super T)
        Queue<Product> productQueue = new Queue<>();
        productQueue.enqueueAll(products);

        List<Object> targetList = new ArrayList<>();
        productQueue.drainTo(targetList);

        assertTrue(productQueue.isEmpty());
        assertEquals(2, targetList.size());
        assertEquals(products, targetList);
    }
}