package com.example.pr5;

public abstract class Shape implements Drawable, Scalable {
    private final String name;

    public Shape(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    // Абстрактный метод расчёта (Пункт 1)
    public abstract double area();

    @Override
    public String toString() {
        return String.format("Фигура: %s (Расчётная площадь: %.2f)", name, area());
    }
}