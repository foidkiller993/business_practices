package ru.edu.pr01;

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
        return Math.abs(a - b) < 0.01;
    }

    private static void runUnitChecks() {
        verify("T01 Базовая сумма 12 * 2490.50 = 29886.00",
                approx(OrderCalculator.computeBaseAmount(12, 2490.50), 29886.00));

        verify("T02 Итог с процентом скидки и НДС (2 * 100 - 10% + 20% = 216.00)",
                approx(OrderCalculator.computeFinalTotal(2, 100.0, 10.0), 216.00));

        verify("T03 Нижняя граница диапазонов (1, 0.01, 0.0)",
                OrderCalculator.checkInputRanges(1, 0.01, 0.0));

        verify("T04 Верхняя граница диапазонов (10000, 5000000.0, 30.0)",
                OrderCalculator.checkInputRanges(10000, 5000000.0, 30.0));

        verify("T05 Отказ при количестве = 0",
                !OrderCalculator.checkInputRanges(0, 100.0, 5.0));

        verify("T06 Отказ при количестве = 10001",
                !OrderCalculator.checkInputRanges(10001, 100.0, 5.0));

        verify("T07 Отказ при цене = 0.0",
                !OrderCalculator.checkInputRanges(5, 0.0, 5.0));

        verify("T08 Отказ при цене > 5000000.0",
                !OrderCalculator.checkInputRanges(5, 5000000.01, 5.0));

        verify("T09 Отказ при отрицательной скидке",
                !OrderCalculator.checkInputRanges(5, 100.0, -0.1));

        verify("T10 Отказ при скидке > 30%",
                !OrderCalculator.checkInputRanges(5, 100.0, 30.1));

        boolean threwInvalid = false;
        try {
            OrderCalculator.computeFinalTotal(0, 100.0, 10.0);
        } catch (IllegalArgumentException e) {
            threwInvalid = true;
        }
        verify("T11 computeFinalTotal бросает IAE на некорректном заказе", threwInvalid);

        // Проверки порога бесплатной обработки (20 000 руб.)
        verify("T12 Бесплатная обработка при сумме ровно 20000.00 -> 0.0",
                approx(OrderCalculator.computeProcessingFee(20000.00), 0.0));

        verify("T13 Платная обработка при сумме 19999.99 -> 500.0",
                approx(OrderCalculator.computeProcessingFee(19999.99), 500.0));

        verify("T14 Полный расчёт заказа выше порога (10 * 2500, скидка 0% -> 30000.00)",
                approx(OrderCalculator.computeFinalTotalWithProcessing(10, 2500.0, 0.0), 30000.00));

        verify("T15 Полный расчёт заказа ниже порога (10 * 1000, скидка 0% -> 12500.00)",
                approx(OrderCalculator.computeFinalTotalWithProcessing(10, 1000.0, 0.0), 12500.00));
    }

    private static void runCsvChecks(Path csvPath) {
        System.out.println("\n--- Data-driven проверка: " + csvPath + " ---");
        if (!Files.exists(csvPath)) {
            System.out.println("Файл не найден: " + csvPath);
            return;
        }
        int total = 0;
        int okCount = 0;
        int errCount = 0;
        try {
            List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) {
                    continue;
                }
                total++;
                String[] cols = line.split(";", -1);
                if (cols.length < 3 || cols[0].isBlank() || cols[1].isBlank() || cols[2].isBlank()) {
                    errCount++;
                    System.out.println("Row " + i + ": '" + line + "' -> ERROR (пустое поле или неверная структура)");
                    continue;
                }
                try {
                    int qty = Integer.parseInt(cols[0].trim());
                    double price = Double.parseDouble(cols[1].trim());
                    double disc = Double.parseDouble(cols[2].trim());
                    if (!OrderCalculator.checkInputRanges(qty, price, disc)) {
                        errCount++;
                        System.out.println("Row " + i + ": '" + line + "' -> ERROR (вне диапазона)");
                    } else {
                        okCount++;
                        double sum = OrderCalculator.computeFinalTotalWithProcessing(qty, price, disc);
                        System.out.printf(Locale.US, "Row %d: '%s' -> OK (totalWithFee=%.2f)%n", i, line, sum);
                    }
                } catch (NumberFormatException e) {
                    errCount++;
                    System.out.println("Row " + i + ": '" + line + "' -> ERROR (неверный формат числа)");
                }
            }
            System.out.println("CSV Summary: total=" + total + ", valid=" + okCount + ", rejected=" + errCount);
        } catch (Exception e) {
            System.out.println("Ошибка чтения CSV: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        runUnitChecks();
        System.out.println("\nUNIT TESTS SUMMARY: " + passed + " / " + (passed + failed) + " PASS");
        if (failed > 0) {
            System.exit(1);
        }

        Path csv = Path.of("data", "sample.csv");
        if (!Files.exists(csv)) {
            csv = Path.of("..", "data", "sample.csv");
        }
        runCsvChecks(csv);

        for (String arg : args) {
            if ("--interactive".equals(arg)) {
                Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (qty;price;discount) или 'exit':");
                while (scanner.hasNextLine()) {
                    String s = scanner.nextLine().trim();
                    if ("exit".equalsIgnoreCase(s)) {
                        break;
                    }
                    String[] p = s.split(";", -1);
                    if (p.length != 3) {
                        System.out.println("Ожидалось 3 поля через ';'");
                        continue;
                    }
                    try {
                        double res = OrderCalculator.computeFinalTotalWithProcessing(
                                Integer.parseInt(p[0].trim()),
                                Double.parseDouble(p[1].trim()),
                                Double.parseDouble(p[2].trim()));
                        System.out.printf(Locale.US, "Итого (с обработкой): %.2f руб.%n", res);
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
            }
        }
    }
}
