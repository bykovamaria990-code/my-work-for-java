package com.example.pr7;

import java.util.List;

public class StoreUtils {
    // PECS: список выступает как Producer (? extends T)
    public static <T extends Comparable<? super T>> T min(List<? extends T> list) {
        if (list == null || list.isEmpty()) {
            throw new IllegalArgumentException("Список не должен быть пустым");
        }
        T minimum = list.get(0);
        for (int i = 1; i < list.size(); i++) {
            T current = list.get(i);
            if (current.compareTo(minimum) < 0) {
                minimum = current;
            }
        }
        return minimum;
    }
}