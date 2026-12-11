package com.example.pr5;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тестирование лабораторной №5 (Фигуры)")
public class ShapeTest {

    private Shape circle;
    private Shape rect;
    private Shape triangle;
    private ShapeService service;

    @BeforeEach
    public void setUp() {
        circle = new Circle("Малый Круг", 3.0);
        rect = new Rect("Стандартный Прямоугольник", 4.0, 5.0);
        triangle = new Triangle("Египетский Треугольник", 3.0, 4.0, 5.0);

        Shape[] shapes = { circle, rect, triangle };
        service = new ShapeService(shapes);
    }

    @Test
    @DisplayName("Проверка правильности расчёта площади area()")
    public void testAreaCalculations() {
        // Круг: PI * r^2 = PI * 9 ≈ 28.2743
        assertEquals(Math.PI * 9, circle.area(), 0.001);
        // Прямоугольник: 4 * 5 = 20.0
        assertEquals(20.0, rect.area(), 0.001);
        // Треугольник (3,4,5): полупериметр 6, площадь 6.0
        assertEquals(6.0, triangle.area(), 0.001); // или area() в зависимости от твоего метода
    }

    @Test
    @DisplayName("Проверка масштабирования scale()")
    public void testScaling() {
        circle.scale(2.0);
        assertEquals(Math.PI * 36, circle.area(), 0.001);

        rect.scale(1.5);
        assertEquals(45.0, rect.area(), 0.001);
    }

    @Test
    @DisplayName("Проверка совпадения: Анонимный класс vs Лямбда")
    public void testCalculationEquals() {
        Calculation anonCalc = new Calculation() {
            @Override
            public double calculate(Shape shape) {
                return shape.area();
            }
        };

        Calculation lambdaCalc = shape -> shape.area();

        double sumAnon = service.aggregateSum(anonCalc);
        double sumLambda = service.aggregateSum(lambdaCalc);

        assertEquals(sumAnon, sumLambda, 0.000001, "Суммы анонимного класса и лямбды должны совпадать!");
    }

    @Test
    @DisplayName("Проверка фильтрации Selection и порогов")
    public void testSelectionFiltering() {
        double threshold = 25.0; // effectively final
        Selection selectOver25 = shape -> shape.area() > threshold;

        assertTrue(selectOver25.test(circle), "Круг должен пройти порог > 25.0");
        assertFalse(selectOver25.test(rect), "Прямоугольник не должен пройти порог > 25.0");
        assertFalse(selectOver25.test(triangle), "Треугольник не должен пройти порог > 25.0");
    }

    @Test
    @DisplayName("Проверка ссылки на метод Runnable")
    public void testMethodReferenceRunnable() {
        Runnable runner = service::printReport;
        assertDoesNotThrow(runner::run);
    }
}