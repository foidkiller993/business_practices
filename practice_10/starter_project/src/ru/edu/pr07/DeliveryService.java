package ru.edu.pr07;

import java.util.ArrayList;
import java.util.List;

public class DeliveryService {
    private final DeliveryPolicyFactory factory;

    public DeliveryService(DeliveryPolicyFactory factory) {
        if (factory == null) {
            throw new IllegalArgumentException("DeliveryPolicyFactory must not be null");
        }
        this.factory = factory;
    }

    public double calculate(DeliveryRequest r) {
        if (r == null || r.type() == null) {
            throw new IllegalArgumentException("DeliveryRequest and type must not be null");
        }
        DeliveryPolicy policy = factory.get(r.type());
        if (!policy.supports(r)) {
            throw new IllegalArgumentException("Unsupported delivery request: " + r);
        }
        return policy.calculateCost(r);
    }

    // Вариант 10 (Часть Б): список причин, по которым каждый тип доставки не поддерживает запрос
    public List<String> addUnsupportedReasons(DeliveryRequest r) {
        List<String> reasons = new ArrayList<>();
        if (r == null) {
            reasons.add("Запрос равен null");
            return reasons;
        }
        if (r.distanceKm() < 0) {
            reasons.add("ALL: расстояние < 0");
        }
        if (r.weightKg() < 0) {
            reasons.add("ALL: вес < 0");
        }
        if (r.orderAmount() < 0) {
            reasons.add("ALL: сумма заказа < 0");
        }

        DeliveryPolicy standard = factory.get(DeliveryType.STANDARD);
        if (!standard.supports(new DeliveryRequest(DeliveryType.STANDARD, r.distanceKm(), r.weightKg(), r.orderAmount()))) {
            if (r.weightKg() > StandardCourierPolicy.MAX_WEIGHT_KG) {
                reasons.add("STANDARD: вес > 20");
            }
            if (r.distanceKm() > StandardCourierPolicy.MAX_DISTANCE_KM) {
                reasons.add("STANDARD: расстояние > 100");
            }
        }

        DeliveryPolicy express = factory.get(DeliveryType.EXPRESS);
        if (!express.supports(new DeliveryRequest(DeliveryType.EXPRESS, r.distanceKm(), r.weightKg(), r.orderAmount()))) {
            if (r.weightKg() > ExpressPolicy.MAX_WEIGHT_KG) {
                reasons.add("EXPRESS: вес > 10");
            }
        }

        return reasons;
    }
}
