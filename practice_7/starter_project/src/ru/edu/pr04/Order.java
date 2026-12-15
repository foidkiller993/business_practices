package ru.edu.pr04;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public class Order {
    private final Employee employee;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status = OrderStatus.DRAFT;

    public Order(Employee employee) {
        this.employee = Objects.requireNonNull(employee, "employee is null");
    }

    public void addProduct(Product product, int quantity) {
        ensureDraft();
        if (product == null) {
            throw new IllegalArgumentException("product is null");
        }
        // Вариант 10 (Часть А): запрет объединения — дубликаты отклоняются IllegalStateException
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getProduct().getId().equals(product.getId())) {
                throw new IllegalStateException("duplicate product in order: " + product.getId());
            }
        }
        items.add(new OrderItem(product, quantity));
    }

    public void removeProduct(String productId) {
        ensureDraft();
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("productId is null or blank");
        }
        Iterator<OrderItem> it = items.iterator();
        while (it.hasNext()) {
            OrderItem current = it.next();
            if (current.getProduct().getId().equals(productId)) {
                it.remove();
            }
        }
    }

    public double total() {
        double sum = 0.0;
        for (int i = 0; i < items.size(); i++) {
            sum += items.get(i).getLineTotal();
        }
        return sum;
    }

    public void confirm() {
        ensureDraft();
        if (items.isEmpty()) {
            throw new IllegalStateException("order is empty");
        }
        this.status = OrderStatus.CONFIRMED;
    }

    private void ensureDraft() {
        if (status != OrderStatus.DRAFT) {
            throw new IllegalStateException("order is already confirmed");
        }
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Employee getEmployee() {
        return employee;
    }
}
