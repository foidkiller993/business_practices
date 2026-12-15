package ru.edu.pr04;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class SelfCheck {
    private static int passed = 0;
    private static int failed = 0;

    private static void verify(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static boolean throwsIAE(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private static boolean throwsISE(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalStateException e) {
            return true;
        }
    }

    private static void runUnitTests() {
        OrderService service = new OrderService();
        Employee emp = new Employee("E-10", "Суслов Михаил");

        Product demoMonitor = new Product("M01", "Monitor", 32990.0);
        System.out.println("DEMO Product: id=" + demoMonitor.getId()
                + ", name=" + demoMonitor.getName()
                + ", price=" + demoMonitor.getPrice());

        // 1-6: Product (R1-R3)
        verify("T01 Product корректное создание", "M01".equals(demoMonitor.getId()) && demoMonitor.getPrice() == 32990.0);
        verify("T02 Product пустой id -> IAE (R1)", throwsIAE(() -> new Product("", "Item", 100.0)));
        verify("T03 Product null id -> IAE (R1)", throwsIAE(() -> new Product(null, "Item", 100.0)));
        verify("T04 Product пустой name -> IAE (R2)", throwsIAE(() -> new Product("P1", "  ", 100.0)));
        verify("T05 Product price = 0 -> IAE (R3)", throwsIAE(() -> new Product("X", "Y", 0.0)));
        verify("T06 Product отрицательная цена -> IAE (R3)", throwsIAE(() -> new Product("X", "Y", -50.0)));

        // 7-12: OrderItem (R4-R5)
        OrderItem item = new OrderItem(demoMonitor, 2);
        verify("T07 OrderItem.getLineTotal = 2 * 32990", Math.abs(item.getLineTotal() - 65980.0) < 0.01);
        verify("T08 OrderItem product=null -> IAE (R5)", throwsIAE(() -> new OrderItem(null, 1)));
        verify("T09 OrderItem quantity=0 -> IAE (R4)", throwsIAE(() -> new OrderItem(demoMonitor, 0)));
        verify("T10 OrderItem quantity=101 -> IAE (R4)", throwsIAE(() -> new OrderItem(demoMonitor, 101)));
        item.increase(3);
        verify("T11 OrderItem.increase(3) -> quantity=5", item.getQuantity() == 5);
        verify("T12 OrderItem.increase сверх 100 -> IAE (R4)", throwsISEOrIAE(() -> item.increase(96)));

        // 13-18: Order (R6-R11 + Вариант 10)
        verify("T13 Order(employee=null) -> NullPointerException (R6)", throwsNPE(() -> service.createOrder(null)));

        Order order = service.createOrder(emp);
        Product p1 = new Product("P1", "Keyboard", 3000.0);
        Product p2 = new Product("P2", "Mouse", 1500.0);
        order.addProduct(p1, 2);
        order.addProduct(p2, 1);
        verify("T14 Order.total пересчитывается корректно (R9)", Math.abs(order.total() - 7500.0) < 0.01);

        boolean unmodifiable = false;
        try {
            order.getItems().add(new OrderItem(p1, 1));
        } catch (UnsupportedOperationException e) {
            unmodifiable = true;
        }
        verify("T15 Order.getItems() возвращает неизменяемый список (R11)", unmodifiable);

        Order emptyOrder = service.createOrder(emp);
        verify("T16 Order.confirm() на пустом заказе -> ISE (R10)", throwsISE(emptyOrder::confirm));

        order.confirm();
        verify("T17 После confirm() добавление и удаление -> ISE (R8)",
                order.getStatus() == OrderStatus.CONFIRMED
                        && throwsISE(() -> order.addProduct(new Product("P3", "Pad", 500.0), 1))
                        && throwsISE(() -> order.removeProduct("P1")));

        Order draftOrder = service.createOrder(emp);
        draftOrder.addProduct(p1, 1);
        draftOrder.addProduct(p2, 2);
        draftOrder.removeProduct("P1");
        verify("T18 removeProduct в DRAFT удаляет позицию и обновляет total()",
                draftOrder.getItems().size() == 1 && Math.abs(draftOrder.total() - 3000.0) < 0.01);

        // 19-22: Вариант 10 (Часть А и Часть Б)
        Order v10Order = service.createOrder(emp);
        v10Order.addProduct(p1, 2);
        verify("T19 [V10-A] Повторное добавление того же productId -> IllegalStateException",
                throwsISE(() -> v10Order.addProduct(new Product("P1", "Other Name", 100.0), 1))
                        && v10Order.getItems().size() == 1);

        v10Order.addProduct(p2, 3);
        verify("T20 [V10-A] Добавление другого productId разрешено",
                v10Order.getItems().size() == 2 && Math.abs(v10Order.total() - 10500.0) < 0.01);

        verify("T21 [V10-B] addDuplicateCheck находит существующий товар",
                service.addDuplicateCheck(v10Order, "P1") && service.addDuplicateCheck(v10Order, "P2"));

        verify("T22 [V10-B] addDuplicateCheck возвращает false для отсутствующего товара",
                !service.addDuplicateCheck(v10Order, "P999") && !service.addDuplicateCheck(emptyOrder, "P1"));
    }

    private static boolean throwsISEOrIAE(Runnable action) {
        return throwsIAE(action);
    }

    private static boolean throwsNPE(Runnable action) {
        try {
            action.run();
            return false;
        } catch (NullPointerException e) {
            return true;
        }
    }

    private static void runDataDrivenTests(OrderService service, Employee emp, Path csvPath) {
        System.out.println("\n--- Data-driven проверка: " + csvPath + " ---");
        if (!Files.exists(csvPath)) {
            System.out.println("CSV файл не найден: " + csvPath);
            return;
        }
        Order order = service.createOrder(emp);
        int totalRows = 0;
        int matched = 0;

        try {
            List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty() || line.startsWith("TOTAL;")) {
                    continue;
                }
                totalRows++;
                String[] parts = line.split(";", -1);
                String pid = parts[0].trim();
                String name = parts[1].trim();
                String priceStr = parts[2].trim();
                String qtyStr = parts[3].trim();
                String expected = parts[4].trim();

                String actual;
                try {
                    double price = Double.parseDouble(priceStr);
                    int qty = Integer.parseInt(qtyStr);
                    Product prod = new Product(pid, name, price);
                    order.addProduct(prod, qty);
                    actual = "OK:qty=" + qty;
                } catch (IllegalStateException e) {
                    actual = "ERROR:IllegalStateException";
                } catch (Exception e) {
                    actual = "SKIP";
                }

                boolean isMatch = actual.equals(expected)
                        || (expected.startsWith("SKIP:") && "SKIP".equals(actual));
                if (isMatch) {
                    matched++;
                }
                System.out.println("Row " + i + ": " + pid + " (" + name + ") -> " + actual
                        + " (expected=" + expected + ")");
            }
            System.out.printf(Locale.US, "CSV Summary: matched=%d/%d, positions=%d, total=%.2f%n",
                    matched, totalRows, order.getItems().size(), order.total());
        } catch (Exception e) {
            System.out.println("Ошибка чтения CSV: " + e.getMessage());
        }
    }

    private static void runInteractiveMode(OrderService service, Employee emp) {
        Order order = service.createOrder(emp);
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        System.out.println("\nИнтерактивный режим заказа (id;name;price;qty), 'confirm' или 'exit':");
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if ("exit".equalsIgnoreCase(line)) {
                break;
            }
            if ("confirm".equalsIgnoreCase(line)) {
                try {
                    order.confirm();
                    System.out.println("Заказ подтверждён: status=" + order.getStatus()
                            + ", items=" + order.getItems().size()
                            + ", total=" + order.total());
                } catch (Exception e) {
                    System.out.println("Ошибка подтверждения: " + e.getMessage());
                }
                continue;
            }
            String[] p = line.split(";", -1);
            if (p.length != 4) {
                System.out.println("Формат: id;name;price;qty");
                continue;
            }
            try {
                Product prod = new Product(p[0].trim(), p[1].trim(), Double.parseDouble(p[2].trim()));
                order.addProduct(prod, Integer.parseInt(p[3].trim()));
                System.out.printf(Locale.US, "Добавлено. Позиций: %d, сумма: %.2f%n",
                        order.getItems().size(), order.total());
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        runUnitTests();
        System.out.println("\nUNIT TESTS SUMMARY: " + passed + " / " + (passed + failed) + " PASS");
        if (failed > 0) {
            System.exit(1);
        }

        OrderService service = new OrderService();
        Employee emp = new Employee("E-10", "Суслов Михаил");
        Path csv = Path.of("data", "sample.csv");
        if (!Files.exists(csv)) {
            csv = Path.of("..", "data", "sample.csv");
        }
        runDataDrivenTests(service, emp, csv);

        for (String arg : args) {
            if ("--interactive".equals(arg)) {
                runInteractiveMode(service, emp);
            }
        }
    }
}
