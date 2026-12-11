package com.example.pr8;

@FunctionalInterface
public interface Calculation<T> {
    double calculate(T value);
}