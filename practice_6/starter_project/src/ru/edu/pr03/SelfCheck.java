package ru.edu.pr03;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class SelfCheck {
    private static int passed = 0;
    private static int failed = 0;

    private static void verify(String name, boolean cond) {
        if (cond) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static void runUnitTests() {
        ApprovalRouter router = new ApprovalRouter();

        ApprovalRoute demo = router.route(10_000L, true, RiskLevel.LOW, false);
        System.out.println("DEMO route(10000, true, LOW, false) = " + demo);

        // Пересечения правил (R1 > V10-CRITICAL > R2 > R3 > R4 > R5)
        verify("T01 ПД + HIGH + 1_000_000 + urgent -> SECURITY_REVIEW (R1)",
                router.route(1_000_000L, true, RiskLevel.HIGH, true) == ApprovalRoute.SECURITY_REVIEW);
        verify("T02 HIGH + 1_000_000 + urgent (без ПД) -> DIRECTOR_REVIEW (R2)",
                router.route(1_000_000L, true, RiskLevel.HIGH, false) == ApprovalRoute.DIRECTOR_REVIEW);
        verify("T03 MEDIUM + 500_000 + urgent -> FINANCE_REVIEW (R3)",
                router.route(500_000L, true, RiskLevel.MEDIUM, false) == ApprovalRoute.FINANCE_REVIEW);
        verify("T04 LOW + 499_999 + urgent -> FAST_TRACK (R4)",
                router.route(499_999L, true, RiskLevel.LOW, false) == ApprovalRoute.FAST_TRACK);

        // Базовые сценарии
        verify("T05 Базовый SECURITY_REVIEW при containsPersonalData=true",
                router.route(10_000L, false, RiskLevel.LOW, true) == ApprovalRoute.SECURITY_REVIEW);
        verify("T06 Базовый DIRECTOR_REVIEW при RiskLevel.HIGH",
                router.route(10_000L, false, RiskLevel.HIGH, false) == ApprovalRoute.DIRECTOR_REVIEW);
        verify("T07 Базовый FINANCE_REVIEW при amount >= 500_000",
                router.route(600_000L, false, RiskLevel.MEDIUM, false) == ApprovalRoute.FINANCE_REVIEW);
        verify("T08 Базовый FAST_TRACK при urgent=true и малой сумме",
                demo == ApprovalRoute.FAST_TRACK);
        verify("T09 Базовый STANDARD по умолчанию (LOW/MEDIUM без срочности)",
                router.route(10_000L, false, RiskLevel.MEDIUM, false) == ApprovalRoute.STANDARD);

        // Граничные проверки FINANCE_LIMIT = 500_000
        verify("T10 Граница 499_999 (urgent=false) -> STANDARD",
                router.route(499_999L, false, RiskLevel.LOW, false) == ApprovalRoute.STANDARD);
        verify("T11 Граница 500_000 -> FINANCE_REVIEW",
                router.route(500_000L, false, RiskLevel.LOW, false) == ApprovalRoute.FINANCE_REVIEW);
        verify("T12 Граница 0 -> STANDARD",
                router.route(0L, false, RiskLevel.LOW, false) == ApprovalRoute.STANDARD);

        // Защитные контракты
        boolean threwNegative = false;
        try {
            router.route(-1L, false, RiskLevel.LOW, false);
        } catch (IllegalArgumentException e) {
            threwNegative = true;
        }
        verify("T13 Отрицательная сумма -> IllegalArgumentException", threwNegative);

        boolean threwNullRisk = false;
        try {
            router.route(10_000L, false, null, false);
        } catch (IllegalArgumentException e) {
            threwNullRisk = true;
        }
        verify("T14 risk == null -> IllegalArgumentException", threwNullRisk);

        // Тесты Варианта 10 (Часть А и Часть Б)
        verify("T15 [V10-A] RiskLevel.CRITICAL (без ПД) -> SECURITY_REVIEW",
                router.route(10_000L, false, RiskLevel.CRITICAL, false) == ApprovalRoute.SECURITY_REVIEW);

        verify("T16 [V10-A] CRITICAL имеет приоритет выше HIGH и FINANCE_LIMIT (600_000, urgent)",
                router.route(600_000L, true, RiskLevel.CRITICAL, false) == ApprovalRoute.SECURITY_REVIEW
                        && router.route(10_000L, false, RiskLevel.HIGH, false) == ApprovalRoute.DIRECTOR_REVIEW);

        verify("T17 [V10-B] addCriticalPay(10_000, CRITICAL, 1.5) == 30_000.0 (2.0x)",
                Math.abs(router.addCriticalPay(10_000L, RiskLevel.CRITICAL, 1.5) - 30_000.0) < 0.001);

        verify("T18 [V10-B] addCriticalPay(10_000, HIGH, 1.5) == 15_000.0 (1.0x)",
                Math.abs(router.addCriticalPay(10_000L, RiskLevel.HIGH, 1.5) - 15_000.0) < 0.001);
    }

    private static void runDataDrivenTests(ApprovalRouter router, Path csvPath) {
        System.out.println("\n--- Data-driven проверка: " + csvPath + " ---");
        if (!Files.exists(csvPath)) {
            System.out.println("CSV файл не найден: " + csvPath);
            return;
        }
        int total = 0;
        int ok = 0;
        try {
            List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) {
                    continue;
                }
                total++;
                String[] parts = line.split(";", -1);
                String expected = parts[4].trim();
                String actual;
                try {
                    long amount = Long.parseLong(parts[0].trim());
                    boolean urgent = Boolean.parseBoolean(parts[1].trim());
                    RiskLevel risk = "null".equalsIgnoreCase(parts[2].trim())
                            ? null
                            : RiskLevel.valueOf(parts[2].trim().toUpperCase(Locale.ROOT));
                    boolean personal = Boolean.parseBoolean(parts[3].trim());
                    actual = router.route(amount, urgent, risk, personal).name();
                } catch (Exception e) {
                    actual = "ERROR";
                }
                if (actual.equals(expected)) {
                    ok++;
                }
                System.out.println("Row " + i + ": " + line + " -> actual=" + actual + " (expected=" + expected + ")");
            }
            System.out.println("CSV Summary: " + ok + " / " + total + " MATCH");
        } catch (Exception e) {
            System.out.println("Ошибка чтения CSV: " + e.getMessage());
        }
    }

    private static void runInteractiveMode(ApprovalRouter router) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        System.out.println("\nИнтерактивный режим (amount;urgent;risk;personal) или 'exit':");
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty() || "exit".equalsIgnoreCase(line)) {
                break;
            }
            String[] p = line.split(";", -1);
            if (p.length != 4) {
                System.out.println("Формат: amount;urgent;risk;personal");
                continue;
            }
            try {
                ApprovalRoute r = router.route(
                        Long.parseLong(p[0].trim()),
                        Boolean.parseBoolean(p[1].trim()),
                        RiskLevel.valueOf(p[2].trim().toUpperCase(Locale.ROOT)),
                        Boolean.parseBoolean(p[3].trim()));
                System.out.println("Маршрут: " + r);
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

        ApprovalRouter router = new ApprovalRouter();
        Path csv = Path.of("data", "sample.csv");
        if (!Files.exists(csv)) {
            csv = Path.of("..", "data", "sample.csv");
        }
        runDataDrivenTests(router, csv);

        for (String arg : args) {
            if ("--interactive".equals(arg)) {
                runInteractiveMode(router);
            }
        }
    }
}
