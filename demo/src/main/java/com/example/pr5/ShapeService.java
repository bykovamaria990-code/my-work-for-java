package com.example.pr5;

public class ShapeService {
    private final Shape[] shapes;

    public ShapeService(Shape[] shapes) {
        this.shapes = shapes;
    }

    // Пункт 4 общего задания: Полиморфная работа с интерфейсными типами
    public void processDrawables(Drawable[] drawables) {
        System.out.println("=== Отрисовка объектов ===");
        for (Drawable d : drawables) {
            d.draw();
            d.printInfo(); // Вызов default-метода
        }
    }

    public void processScalables(Scalable[] scalables, double factor) {
        System.out.println("\n=== Масштабирование объектов (коэффициент: " + factor + ") ===");
        for (Scalable s : scalables) {
            s.scale(factor);
        }
    }

    // Раздел "Лямбды", Пункт 2: Агрегирование сумм через переданный функциональный интерфейс
    public double aggregateSum(Calculation calc) {
        double total = 0;
        for (Shape s : shapes) {
            // Вызываем логику переданной лямбды/анонимного класса, а не напрямую area()
            total += calc.calculate(s);
        }
        return total;
    }

    // Раздел "Лямбды", Пункт 3: Фильтрация объектов по условию (Selection)
    public void filterAndPrint(Selection selection) {
        boolean found = false;
        for (Shape s : shapes) {
            if (selection.test(s)) {
                System.out.println("  [Пройден отбор] " + s.getName() + " -> Площадь: " + String.format("%.2f", s.area()));
                found = true;
            }
        }
        if (!found) {
            System.out.println("  [Результат отбора пуст: ни одна фигура не соответствует условию]");
        }
    }

    // Раздел "Лямбды", Пункт 4: Метод для ссылки на метод
    public void printReport() {
        System.out.println("\n===== ИТОГОВЫЙ ОТЧЁТ ПО ГЕОМЕТРИЧЕСКИМ ФИГУРАМ =====");
        for (Shape s : shapes) {
            System.out.println(s);
        }
        System.out.println("====================================================");
    }
}