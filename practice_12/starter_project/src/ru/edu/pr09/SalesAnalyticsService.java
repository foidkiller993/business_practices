package ru.edu.pr09;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class SalesAnalyticsService {

    // Вариант 10 (Часть А): порог «очень крупной» сделки = 300000.0
    public static final double VERY_LARGE_THRESHOLD = 300_000.0;

    public List<Sale> topSales(List<Sale> sales, double min, int limit) {
        if (sales == null || limit <= 0) {
            return List.of();
        }
        return sales.stream()
                .filter(s -> s != null && s.amount() >= min)
                .sorted(Comparator.comparingDouble(Sale::amount).reversed()
                        .thenComparing(Sale::manager))
                .limit(limit)
                .collect(Collectors.toList());
    }

    // Вариант 10 (Часть А): выборка «только очень крупных» сделок с порогом 300000.0
    public List<Sale> topSales(List<Sale> sales, int limit) {
        return topSales(sales, VERY_LARGE_THRESHOLD, limit);
    }

    // Вариант 10 (Часть Б): персональный топ-N продаж заданного менеджера (по убыванию)
    public List<Sale> topSalesByManager(List<Sale> sales, String manager, int limit) {
        if (sales == null || manager == null || limit <= 0) {
            return List.of();
        }
        return sales.stream()
                .filter(s -> s != null && manager.equals(s.manager()))
                .sorted(Comparator.comparingDouble(Sale::amount).reversed()
                        .thenComparing(Sale::id))
                .limit(limit)
                .collect(Collectors.toList());
    }

    public Optional<Sale> maxSale(List<Sale> sales) {
        if (sales == null) {
            return Optional.empty();
        }
        return sales.stream()
                .filter(s -> s != null)
                .max(Comparator.comparingDouble(Sale::amount));
    }

    public Map<String, Double> totalsByManager(List<Sale> sales) {
        if (sales == null) {
            return Map.of();
        }
        return sales.stream()
                .filter(s -> s != null)
                .collect(Collectors.groupingBy(
                        Sale::manager,
                        Collectors.summingDouble(Sale::amount)
                ));
    }

    public double averageByRegion(List<Sale> sales, String region) {
        if (sales == null || region == null) {
            return 0.0;
        }
        return sales.stream()
                .filter(s -> s != null && region.equals(s.region()))
                .mapToDouble(Sale::amount)
                .average()
                .orElse(0.0);
    }
}
