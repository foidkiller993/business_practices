package ru.edu.pr06;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Warehouse {
    private final Map<String, StockItem> items = new HashMap<>();
    private final List<StockMovement> movements = new ArrayList<>();
    // Вариант 10 (Часть Б): счётчик заменённых позиций при addItem с существующим кодом
    private int replacedCount = 0;

    // Вариант 10 (Часть А): дубликат кода не бросает исключение, а заменяет существующую позицию
    public void addItem(StockItem item) {
        if (item == null) {
            throw new IllegalArgumentException("item is null");
        }
        if (items.containsKey(item.getCode())) {
            replacedCount++;
        }
        items.put(item.getCode(), item);
    }

    public void receive(String code, int q) {
        if (code == null) {
            throw new IllegalArgumentException("code is null");
        }
        StockItem item = items.get(code);
        if (item == null) {
            throw new IllegalArgumentException("code not found: " + code);
        }
        item.increase(q);
        movements.add(new StockMovement(code, MovementType.RECEIVE, q));
    }

    public void issue(String code, int q) {
        if (code == null) {
            throw new IllegalArgumentException("code is null");
        }
        StockItem item = items.get(code);
        if (item == null) {
            throw new IllegalArgumentException("code not found: " + code);
        }
        item.decrease(q);
        movements.add(new StockMovement(code, MovementType.ISSUE, q));
    }

    public List<StockItem> findByCategory(Category c) {
        List<StockItem> copy = new ArrayList<>();
        if (c == null) {
            return copy;
        }
        for (StockItem item : items.values()) {
            if (item.getCategory() == c) {
                copy.add(item);
            }
        }
        return copy;
    }

    public Map<Category, Integer> totalsByCategory() {
        Map<Category, Integer> totals = new HashMap<>();
        for (StockItem item : items.values()) {
            Category c = item.getCategory();
            Integer cur = totals.get(c);
            totals.put(c, (cur == null ? 0 : cur) + item.getQuantity());
        }
        return totals;
    }

    // Вариант 10 (Часть Б): количество заменённых позиций
    public int addReplacedCount() {
        return replacedCount;
    }

    public static int addReplacedCount(Warehouse wh) {
        if (wh == null) {
            throw new IllegalArgumentException("warehouse is null");
        }
        return wh.replacedCount;
    }

    public int itemsCount() {
        return items.size();
    }

    public int movementsCount() {
        return movements.size();
    }

    public StockItem getItem(String code) {
        return items.get(code);
    }
}
