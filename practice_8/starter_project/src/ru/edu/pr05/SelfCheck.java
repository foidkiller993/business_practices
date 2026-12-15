package ru.edu.pr05;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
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

    private static String catchIae(Runnable r) {
        try {
            r.run();
            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    private static String catchIse(Runnable r) {
        try {
            r.run();
            return null;
        } catch (IllegalStateException e) {
            return e.getMessage();
        }
    }

    private static void runUnitTests() {
        LocalDate today = LocalDate.now();
        LocalDate fStart = today.plusDays(10);
        LocalDate fEnd = today.plusDays(12);

        BusinessTrip demo = new BusinessTrip("T-01", LocalDate.of(2026, 10, 10), LocalDate.of(2026, 10, 12));
        System.out.println("DEMO BusinessTrip: id=" + demo.getId() + ", status=" + demo.getStatus());

        verify("T01 Создание заявки -> DRAFT", demo.getStatus() == TripStatus.DRAFT);
        verify("T02 id=null -> IAE", catchIae(() -> new BusinessTrip(null, fStart, fEnd)) != null);
        verify("T03 id=\"\" -> IAE", catchIae(() -> new BusinessTrip("", fStart, fEnd)) != null);
        verify("T04 start=null -> IAE", catchIae(() -> new BusinessTrip("T1", null, fEnd)) != null);
        verify("T05 start > end -> IAE", catchIae(() -> new BusinessTrip("T1", fEnd, fStart)) != null);

        BusinessTrip t6 = new BusinessTrip("T6", fStart, fEnd);
        t6.submit();
        verify("T06 submit из DRAFT -> SUBMITTED", t6.getStatus() == TripStatus.SUBMITTED);
        verify("T07 Повторный submit из SUBMITTED -> ISE", catchIse(t6::submit) != null);

        t6.approve();
        verify("T08 approve из SUBMITTED -> APPROVED", t6.getStatus() == TripStatus.APPROVED);
        verify("T09 approve из DRAFT -> ISE", catchIse(() -> new BusinessTrip("T9", fStart, fEnd).approve()) != null);

        BusinessTrip t10 = new BusinessTrip("T10", fStart, fEnd);
        t10.submit();
        t10.reject("Бюджет не согласован отделом");
        verify("T10 reject с причиной >= 10 символов -> REJECTED",
                t10.getStatus() == TripStatus.REJECTED);

        BusinessTrip t11 = new BusinessTrip("T11", fStart, fEnd);
        t11.submit();
        verify("T11 reject с короткой причиной (3 символа) -> IAE",
                catchIae(() -> t11.reject("нет")) != null);
        verify("T12 reject из DRAFT -> ISE",
                catchIse(() -> new BusinessTrip("T12", fStart, fEnd).reject("Очень длинная причина отказа")) != null);

        BusinessTrip t13 = new BusinessTrip("T13", fStart, fEnd);
        t13.cancel();
        verify("T13 cancel из DRAFT -> CANCELLED", t13.getStatus() == TripStatus.CANCELLED);

        BusinessTrip t14 = new BusinessTrip("T14", fStart, fEnd);
        t14.submit();
        t14.approve();
        t14.complete(fEnd);
        verify("T14 cancel из COMPLETED -> ISE", catchIse(t14::cancel) != null);
        verify("T15 complete из APPROVED при today >= end -> COMPLETED", t14.getStatus() == TripStatus.COMPLETED);

        BusinessTrip t16 = new BusinessTrip("T16", fStart, fEnd);
        t16.submit();
        verify("T16 complete из SUBMITTED -> ISE", catchIse(() -> t16.complete(fEnd)) != null);

        BusinessTrip t17 = new BusinessTrip("T17", fStart, fEnd);
        t17.submit();
        t17.approve();
        verify("T17 complete раньше end -> ISE", catchIse(() -> t17.complete(fEnd.minusDays(1))) != null);
        verify("T18 getRejectionReason возвращает сохранённую причину",
                "Бюджет не согласован отделом".equals(t10.getRejectionReason()));

        // 19-22: Вариант 10 (Часть А и Часть Б)
        BusinessTrip pastTrip = new BusinessTrip("V10-PAST", today.minusDays(5), today.minusDays(1));
        verify("T19 [V10-A] Заявка с датой в прошлом создаётся (DRAFT), но submit() блокируется (ISE)",
                pastTrip.getStatus() == TripStatus.DRAFT && catchIse(pastTrip::submit) != null);

        BusinessTrip todayTrip = new BusinessTrip("V10-TODAY", today, today.plusDays(2));
        todayTrip.submit();
        verify("T20 [V10-A] submit с start == today разрешён -> SUBMITTED",
                todayTrip.getStatus() == TripStatus.SUBMITTED);

        BusinessTrip futureTrip = new BusinessTrip("V10-FUT", today.plusDays(1), today.plusDays(3));
        BusinessTripService service = new BusinessTripService();
        verify("T21 [V10-B] addIsFutureTrip: tomorrow -> true; today/past -> false",
                service.addIsFutureTrip(futureTrip)
                        && !service.addIsFutureTrip(todayTrip)
                        && !service.addIsFutureTrip(pastTrip));

        verify("T22 [V10-B] addIsFutureTrip(null) -> false без исключения",
                !BusinessTrip.addIsFutureTrip(null));
    }

    private static void runDataDrivenTests(Path csvPath) {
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
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                total++;
                String[] cols = line.split(";", -1);
                String id = cols[0].trim();
                String sStr = cols[1].trim();
                String eStr = cols[2].trim();
                String action = cols[3].trim().toUpperCase();
                String expected = cols[4].trim();

                String actual;
                try {
                    BusinessTrip trip = new BusinessTrip(id, LocalDate.parse(sStr), LocalDate.parse(eStr));
                    switch (action) {
                        case "SUBMIT" -> trip.submit();
                        case "APPROVE" -> trip.approve();
                        case "REJECT" -> trip.reject("Причина длиннее десяти");
                        case "CANCEL" -> trip.cancel();
                        case "COMPLETE" -> trip.complete();
                        default -> throw new IllegalArgumentException("unknown action");
                    }
                    actual = "OK:status=" + trip.getStatus();
                } catch (IllegalStateException e) {
                    actual = "ERROR:IllegalStateException";
                } catch (IllegalArgumentException e) {
                    actual = "SKIP:" + e.getMessage();
                } catch (Exception e) {
                    actual = "ERROR:" + e.getClass().getSimpleName();
                }

                boolean ok = actual.equals(expected)
                        || (expected.startsWith("SKIP:") && actual.startsWith("SKIP:"));
                if (ok) {
                    matched++;
                }
                System.out.println("Row " + i + ": " + id + " " + action + " -> " + actual + " (expected=" + expected + ")");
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
        runDataDrivenTests(csv);

        for (String arg : args) {
            if ("--interactive".equals(arg)) {
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (id;start;end;action) или 'exit':");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine().trim();
                    if (s.isEmpty() || "exit".equalsIgnoreCase(s)) {
                        break;
                    }
                    String[] p = s.split(";", -1);
                    if (p.length < 4) {
                        continue;
                    }
                    try {
                        BusinessTrip t = new BusinessTrip(p[0].trim(), LocalDate.parse(p[1].trim()), LocalDate.parse(p[2].trim()));
                        if ("SUBMIT".equalsIgnoreCase(p[3].trim())) {
                            t.submit();
                        } else if ("CANCEL".equalsIgnoreCase(p[3].trim())) {
                            t.cancel();
                        }
                        System.out.println("Статус: " + t.getStatus() + ", futureTrip=" + BusinessTrip.addIsFutureTrip(t));
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
            }
        }
    }
}
