package ru.edu.pr04;

import java.util.List;

public class OrderService {

    public Order createOrder(Employee employee) {
        return new Order(employee);
    }

    // Вариант 10 (Часть Б): проверка наличия товара с заданным id циклом по order.getItems()
    public boolean addDuplicateCheck(Order order, String productId) {
        if (order == null || productId == null || productId.isBlank()) {
            return false;
        }
        List<OrderItem> list = order.getItems();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getProduct().getId().equals(productId)) {
                return true;
            }
        }
        return false;
    }
}
