package com.example.pr5;

public interface Drawable {
    void draw();
    default void printInfo() {
        System.out.println("[Drawable] Объект готов к графическому отображению на холсте.");
    }
}