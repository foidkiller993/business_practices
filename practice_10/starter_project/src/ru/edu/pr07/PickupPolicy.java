package ru.edu.pr07;

public class PickupPolicy implements DeliveryPolicy {
    @Override
    public boolean supports(DeliveryRequest request) {
        return request != null && request.type() == DeliveryType.PICKUP
                && request.distanceKm() >= 0 && request.weightKg() >= 0 && request.orderAmount() >= 0;
    }

    @Override
    public double calculateCost(DeliveryRequest request) {
        return 0.0;
    }
}
