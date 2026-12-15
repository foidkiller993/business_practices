package ru.edu.pr06;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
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

    private static boolean throwsIAE(Runnable r) {
        try {
            r.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private static void runUnitTests() {
        StockItem nb = new StockItem("NB-01", "Notebook", Category.COMPUTER, 12);
        System.out.println("DEMO StockItem: " + nb);

        verify("T01 StockItem корректное создание", nb.getQuantity() == 12);
        verify("T02 StockItem quantity=-1 -> IAE", throwsIAE(() -> new StockItem("X", "Bad", Category.COMPUTER, -1)));

        nb.increase(5);
        verify("T03 StockItem.increase(5) -> 17", nb.getQuantity() == 17);
        verify("T04 StockItem.increase(0) -> IAE", throwsIAE(() -> nb.increase(0)));

        nb.decrease(5);
        verify("T05 StockItem.decrease(5) -> 12", nb.getQuantity() == 12);
        verify("T06 StockItem.decrease(13) -> IAE (R2)", throwsIAE(() -> nb.decrease(13)));

        Warehouse wh = new Warehouse();
        wh.addItem(new StockItem("NB-01", "Notebook", Category.COMPUTER, 12));
        verify("T07 Warehouse.addItem -> itemsCount == 1", wh.itemsCount() == 1);

        // Тест 8 адаптирован под Вариант 10: дубликат заменяет позицию
        wh.addItem(new StockItem("NB-01", "Notebook Pro", Category.COMPUTER, 15));
        verify("T08 [V10-A] addItem дубликат заменяет позицию без исключения",
                wh.itemsCount() == 1 && wh.getItem("NB-01").getQuantity() == 15 && Warehouse.addReplacedCount(wh) == 1);

        verify("T09 Warehouse.addItem(null) -> IAE", throwsIAE(() -> wh.addItem(null)));

        wh.receive("NB-01", 5);
        verify("T10 receive(NB-01, 5) -> qty=20, movements=1",
                wh.getItem("NB-01").getQuantity() == 20 && wh.movementsCount() == 1);
        verify("T11 receive несуществующего кода -> IAE", throwsIAE(() -> wh.receive("XX-99", 5)));

        wh.issue("NB-01", 3);
        verify("T12 issue(NB-01, 3) -> qty=17, movements=2",
                wh.getItem("NB-01").getQuantity() == 17 && wh.movementsCount() == 2);
        verify("T13 issue больше остатка -> IAE", throwsIAE(() -> wh.issue("NB-01", 100)));
        verify("T14 issue несуществующего кода -> IAE", throwsIAE(() -> wh.issue("XX-99", 3)));

        wh.addItem(new StockItem("PC-01", "Workstation", Category.COMPUTER, 4));
        wh.addItem(new StockItem("MN-01", "Monitor", Category.DISPLAY, 7));
        wh.addItem(new StockItem("KB-01", "Keyboard", Category.PERIPHERAL, 20));

        List<StockItem> computers = wh.findByCategory(Category.COMPUTER);
        verify("T15 findByCategory(COMPUTER) -> 2 позиции", computers.size() == 2);
        verify("T16 findByCategory(NETWORK) -> пустой список", wh.findByCategory(Category.NETWORK).isEmpty());

        computers.clear();
        verify("T17 Модификация списка findByCategory не меняет склад (R5)",
                wh.findByCategory(Category.COMPUTER).size() == 2);

        Map<Category, Integer> totals = wh.totalsByCategory();
        verify("T18 totalsByCategory: COMPUTER=21, DISPLAY=7, PERIPHERAL=20",
                totals.get(Category.COMPUTER) == 21
                        && totals.get(Category.DISPLAY) == 7
                        && totals.get(Category.PERIPHERAL) == 20);

        // 19-22: Вариант 10 (Часть А и Часть Б)
        Warehouse v10Wh = new Warehouse();
        v10Wh.addItem(new StockItem("C1", "Old Name", Category.PERIPHERAL, 3));
        v10Wh.addItem(new StockItem("C1", "New Name", Category.NETWORK, 9));
        verify("T19 [V10-A] Позиция после замены полностью обновлена",
                "New Name".equals(v10Wh.getItem("C1").getName())
                        && v10Wh.getItem("C1").getCategory() == Category.NETWORK
                        && v10Wh.getItem("C1").getQuantity() == 9);

        v10Wh.addItem(new StockItem("C1", "V3", Category.NETWORK, 10));
        v10Wh.addItem(new StockItem("C2", "Switch", Category.NETWORK, 5));
        verify("T20 [V10-A/B] Повторная замена увеличивает счётчик, новая позиция не увеличивает",
                Warehouse.addReplacedCount(v10Wh) == 2 && v10Wh.itemsCount() == 2);

        Warehouse cleanWh = new Warehouse();
        cleanWh.addItem(new StockItem("A1", "Item A", Category.COMPUTER, 1));
        cleanWh.addItem(new StockItem("A2", "Item B", Category.DISPLAY, 2));
        verify("T21 [V10-B] addReplacedCount == 0 при добавлении только новых кодов",
                Warehouse.addReplacedCount(cleanWh) == 0);

        verify("T22 [V10-B] addReplacedCount(null) -> IAE и equals/hashCode по code",
                throwsIAE(() -> Warehouse.addReplacedCount(null))
                        && new StockItem("X1", "N1", Category.COMPUTER, 1).equals(new StockItem("X1", "N2", Category.DISPLAY, 9)));
    }

    private static void runDataDrivenTests(Path csvPath) {
        System.out.println("\n--- Data-driven проверка: " + csvPath + " ---");
        if (!Files.exists(csvPath)) {
            System.out.println("CSV файл не найден: " + csvPath);
            return;
        }
        Warehouse wh = new Warehouse();
        int total = 0;
        int matched = 0;
        try {
            List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) {
                    continue;
                }
                total++;
                String[] cols = line.split(";", -1);
                String code = cols[0].trim();
                String name = cols[1].trim();
                String catStr = cols[2].trim();
                String qtyStr = cols[3].trim();
                String expected = cols[4].trim();

                String actual;
                try {
                    Category c = Category.valueOf(catStr);
                    int qty = Integer.parseInt(qtyStr);
                    wh.addItem(new StockItem(code, name, c, qty));
                    actual = "OK:qty=" + wh.getItem(code).getQuantity();
                } catch (Exception e) {
                    actual = "SKIP";
                }
                boolean ok = actual.equals(expected) || (expected.startsWith("SKIP:") && "SKIP".equals(actual));
                if (ok) {
                    matched++;
                }
                System.out.println("Row " + i + ": " + code + " (" + catStr + ") -> " + actual + " (expected=" + expected + ")");
            }
            System.out.println("CSV Summary: " + matched + " / " + total + " MATCH, items=" + wh.itemsCount()
                    + ", replacedCount=" + Warehouse.addReplacedCount(wh));
        } catch (Exception e) {
            System.out.println("Ошибка чтения CSV: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        runUnitTests();
        System.out.println("\nUNIT TESTS SUMMARY: " + passed + " / " + (passed + failed) + " PASS");
        if (failed > 0) {
            System.exit(1);
        }

        Path csv = Path.of("data", "sample.csv");
        if (!Files.exists(csv)) {
            csv = Path.of("..", "data", "sample.csv");
        }
        runDataDrivenTests(csv);

        for (String arg : args) {
            if ("--interactive".equals(arg)) {
                Warehouse wh = new Warehouse();
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (add/receive/issue/find/totals/replaced/exit):");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine().trim();
                    if ("exit".equalsIgnoreCase(s)) {
                        break;
                    }
                    String[] p = s.split("\\s+");
                    try {
                        switch (p[0].toLowerCase()) {
                            case "add" -> {
                                wh.addItem(new StockItem(p[1], p[2], Category.valueOf(p[3].toUpperCase()), Integer.parseInt(p[4])));
                                System.out.println("OK, items=" + wh.itemsCount() + ", replaced=" + wh.addReplacedCount());
                            }
                            case "receive" -> {
                                wh.receive(p[1], Integer.parseInt(p[2]));
                                System.out.println("qty=" + wh.getItem(p[1]).getQuantity());
                            }
                            case "issue" -> {
                                wh.issue(p[1], Integer.parseInt(p[2]));
                                System.out.println("qty=" + wh.getItem(p[1]).getQuantity());
                            }
                            case "find" -> System.out.println(wh.findByCategory(Category.valueOf(p[1].toUpperCase())));
                            case "totals" -> System.out.println(wh.totalsByCategory());
                            case "replaced" -> System.out.println("replacedCount=" + wh.addReplacedCount());
                            default -> System.out.println("Неизвестная команда");
                        }
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
            }
        }
    }
}
