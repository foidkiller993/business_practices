package ru.edu.pr07;

public class ExpressPolicy implements DeliveryPolicy {
    public static final double MAX_WEIGHT_KG = 10.0;
    public static final double BASE_MIN_COST = 1000.0;
    public static final double RATE_PER_KM = 100.0;
    public static final double AMOUNT_COEFF = 0.01;

    @Override
    public boolean supports(DeliveryRequest request) {
        if (request == null || request.type() != DeliveryType.EXPRESS) {
            return false;
        }
        return request.weightKg() >= 0 && request.weightKg() <= MAX_WEIGHT_KG
                && request.distanceKm() >= 0
                && request.orderAmount() >= 0;
    }

    @Override
    public double calculateCost(DeliveryRequest request) {
        return Math.max(BASE_MIN_COST, request.distanceKm() * RATE_PER_KM)
                + request.orderAmount() * AMOUNT_COEFF;
    }
}
