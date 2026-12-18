package com.example.pr10;

import java.util.Locale;
import java.util.Objects;

public class Product {
    protected final String name;
    protected final String cat;
    protected final long priceKopecks;

    public Product(String name, String cat, long priceKopecks) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название товара не должно быть пустым");
        }
        if (cat == null || cat.isBlank()) {
            throw new IllegalArgumentException("Категория товара не должна быть пустой");
        }
        if (priceKopecks < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        }
        this.name = name;
        this.cat = cat;
        this.priceKopecks = priceKopecks;
    }

    public String getName() {
        return name;
    }

    public String getCat() {
        return cat;
    }

    public long getPriceKopecks() {
        return priceKopecks;
    }

    public double getPriceRubles() {
        return priceKopecks / 100.0;
    }

    public String formatPriceRubles() {
        long rubles = priceKopecks / 100;
        long kopecks = Math.abs(priceKopecks % 100);
        return String.format(Locale.ROOT, "%d.%02d руб.", rubles, kopecks);
    }

    @Override
    public String toString() {
        return "Product{name='" + name + "', cat='" + cat + "', price=" + formatPriceRubles() + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product product)) return false;
        return priceKopecks == product.priceKopecks
                && Objects.equals(name, product.name)
                && Objects.equals(cat, product.cat);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, cat, priceKopecks);
    }
}