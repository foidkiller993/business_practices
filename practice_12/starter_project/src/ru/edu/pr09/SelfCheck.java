package ru.edu.pr09;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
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

    private static void runUnitTests() {
        SalesAnalyticsService service = new SalesAnalyticsService();

        Sale demo = new Sale("S-01", "Иванов", "Москва", 50000.0);
        System.out.println("DEMO Sale record: id=" + demo.id()
                + ", manager=" + demo.manager()
                + ", region=" + demo.region()
                + ", amount=" + demo.amount());

        List<Sale> baseSales = new ArrayList<>(List.of(
                new Sale("S1", "Ivanov", "Moscow", 150000.0),
                new Sale("S2", "Petrov", "SPb", 80000.0),
                new Sale("S3", "Ivanov", "Moscow", 240000.0),
                new Sale("S4", "Sidorov", "Kazan", 30000.0)
        ));

        verify("T01 topSales min=50000, limit=3 -> size=3, sorted desc",
                service.topSales(baseSales, 50000.0, 3).size() == 3
                        && service.topSales(baseSales, 50000.0, 3).get(0).id().equals("S3"));
        verify("T02 topSales пустой список -> пустой List",
                service.topSales(List.of(), 50000.0, 3).isEmpty());
        verify("T03 topSales все продажи ниже порога -> пустой List",
                service.topSales(baseSales, 500000.0, 3).isEmpty());
        verify("T04 topSales limit=2 -> size=2",
                service.topSales(baseSales, 0.0, 2).size() == 2);
        verify("T05 topSales не меняет исходный список (R1)",
                baseSales.size() == 4);

        Optional<Sale> max = service.maxSale(baseSales);
        verify("T06 maxSale -> S3 (240000.0)",
                max.isPresent() && "S3".equals(max.get().id()));
        verify("T07 maxSale на пустом списке -> Optional.empty (R2)",
                service.maxSale(List.of()).isEmpty());
        verify("T08 maxSale одна продажа -> Optional с ней",
                service.maxSale(List.of(demo)).isPresent());

        Map<String, Double> totals = service.totalsByManager(baseSales);
        verify("T09 totalsByManager размер 3, Ivanov=390000",
                totals.size() == 3 && Math.abs(totals.get("Ivanov") - 390000.0) < 0.01);
        verify("T10 totalsByManager пустой список -> пустая Map",
                service.totalsByManager(List.of()).isEmpty());
        verify("T11 totalsByManager один менеджер -> размер 1",
                service.totalsByManager(List.of(demo)).size() == 1);

        verify("T12 averageByRegion Moscow == 195000.0",
                Math.abs(service.averageByRegion(baseSales, "Moscow") - 195000.0) < 0.01);
        verify("T13 averageByRegion несуществующий регион == 0.0",
                Math.abs(service.averageByRegion(baseSales, "Sochi") - 0.0) < 0.01);
        verify("T14 averageByRegion пустой список == 0.0",
                Math.abs(service.averageByRegion(List.of(), "Moscow") - 0.0) < 0.01);

        List<Sale> ties = List.of(
                new Sale("T1", "B-Mgr", "R1", 100000.0),
                new Sale("T2", "A-Mgr", "R1", 100000.0),
                new Sale("T3", "C-Mgr", "R1", 200000.0)
        );
        List<Sale> sortedTies = service.topSales(ties, 0.0, 3);
        verify("T15 Comparator по убыванию amount: первый C-Mgr",
                "C-Mgr".equals(sortedTies.get(0).manager()));
        verify("T16 Comparator thenComparing по manager при равных суммах",
                "A-Mgr".equals(sortedTies.get(1).manager()));
        verify("T17 R5 отсутствие побочных эффектов (исходные данные неизменны)",
                ties.size() == 3);
        verify("T18 Результат topSales — новый независимый список",
                sortedTies != ties);

        // Тесты Варианта 10 (Часть А и Часть Б)
        List<Sale> v10Sales = List.of(
                new Sale("V1", "Smirnov", "Moscow", 299999.99),
                new Sale("V2", "Smirnov", "Moscow", 300000.00),
                new Sale("V3", "Smirnov", "SPb", 450000.00),
                new Sale("V4", "Smirnov", "Kazan", 120000.00),
                new Sale("V5", "Smirnov", "Moscow", 380000.00),
                new Sale("V6", "Volkova", "SPb", 250000.00)
        );

        List<Sale> largeOnly = service.topSales(v10Sales, 5);
        verify("T19 [V10-A] Порог 300000: граница 300000 включена, 299999.99 исключена",
                largeOnly.size() == 3
                        && "V3".equals(largeOnly.get(0).id())
                        && "V2".equals(largeOnly.get(2).id()));

        verify("T20 [V10-A] Выборка с порогом 300000 может быть пустой при отсутствии крупных сделок",
                service.topSales(baseSales, 5).isEmpty());

        List<Sale> smirnovTop3 = service.topSalesByManager(v10Sales, "Smirnov", 3);
        verify("T21 [V10-B] topSalesByManager(Smirnov, 3) -> 3 лучшие сделки по убыванию",
                smirnovTop3.size() == 3
                        && "V3".equals(smirnovTop3.get(0).id())
                        && "V5".equals(smirnovTop3.get(1).id())
                        && "V2".equals(smirnovTop3.get(2).id()));

        List<Sale> noneMgr = service.topSalesByManager(v10Sales, "NoSuchManager", 3);
        verify("T22 [V10-B] topSalesByManager без продаж -> пустой список (не null)",
                noneMgr != null && noneMgr.isEmpty());
    }

    private static List<Sale> loadCsv(Path csvPath) {
        List<Sale> list = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] cols = line.split(";", -1);
                if (cols.length >= 4) {
                    list.add(new Sale(
                            cols[0].trim(),
                            cols[1].trim(),
                            cols[2].trim(),
                            Double.parseDouble(cols[3].trim())
                    ));
                }
            }
        } catch (Exception e) {
            System.out.println("Ошибка чтения CSV: " + e.getMessage());
        }
        return list;
    }

    private static void runDataDrivenTests(Path csvPath) {
        System.out.println("\n--- Data-driven проверка: " + csvPath + " ---");
        if (!Files.exists(csvPath)) {
            System.out.println("CSV файл не найден: " + csvPath);
            return;
        }
        List<Sale> sales = loadCsv(csvPath);
        SalesAnalyticsService service = new SalesAnalyticsService();
        System.out.println("Загружено сделок: " + sales.size());
        System.out.println("Топ очень крупных сделок (>= 300000, limit=5): " + service.topSales(sales, 5));
        System.out.println("Макс. сделка: " + service.maxSale(sales).orElse(null));
        System.out.println("Итоги по менеджерам: " + service.totalsByManager(sales));
        System.out.printf(Locale.US, "Средний чек Moscow: %.2f%n", service.averageByRegion(sales, "Moscow"));
        System.out.println("Топ-3 менеджера Smirnov: " + service.topSalesByManager(sales, "Smirnov", 3));
        System.out.println("Топ-3 менеджера Unknown: " + service.topSalesByManager(sales, "Unknown", 3));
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
                SalesAnalyticsService service = new SalesAnalyticsService();
                List<Sale> sales = loadCsv(csv);
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим: введите имя менеджера для топ-3 или 'exit':");
                while (sc.hasNextLine()) {
                    String mgr = sc.nextLine().trim();
                    if (mgr.isEmpty() || "exit".equalsIgnoreCase(mgr)) {
                        break;
                    }
                    System.out.println("Топ-3 (" + mgr + "): " + service.topSalesByManager(sales, mgr, 3));
                }
            }
        }
    }
}
