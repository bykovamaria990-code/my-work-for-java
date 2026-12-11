package com.example.pr5;

public class Rect extends Shape {
    private double width;
    private double height;

    public Rect(String name, double width, double height) {
        super(name);
        this.width = width;
        this.height = height;
    }

    @Override
    public double area() {
        // Формула 2: Площадь прямоугольника = ширина * высота
        return width * height;
    }

    @Override
    public void scale(double factor) {
        this.width *= factor;
        this.height *= factor;
    }

    @Override
    public void draw() {
        System.out.println("Отрисовка прямоугольника " + getName() + " (" + width + "x" + height + ")");
    }
}