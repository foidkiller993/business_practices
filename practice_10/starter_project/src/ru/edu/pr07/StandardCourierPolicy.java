package ru.edu.pr07;

public class StandardCourierPolicy implements DeliveryPolicy {
    public static final double MAX_WEIGHT_KG = 20.0;
    // Вариант 10 (Часть А): стандартная доставка ограничена расстоянием <= 100 км
    public static final double MAX_DISTANCE_KM = 100.0;
    public static final double MIN_COST = 500.0;
    public static final double RATE_PER_KM = 50.0;

    @Override
    public boolean supports(DeliveryRequest request) {
        if (request == null || request.type() != DeliveryType.STANDARD) {
            return false;
        }
        return request.weightKg() >= 0 && request.weightKg() <= MAX_WEIGHT_KG
                && request.distanceKm() >= 0 && request.distanceKm() <= MAX_DISTANCE_KM
                && request.orderAmount() >= 0;
    }

    @Override
    public double calculateCost(DeliveryRequest request) {
        return Math.max(MIN_COST, request.distanceKm() * RATE_PER_KM);
    }
}
