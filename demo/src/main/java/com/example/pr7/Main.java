package com.example.pr7;

import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // 1. Поставка товаров в магазин и поиск самого дешёвого
        List<Product> products = Arrays.asList(
                new Product("Молоко", 95),
                new Product("Хлеб", 48),
                new Product("Сыр", 320)
        );
        Product cheapest = StoreUtils.min(products);
        Pair<Product, Integer> stockCard = Pair.of(cheapest, 50);

        System.out.println("Поставка: " + products);
        System.out.println("Минимальная цена: " + cheapest);
        System.out.println("Карточка товара (Товар : Остаток): " + stockCard);

        // 2. Очередь покупателей на кассе
        Queue<String> cashDesk = new Queue<>(2);
        cashDesk.enqueue("Анна");
        cashDesk.enqueue("Иван");
        System.out.println("\nОчередь на кассе: " + cashDesk);

        System.out.println("Обслужен: " + cashDesk.dequeue());
        cashDesk.enqueue("Мария");
        System.out.println("Очередь после прихода нового покупателя: " + cashDesk);
    }
}