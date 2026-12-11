package com.example.pr5;

public class Circle extends Shape {
    private double radius;

    public Circle(String name, double radius) {
        super(name);
        this.radius = radius;
    }

    @Override
    public double area() {
        // Формула 1: Площадь круга = PI * r^2
        return Math.PI * radius * radius;
    }

    @Override
    public void scale(double factor) {
        this.radius *= factor;
    }

    @Override
    public void draw() {
        System.out.println("Отрисовка круга " + getName() + " с радиусом " + radius);
    }
}