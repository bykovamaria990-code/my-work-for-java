package com.example.pr5;

public class Main {
    public static void main(String[] args) {
        // Создаем объекты наследников
        Shape circle = new Circle("Малый Круг", 3.0);          // area = 28.27
        Shape rect = new Rect("Стандартный Прямоугольник", 4.0, 5.0); // area = 20.00
        Shape triangle = new Triangle("Египетский Треугольник", 3.0, 4.0, 5.0); // area = 6.00

        // Массив базового типа для сервиса
        Shape[] shapeCanvas = { circle, rect, triangle };
        ShapeService service = new ShapeService(shapeCanvas);

        // Полиморфные массивы интерфейсных типов (Пункт 4 и 5 общего задания)
        Drawable[] drawables = { (Drawable) circle, (Drawable) rect, (Drawable) triangle };
        Scalable[] scalables = { (Scalable) circle, (Scalable) rect, (Scalable) triangle };

        service.processDrawables(drawables);
        service.processScalables(scalables, 1.5); // Масштабируем

        System.out.println("\n==================================================");
        System.out.println("   РАБОТА С ФУНКЦИОНАЛЬНЫМИ ИНТЕРФЕЙСАМИ И ЛЯМБДАМИ");
        System.out.println("==================================================");

        // 1. Тестирование Calculation (Пункт 2: Анонимный класс vs Лямбда)
        // Способ А: Анонимный класс
        Calculation anonymousCalc = new Calculation() {
            @Override
            public double calculate(Shape shape) {
                return shape.area();
            }
        };
        double sumAnonymous = service.aggregateSum(anonymousCalc);

        // Способ Б: Лямбда-выражение
        Calculation lambdaCalc = s -> s.area();
        double sumLambda = service.aggregateSum(lambdaCalc);

        System.out.printf("Сумма площадей (Анонимный класс): %.2f%n", sumAnonymous);
        System.out.printf("Сумма площадей (Лямбда-выражение): %.2f%n", sumLambda);
        System.out.println("Совпадение сумм подтверждено: " + (sumAnonymous == sumLambda));

        // 2. Тестирование Selection (Пункт 3: Захват локальной переменной порога)
        System.out.println("\n--- Отбор фигур по разным порогам площади ---");
        
        // Первый порог
        double firstThreshold = 30.0; // Переменная должна быть effectively final
        System.out.println("Порог отбора площади > " + firstThreshold + ":");
        service.filterAndPrint(s -> s.area() > firstThreshold);

        // Второй порог (для демонстрации пустого результата)
        double secondThreshold = 1000.0;
        System.out.println("Порог отбора площади > " + secondThreshold + ":");
        service.filterAndPrint(s -> s.area() > secondThreshold);

        // 3. Тестирование Ссылки на метод через Runnable (Пункт 4)
        // Присваиваем ссылку на метод переменной типа Runnable
        Runnable report = service::printReport;
        
        // Вызываем метод run() без запуска в отдельном потоке
        report.run();
    }
}