package ru.edu.pr07;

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

    private static boolean approx(double a, double b) {
        return Math.abs(a - b) < 0.001;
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
        DeliveryPolicyFactory factory = new DeliveryPolicyFactory();
        DeliveryService service = new DeliveryService(factory);
        PickupPolicy pickup = new PickupPolicy();
        StandardCourierPolicy standard = new StandardCourierPolicy();
        ExpressPolicy express = new ExpressPolicy();

        DeliveryRequest demo = new DeliveryRequest(DeliveryType.STANDARD, 12.0, 4.5, 12000.0);
        System.out.println("DEMO DeliveryRequest: " + demo + " -> cost=" + service.calculate(demo));

        verify("T01 PickupPolicy.supports", pickup.supports(new DeliveryRequest(DeliveryType.PICKUP, 50, 30, 50000)));
        verify("T02 PickupPolicy.calculateCost == 0.0", approx(pickup.calculateCost(demo), 0.0));
        verify("T03 StandardCourierPolicy.supports (weight 15, dist 12) -> true",
                standard.supports(new DeliveryRequest(DeliveryType.STANDARD, 12, 15, 1000)));
        verify("T04 StandardCourierPolicy.supports (EXPRESS) -> false",
                !standard.supports(new DeliveryRequest(DeliveryType.EXPRESS, 12, 5, 1000)));
        verify("T05 StandardCourierPolicy.supports (weight 25) -> false",
                !standard.supports(new DeliveryRequest(DeliveryType.STANDARD, 12, 25, 1000)));
        verify("T06 StandardCourierPolicy.calculateCost (dist 12) == 600.0",
                approx(standard.calculateCost(demo), 600.0));
        verify("T07 StandardCourierPolicy.calculateCost (dist 5) == 500.0",
                approx(standard.calculateCost(new DeliveryRequest(DeliveryType.STANDARD, 5, 1, 500)), 500.0));

        verify("T08 ExpressPolicy.supports (weight 5) -> true",
                express.supports(new DeliveryRequest(DeliveryType.EXPRESS, 5, 5, 1000)));
        verify("T09 ExpressPolicy.supports (weight 15) -> false",
                !express.supports(new DeliveryRequest(DeliveryType.EXPRESS, 5, 15, 1000)));
        verify("T10 ExpressPolicy.calculateCost (5, 1.2, 4000) == 1040.0",
                approx(express.calculateCost(new DeliveryRequest(DeliveryType.EXPRESS, 5, 1.2, 4000)), 1040.0));
        verify("T11 ExpressPolicy.calculateCost (20, 5, 10000) == 2100.0",
                approx(express.calculateCost(new DeliveryRequest(DeliveryType.EXPRESS, 20, 5, 10000)), 2100.0));

        verify("T12 Factory.get(STANDARD)", factory.get(DeliveryType.STANDARD) instanceof StandardCourierPolicy);
        verify("T13 Factory.get(EXPRESS)", factory.get(DeliveryType.EXPRESS) instanceof ExpressPolicy);
        verify("T14 Factory.get(PICKUP)", factory.get(DeliveryType.PICKUP) instanceof PickupPolicy);

        verify("T15 DeliveryService.calculate(STANDARD, 12, 4.5, 12000) == 600.0",
                approx(service.calculate(demo), 600.0));
        verify("T16 DeliveryService.calculate(STANDARD, weight=25) -> IAE",
                throwsIAE(() -> service.calculate(new DeliveryRequest(DeliveryType.STANDARD, 10, 25, 5000))));
        verify("T17 DeliveryService.calculate(PICKUP) == 0.0",
                approx(service.calculate(new DeliveryRequest(DeliveryType.PICKUP, 0, 10, 8000)), 0.0));
        verify("T18 DeliveryService.calculate(EXPRESS, 5, 1.2, 4000) == 1040.0",
                approx(service.calculate(new DeliveryRequest(DeliveryType.EXPRESS, 5, 1.2, 4000)), 1040.0));

        // 19-22: Вариант 10 (Часть А и Часть Б)
        DeliveryRequest dist100 = new DeliveryRequest(DeliveryType.STANDARD, 100.0, 5.0, 3000.0);
        verify("T19 [V10-A] Граница distanceKm = 100.0 поддерживается StandardCourierPolicy (5000.0)",
                standard.supports(dist100) && approx(service.calculate(dist100), 5000.0));

        DeliveryRequest dist101 = new DeliveryRequest(DeliveryType.STANDARD, 100.1, 5.0, 3000.0);
        verify("T20 [V10-A] Превышение distanceKm > 100 отклоняется (IAE)",
                !standard.supports(dist101) && throwsIAE(() -> service.calculate(dist101)));

        List<String> reasons = service.addUnsupportedReasons(
                new DeliveryRequest(DeliveryType.STANDARD, 150.0, 25.0, 1000.0));
        verify("T21 [V10-B] addUnsupportedReasons собирает все нарушения по типам",
                reasons.contains("STANDARD: вес > 20")
                        && reasons.contains("STANDARD: расстояние > 100")
                        && reasons.contains("EXPRESS: вес > 10"));

        List<String> noReasons = service.addUnsupportedReasons(demo);
        verify("T22 [V10-B] addUnsupportedReasons пуст при выполнении всех ограничений",
                noReasons.isEmpty());
    }

    private static void runDataDrivenTests(DeliveryService service, Path csvPath) {
        System.out.println("\n--- Data-driven проверка: " + csvPath + " ---");
        if (!Files.exists(csvPath)) {
            System.out.println("CSV файл не найден: " + csvPath);
            return;
        }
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
                String expected = cols[4].trim();
                String actual;
                try {
                    DeliveryRequest req = new DeliveryRequest(
                            DeliveryType.valueOf(cols[0].trim()),
                            Double.parseDouble(cols[1].trim()),
                            Double.parseDouble(cols[2].trim()),
                            Double.parseDouble(cols[3].trim()));
                    double cost = service.calculate(req);
                    actual = String.format(Locale.US, "OK:cost=%.1f", cost);
                } catch (Exception e) {
                    actual = "SKIP";
                }
                boolean ok = actual.equals(expected) || (expected.startsWith("SKIP:") && "SKIP".equals(actual));
                if (ok) {
                    matched++;
                }
                System.out.println("Row " + i + ": " + line + " -> " + actual);
            }
            System.out.println("CSV Summary: " + matched + " / " + total + " MATCH");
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

        DeliveryService service = new DeliveryService(new DeliveryPolicyFactory());
        Path csv = Path.of("data", "sample.csv");
        if (!Files.exists(csv)) {
            csv = Path.of("..", "data", "sample.csv");
        }
        runDataDrivenTests(service, csv);

        for (String arg : args) {
            if ("--interactive".equals(arg)) {
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (TYPE;distanceKm;weightKg;orderAmount) или 'exit':");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine().trim();
                    if (s.isEmpty() || "exit".equalsIgnoreCase(s)) {
                        break;
                    }
                    String[] p = s.split(";", -1);
                    if (p.length != 4) {
                        continue;
                    }
                    try {
                        DeliveryRequest req = new DeliveryRequest(
                                DeliveryType.valueOf(p[0].trim().toUpperCase()),
                                Double.parseDouble(p[1].trim()),
                                Double.parseDouble(p[2].trim()),
                                Double.parseDouble(p[3].trim()));
                        System.out.printf(Locale.US, "Стоимость: %.2f%n", service.calculate(req));
                    } catch (Exception e) {
                        System.out.println("Отказ: " + e.getMessage());
                    }
                }
            }
        }
    }
}
