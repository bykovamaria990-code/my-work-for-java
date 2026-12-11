package com.example.pr5;

public class Triangle extends Shape {
    private double a;
    private double b;
    private double c;

    public Triangle(String name, double a, double b, double c) {
        super(name);
        this.a = a;
        this.b = b;
        this.c = c;
    }

    @Override
    public double area() {
        // Формула 3: Формула Герона
        double p = (a + b + c) / 2.0;
        return Math.sqrt(p * (p - a) * (p - b) * (p - c));
    }

    @Override
    public void scale(double factor) {
        this.a *= factor;
        this.b *= factor;
        this.c *= factor;
    }

    @Override
    public void draw() {
        System.out.println("Отрисовка треугольника " + getName() + " со сторонами (" + a + ", " + b + ", " + c + ")");
    }
}