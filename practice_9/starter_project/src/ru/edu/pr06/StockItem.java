package ru.edu.pr06;

import java.util.Objects;

public class StockItem {
    private final String code;
    private final String name;
    private final Category category;
    private int quantity;

    public StockItem(String code, String name, Category category, int quantity) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("code is null or blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is null or blank");
        }
        if (category == null) {
            throw new IllegalArgumentException("category is null");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("quantity must be >= 0");
        }
        this.code = code.trim();
        this.name = name.trim();
        this.category = category;
        this.quantity = quantity;
    }

    public void increase(int q) {
        if (q <= 0) {
            throw new IllegalArgumentException("q must be > 0");
        }
        this.quantity += q;
    }

    public void decrease(int q) {
        if (q <= 0) {
            throw new IllegalArgumentException("q must be > 0");
        }
        if (this.quantity - q < 0) {
            throw new IllegalArgumentException("quantity cannot become negative");
        }
        this.quantity -= q;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StockItem that = (StockItem) o;
        return Objects.equals(code, that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return "StockItem{code='" + code + "', name='" + name + "', category=" + category + ", qty=" + quantity + "}";
    }
}
