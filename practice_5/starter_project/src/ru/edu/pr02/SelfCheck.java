package ru.edu.pr02;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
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

    private static String expectErrorMessage(String line) {
        try {
            TimesheetAnalyzer.parseHours(line);
            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    private static void runUnitTests() {
        // Демонстрация разбора типового табеля
        int[] demo = TimesheetAnalyzer.parseHours("8;9;10;8;8");
        System.out.println("DEMO parseHours(\"8;9;10;8;8\") = " + Arrays.toString(demo)
                + ", total=" + TimesheetAnalyzer.total(demo)
                + ", avg=" + TimesheetAnalyzer.average(demo)
                + ", od=" + TimesheetAnalyzer.overtimeDays(demo)
                + ", wo=" + TimesheetAnalyzer.weeklyOvertime(demo));

        // 1-7: parseHours
        verify("T01 parseHours стандартный табель",
                Arrays.equals(demo, new int[]{8, 9, 10, 8, 8}));
        verify("T02 parseHours границы 0 и 16",
                Arrays.equals(TimesheetAnalyzer.parseHours("0;16;0;8;16"), new int[]{0, 16, 0, 8, 16}));
        String err3 = expectErrorMessage("8;8;8;8");
        verify("T03 parseHours меньше 5 значений -> структура",
                err3 != null && err3.contains("структура"));
        String err4 = expectErrorMessage("8;8;8;8;8;8");
        verify("T04 parseHours больше 5 значений -> структура",
                err4 != null && err4.contains("структура"));
        String err5 = expectErrorMessage("8;17;8;8;8");
        verify("T05 parseHours значение 17 -> позиция 2",
                err5 != null && err5.contains("позиция 2"));
        String err6 = expectErrorMessage("8;8;8.5;8;8");
        verify("T06 parseHours дробное 8.5 -> позиция 3",
                err6 != null && err6.contains("позиция 3"));
        String err7 = expectErrorMessage("8;8;8;-1;8");
        verify("T07 parseHours отрицательное -1 -> позиция 4",
                err7 != null && err7.contains("позиция 4"));

        // 8-10: total
        verify("T08 total(8,8,8,8,8) == 40",
                TimesheetAnalyzer.total(new int[]{8, 8, 8, 8, 8}) == 40);
        verify("T09 total(0,0,0,0,0) == 0",
                TimesheetAnalyzer.total(new int[]{0, 0, 0, 0, 0}) == 0);
        verify("T10 total с выходными (0,8,10,0,12) == 30",
                TimesheetAnalyzer.total(new int[]{0, 8, 10, 0, 12}) == 30);

        // 11-13: average
        verify("T11 average(8,8,8,8,8) == 8.0",
                Math.abs(TimesheetAnalyzer.average(new int[]{8, 8, 8, 8, 8}) - 8.0) < 0.001);
        verify("T12 average(7,8,9,8,9) == 8.2",
                Math.abs(TimesheetAnalyzer.average(new int[]{7, 8, 9, 8, 9}) - 8.2) < 0.001);
        verify("T13 average с выходным (0,8,8,8,8) == 6.4",
                Math.abs(TimesheetAnalyzer.average(new int[]{0, 8, 8, 8, 8}) - 6.4) < 0.001);

        // 14-16: overtimeDays
        verify("T14 overtimeDays без переработки (8,8,8,8,8) == 0",
                TimesheetAnalyzer.overtimeDays(new int[]{8, 8, 8, 8, 8}) == 0);
        verify("T15 overtimeDays пограничные 8 vs 9 (8,9,8,10,16) == 3",
                TimesheetAnalyzer.overtimeDays(new int[]{8, 9, 8, 10, 16}) == 3);
        verify("T16 overtimeDays все дни 16 == 5",
                TimesheetAnalyzer.overtimeDays(new int[]{16, 16, 16, 16, 16}) == 5);

        // 17-19: weeklyOvertime
        verify("T17 weeklyOvertime ровно 40 часов == 0",
                TimesheetAnalyzer.weeklyOvertime(new int[]{8, 8, 8, 8, 8}) == 0);
        verify("T18 weeklyOvertime 43 часа == 3",
                TimesheetAnalyzer.weeklyOvertime(new int[]{8, 9, 10, 8, 8}) == 3);
        verify("T19 weeklyOvertime недоработка 32 часа == 0",
                TimesheetAnalyzer.weeklyOvertime(new int[]{8, 8, 8, 8, 0}) == 0);

        // 20-23: Вариант 10 (Часть А и Часть Б)
        int[] trimmed = TimesheetAnalyzer.parseHours(" 8 ; 9 ; 10; 8 ; 8 ");
        verify("T20 [V10-A] parseHours допускает пробелы вокруг чисел (trim)",
                Arrays.equals(trimmed, new int[]{8, 9, 10, 8, 8}));

        String errBlankToken = expectErrorMessage("8; ;10;8;8");
        String errLeadingZero = expectErrorMessage("08;8;8;8;8");
        verify("T21 [V10-A] parseHours после trim отклоняет пустое и ведущий ноль",
                errBlankToken != null && errBlankToken.contains("позиция 2")
                        && errLeadingZero != null && errLeadingZero.contains("позиция 1"));

        verify("T22 [V10-B] addIsValidStructure без двух нулей подряд -> true",
                TimesheetAnalyzer.addIsValidStructure(new int[]{8, 0, 8, 0, 8})
                        && TimesheetAnalyzer.addIsValidStructure(new int[]{0, 8, 8, 8, 0}));

        verify("T23 [V10-B] addIsValidStructure с двумя нулями подряд -> false",
                !TimesheetAnalyzer.addIsValidStructure(new int[]{8, 0, 0, 8, 8})
                        && !TimesheetAnalyzer.addIsValidStructure(new int[]{0, 0, 8, 8, 8}));
    }

    private static void runDataDrivenTests(Path csvPath) {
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
                String[] parts = line.split("\\|", -1);
                String rawInput = "EMPTY".equals(parts[0]) ? "" : parts[0];
                String expected = parts.length > 1 ? parts[1].trim() : "";

                String actual;
                try {
                    int[] h = TimesheetAnalyzer.parseHours(rawInput);
                    actual = String.format(Locale.US, "OK:sum=%d,avg=%.2f,od=%d,wo=%d",
                            TimesheetAnalyzer.total(h),
                            TimesheetAnalyzer.average(h),
                            TimesheetAnalyzer.overtimeDays(h),
                            TimesheetAnalyzer.weeklyOvertime(h));
                    boolean validStruct = TimesheetAnalyzer.addIsValidStructure(h);
                    boolean match = actual.equals(expected);
                    if (match) {
                        ok++;
                    }
                    System.out.println("Row " + i + ": [" + parts[0] + "] -> " + actual
                            + " | structOK=" + validStruct + (match ? " [MATCH]" : " [DIFF expected=" + expected + "]"));
                } catch (IllegalArgumentException e) {
                    actual = e.getMessage();
                    boolean match = actual.startsWith("Ошибка:") && expected.startsWith("ERROR:")
                            && actual.contains(expected.substring("ERROR:".length()));
                    if (match) {
                        ok++;
                    }
                    System.out.println("Row " + i + ": [" + parts[0] + "] -> " + actual
                            + (match ? " [MATCH]" : " [DIFF expected=" + expected + "]"));
                }
            }
            System.out.println("CSV Summary: " + ok + " / " + total + " MATCH");
        } catch (Exception e) {
            System.out.println("Ошибка чтения CSV: " + e.getMessage());
        }
    }

    private static void runInteractiveMode() {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        System.out.println("\nИнтерактивный режим табеля (5 чисел через ';'). Пустая строка или 'exit' для выхода:");
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.isBlank() || "exit".equalsIgnoreCase(line.trim())) {
                break;
            }
            try {
                int[] h = TimesheetAnalyzer.parseHours(line);
                System.out.printf(Locale.US,
                        "sum=%d, avg=%.2f, overtimeDays=%d, weeklyOvertime=%d, validStructure=%s%n",
                        TimesheetAnalyzer.total(h),
                        TimesheetAnalyzer.average(h),
                        TimesheetAnalyzer.overtimeDays(h),
                        TimesheetAnalyzer.weeklyOvertime(h),
                        TimesheetAnalyzer.addIsValidStructure(h));
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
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
                runInteractiveMode();
            }
        }
    }
}
