package ru.edu.pr11;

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

    private static boolean throwsIAE(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    // Вариант 10 (Часть Б): проверка независимости расчётов (R4)
    public static boolean addIndependenceTest() {
        BonusCalculator c1 = new BonusCalculator();
        BonusCalculator c2 = new BonusCalculator();
        double a1 = c1.calculate(new EmployeePerformance(100_000.0, 100.0, 5, 6));
        double b1 = c2.calculate(new EmployeePerformance(80_000.0, 99.0, 3, 2));
        double a2 = c2.calculate(new EmployeePerformance(100_000.0, 100.0, 5, 6));
        return approx(a1, 22_000.0) && approx(b1, 4_000.0) && approx(a1, a2);
    }

    private static void runUnitTests() {
        BonusCalculator calc = new BonusCalculator();

        EmployeePerformance demo = new EmployeePerformance(100_000.0, 100.0, 4, 2);
        System.out.println("DEMO EmployeePerformance: salary=" + demo.salary()
                + ", kpi=" + demo.kpiPercent()
                + ", rating=" + demo.rating()
                + ", years=" + demo.years()
                + " -> bonus=" + calc.calculate(demo));

        // 1-7: R1 и расчёт премии
        verify("T01 EmployeePerformance record creation", demo.salary() == 100_000.0 && demo.kpiPercent() == 100.0);
        verify("T02 kpi=100, rating=4, years=2 -> 15000.0", approx(calc.calculate(demo), 15_000.0));
        verify("T03 kpi=99.99 -> базовая ставка 5% (5000.0)",
                approx(calc.calculate(new EmployeePerformance(100_000.0, 99.99, 4, 2)), 5_000.0));
        verify("T04 kpi=100.00 -> повышенная ставка 15% (15000.0)",
                approx(calc.calculate(new EmployeePerformance(100_000.0, 100.0, 4, 2)), 15_000.0));
        verify("T05 rating=5 добавляет +5% (10000.0 при kpi=80)",
                approx(calc.calculate(new EmployeePerformance(100_000.0, 80.0, 5, 2)), 10_000.0));
        verify("T06 years=6 (>5) добавляет +2% (7000.0 при kpi=80)",
                approx(calc.calculate(new EmployeePerformance(100_000.0, 80.0, 4, 6)), 7_000.0));
        verify("T07 Полный набор факторов (kpi=100, rating=5, years=6) -> 22000.0",
                approx(calc.calculate(new EmployeePerformance(100_000.0, 100.0, 5, 6)), 22_000.0));

        // 8-13: R2 валидация и граничные нули
        verify("T08 salary=-1 -> IAE", throwsIAE(() -> calc.calculate(new EmployeePerformance(-1.0, 100.0, 4, 2))));
        verify("T09 kpi=-1 -> IAE", throwsIAE(() -> calc.calculate(new EmployeePerformance(100_000.0, -1.0, 4, 2))));
        verify("T10 rating=0 -> IAE", throwsIAE(() -> calc.calculate(new EmployeePerformance(100_000.0, 100.0, 0, 2))));
        verify("T11 rating=6 -> IAE", throwsIAE(() -> calc.calculate(new EmployeePerformance(100_000.0, 100.0, 6, 2))));
        verify("T12 years=-1 -> IAE", throwsIAE(() -> calc.calculate(new EmployeePerformance(100_000.0, 100.0, 4, -1))));
        verify("T13 salary=0 -> 0.0",
                approx(calc.calculate(new EmployeePerformance(0.0, 100.0, 5, 6)), 0.0));

        // 14-18: структура тестирования R1-R5
        verify("T14 Независимость вычислений между объектами (R4)", addIndependenceTest());
        verify("T15 Изолированная проверка превышения KPI 100.01 -> IAE (R5)",
                throwsIAE(() -> calc.calculate(new EmployeePerformance(100_000.0, 100.01, 4, 2))));
        verify("T16 Набор граничных точек KPI [0, 80, 99.99, 100]",
                approx(calc.calculate(new EmployeePerformance(100_000.0, 0.0, 4, 2)), 5_000.0)
                        && approx(calc.calculate(new EmployeePerformance(100_000.0, 80.0, 4, 2)), 5_000.0)
                        && approx(calc.calculate(new EmployeePerformance(100_000.0, 99.99, 4, 2)), 5_000.0)
                        && approx(calc.calculate(new EmployeePerformance(100_000.0, 100.0, 4, 2)), 15_000.0));
        verify("T17 Защитный контракт null -> IAE", throwsIAE(() -> calc.calculate(null)));
        verify("T18 Граница стажа 5 vs 6 лет (R1)",
                approx(calc.calculate(new EmployeePerformance(100_000.0, 100.0, 4, 5)), 15_000.0)
                        && approx(calc.calculate(new EmployeePerformance(100_000.0, 100.0, 4, 6)), 17_000.0));

        // 19-22: Вариант 10
        verify("T19 [V10-A] При kpi=80.0 повышенный коэффициент НЕ действует (5000.0)",
                approx(calc.calculate(new EmployeePerformance(100_000.0, 80.0, 4, 2)), 5_000.0));
        verify("T20 [V10-A] При kpi=99.99 действует базовый коэффициент 0.05 (5000.0)",
                approx(calc.calculate(new EmployeePerformance(100_000.0, 99.99, 4, 2)), 5_000.0));
        verify("T21 [V10-A] Только при kpi=100.0 действует коэффициент 0.15 (15000.0)",
                approx(calc.calculate(new EmployeePerformance(100_000.0, 100.0, 4, 2)), 15_000.0));
        verify("T22 [V10-B] addIndependenceTest подтверждает отсутствие разделяемого состояния",
                addIndependenceTest());
    }

    private static void runCsvChecks(Path csvPath) {
        System.out.println("\n--- Data-driven проверка: " + csvPath + " ---");
        if (!Files.exists(csvPath)) {
            System.out.println("CSV файл не найден: " + csvPath);
            return;
        }
        BonusCalculator calc = new BonusCalculator();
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
                String[] parts = line.split(";", -1);
                String expected = parts[4].trim();
                String actual;
                try {
                    double salary = Double.parseDouble(parts[0].trim());
                    double kpi = Double.parseDouble(parts[1].trim());
                    int rating = Integer.parseInt(parts[2].trim());
                    int years = Integer.parseInt(parts[3].trim());
                    double bonus = calc.calculate(new EmployeePerformance(salary, kpi, rating, years));
                    actual = String.format(Locale.US, "%.2f", bonus);
                    if (!"ERROR".equals(expected) && approx(bonus, Double.parseDouble(expected))) {
                        matched++;
                    }
                } catch (IllegalArgumentException e) {
                    actual = "ERROR";
                    if ("ERROR".equals(expected)) {
                        matched++;
                    }
                }
                System.out.println("Row " + i + ": " + line + " -> actual=" + actual + " (expected=" + expected + ")");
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

        Path csv = Path.of("data", "sample.csv");
        if (!Files.exists(csv)) {
            csv = Path.of("..", "data", "sample.csv");
        }
        runCsvChecks(csv);

        for (String arg : args) {
            if ("--interactive".equals(arg)) {
                BonusCalculator calc = new BonusCalculator();
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (salary;kpi;rating;years) или 'exit':");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine().trim();
                    if ("exit".equalsIgnoreCase(s)) {
                        break;
                    }
                    String[] p = s.split(";", -1);
                    if (p.length != 4) {
                        continue;
                    }
                    try {
                        double res = calc.calculate(new EmployeePerformance(
                                Double.parseDouble(p[0].trim()),
                                Double.parseDouble(p[1].trim()),
                                Integer.parseInt(p[2].trim()),
                                Integer.parseInt(p[3].trim())));
                        System.out.printf(Locale.US, "Премия: %.2f%n", res);
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
            }
        }
    }
}
