package com.example.pr7;

import java.util.Collection;

public class Queue<T> {
    private Object[] elements;
    private int head;
    private int tail;
    private int size;

    public Queue() {
        this(8);
    }

    public Queue(int initialCapacity) {
        if (initialCapacity <= 0) {
            throw new IllegalArgumentException("Вместимость должна быть больше нуля");
        }
        this.elements = new Object[initialCapacity];
        this.head = 0;
        this.tail = 0;
        this.size = 0;
    }

    public void enqueue(T item) {
        if (size == elements.length) {
            resize(elements.length * 2);
        }
        elements[tail] = item;
        tail = (tail + 1) % elements.length;
        size++;
    }

    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (isEmpty()) {
            throw new EmptyQueueException("Невозможно извлечь элемент: очередь пуста");
        }
        T item = (T) elements[head];
        elements[head] = null; // помощь сборщику мусора
        head = (head + 1) % elements.length;
        size--;
        return item;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        if (isEmpty()) {
            throw new EmptyQueueException("Невозможно просмотреть элемент: очередь пуста");
        }
        return (T) elements[head];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    // PECS: Producer Extends — читаем элементы из источника и добавляем в очередь
    public void enqueueAll(Iterable<? extends T> source) {
        for (T item : source) {
            enqueue(item);
        }
    }

    // PECS: Consumer Super — извлекаем элементы из очереди и передаём в коллекцию-приёмник
    public void drainTo(Collection<? super T> target) {
        while (!isEmpty()) {
            target.add(dequeue());
        }
    }

    private void resize(int newCapacity) {
        Object[] newArray = new Object[newCapacity];
        for (int i = 0; i < size; i++) {
            newArray[i] = elements[(head + i) % elements.length];
        }
        elements = newArray;
        head = 0;
        tail = size;
    }

    @Override
    public String toString() {
        if (isEmpty()) {
            return "Queue[]";
        }
        StringBuilder sb = new StringBuilder("Queue[");
        for (int i = 0; i < size; i++) {
            sb.append(elements[(head + i) % elements.length]);
            if (i < size - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}