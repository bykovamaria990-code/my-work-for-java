package com.example.pr7;

public class Product implements Comparable<Product> {
    private final String name;
    private final int priceRub; // цена в рублях (целое число)

    public Product(String name, int priceRub) {
        this.name = name;
        this.priceRub = priceRub;
    }

    public String getName() {
        return name;
    }

    public int getPriceRub() {
        return priceRub;
    }

    @Override
    public int compareTo(Product other) {
        return Integer.compare(this.priceRub, other.priceRub);
    }

    @Override
    public String toString() {
        return name + " (" + priceRub + " руб.)";
    }
}