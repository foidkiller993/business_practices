package ru.edu.pr10;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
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

    private static String catchIaeMessage(Runnable action) {
        try {
            action.run();
            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    private static void runUnitTests() {
        LocalDateTime now = LocalDateTime.of(2026, 10, 1, 8, 0);
        Booking demo = new Booking("B-01", "R1",
                LocalDateTime.of(2026, 10, 1, 10, 0),
                LocalDateTime.of(2026, 10, 1, 11, 0));
        System.out.println("DEMO Booking record: id=" + demo.id()
                + ", room=" + demo.roomId()
                + ", start=" + demo.start()
                + ", end=" + demo.end()
                + ", duration=" + demo.duration().toMinutes() + "m");

        // 1-2: Booking
        verify("T01 Booking creation and duration > 0", demo.duration().toMinutes() == 60);
        verify("T02 Booking accessors",
                "B-01".equals(demo.id()) && "R1".equals(demo.roomId()));

        // 3-6: overlaps
        BookingRepository r3 = new BookingRepository();
        BookingService s3 = new BookingService(r3);
        Booking existing = new Booking("E1", "R1",
                LocalDateTime.of(2026, 10, 1, 10, 0),
                LocalDateTime.of(2026, 10, 1, 12, 0));
        verify("T03 overlaps не пересекаются -> false",
                !s3.overlaps(existing, LocalDateTime.of(2026, 10, 1, 13, 0), LocalDateTime.of(2026, 10, 1, 14, 0)));
        verify("T04 overlaps частичное пересечение -> true",
                s3.overlaps(existing, LocalDateTime.of(2026, 10, 1, 11, 0), LocalDateTime.of(2026, 10, 1, 13, 0)));
        verify("T05 overlaps граничное касание endA == startB -> false (R4)",
                !s3.overlaps(existing, LocalDateTime.of(2026, 10, 1, 12, 0), LocalDateTime.of(2026, 10, 1, 13, 0)));
        verify("T06 overlaps полное вложение -> true",
                s3.overlaps(existing, LocalDateTime.of(2026, 10, 1, 10, 30), LocalDateTime.of(2026, 10, 1, 11, 30)));

        // 7-9: isAvailable
        r3.save(existing);
        verify("T07 isAvailable свободное время -> true",
                s3.isAvailable("R1", LocalDateTime.of(2026, 10, 1, 14, 0), LocalDateTime.of(2026, 10, 1, 15, 0)));
        verify("T08 isAvailable занятое время -> false",
                !s3.isAvailable("R1", LocalDateTime.of(2026, 10, 1, 11, 0), LocalDateTime.of(2026, 10, 1, 11, 30)));
        verify("T09 isAvailable не меняет репозиторий",
                r3.findByRoom("R1").size() == 1);

        // 10-18: book
        BookingRepository repo = new BookingRepository();
        BookingService service = new BookingService(repo);
        Booking b10 = service.book("B10", "R1",
                LocalDateTime.of(2026, 10, 1, 10, 0),
                LocalDateTime.of(2026, 10, 1, 11, 0), now);
        verify("T10 book корректное бронирование сохранено",
                b10 != null && repo.findByRoom("R1").size() == 1);

        verify("T11 book end <= start (R1) -> IAE",
                catchIaeMessage(() -> service.book("B11", "R1",
                        LocalDateTime.of(2026, 10, 1, 12, 0),
                        LocalDateTime.of(2026, 10, 1, 12, 0), now)) != null);

        String msg12 = catchIaeMessage(() -> service.book("B12", "R1",
                LocalDateTime.of(2026, 10, 1, 12, 0),
                LocalDateTime.of(2026, 10, 1, 12, 4), now));
        verify("T12 book длительность 4 мин < 5 мин (R2, Вариант 10) -> IAE",
                msg12 != null && msg12.contains("5 minutes and 8 hours"));

        verify("T13 book длительность 9 ч > 8 ч (R2) -> IAE",
                catchIaeMessage(() -> service.book("B13", "R1",
                        LocalDateTime.of(2026, 10, 1, 12, 0),
                        LocalDateTime.of(2026, 10, 1, 21, 0), now)) != null);

        Booking b14 = service.book("B14", "R2",
                LocalDateTime.of(2026, 10, 1, 9, 0),
                LocalDateTime.of(2026, 10, 1, 9, 5), now);
        verify("T14 book граничная длительность ровно 5 минут (Вариант 10) -> успех",
                b14.duration().toMinutes() == 5);

        Booking b15 = service.book("B15", "R2",
                LocalDateTime.of(2026, 10, 1, 10, 0),
                LocalDateTime.of(2026, 10, 1, 18, 0), now);
        verify("T15 book граничная длительность ровно 8 часов (R2) -> успех",
                b15.duration().toHours() == 8);

        verify("T16 book start в прошлом (R5) -> IAE",
                catchIaeMessage(() -> service.book("B16", "R1",
                        LocalDateTime.of(2026, 10, 1, 7, 30),
                        LocalDateTime.of(2026, 10, 1, 8, 30), now)) != null);

        verify("T17 book конфликт с существующим (R3) -> IAE",
                catchIaeMessage(() -> service.book("B17", "R1",
                        LocalDateTime.of(2026, 10, 1, 10, 30),
                        LocalDateTime.of(2026, 10, 1, 11, 30), now)) != null);

        Booking b18 = service.book("B18", "R1",
                LocalDateTime.of(2026, 10, 1, 11, 0),
                LocalDateTime.of(2026, 10, 1, 12, 0), now);
        verify("T18 book граничное касание 11:00 (R4) -> успех",
                b18.start().equals(LocalDateTime.of(2026, 10, 1, 11, 0)));

        // 19-22: Вариант 10 (Часть А и Часть Б)
        BookingRepository vRepo = new BookingRepository();
        BookingService vService = new BookingService(vRepo);
        Booking b0905 = vService.book("V1", "R10",
                LocalDateTime.of(2026, 10, 1, 9, 0),
                LocalDateTime.of(2026, 10, 1, 9, 5), now);
        String msg0904 = catchIaeMessage(() -> vService.book("V2", "R10",
                LocalDateTime.of(2026, 10, 1, 9, 10),
                LocalDateTime.of(2026, 10, 1, 9, 14), now));
        verify("T19 [V10-A] Граничная пара 09:00-09:05 (успех) vs 09:10-09:14 (отказ)",
                b0905 != null && "R2: duration must be between 5 minutes and 8 hours".equals(msg0904));

        // Проверка addNextFreeSlot: заняты 09:00-09:05 и 09:30-10:30, ищем слот с 11:00 (свободно)
        vService.book("V3", "R10",
                LocalDateTime.of(2026, 10, 1, 9, 30),
                LocalDateTime.of(2026, 10, 1, 10, 30), now);

        Optional<LocalDateTime> freeImmediate = vService.addNextFreeSlot("R10",
                LocalDateTime.of(2026, 10, 1, 11, 0), Duration.ofMinutes(30));
        verify("T20 [V10-B] addNextFreeSlot при свободном интервале возвращает from",
                freeImmediate.isPresent() && freeImmediate.get().equals(LocalDateTime.of(2026, 10, 1, 11, 0)));

        Optional<LocalDateTime> shiftedPastFirst = vService.addNextFreeSlot("R10",
                LocalDateTime.of(2026, 10, 1, 9, 0), Duration.ofMinutes(20));
        verify("T21 [V10-B] addNextFreeSlot находит окно 09:05 сразу после первой брони",
                shiftedPastFirst.isPresent() && shiftedPastFirst.get().equals(LocalDateTime.of(2026, 10, 1, 9, 5)));

        Optional<LocalDateTime> skippedTightGap = vService.addNextFreeSlot("R10",
                LocalDateTime.of(2026, 10, 1, 9, 0), Duration.ofMinutes(40));
        verify("T22 [V10-B] addNextFreeSlot пропускает узкое окно (25 мин) и возвращает 10:30",
                skippedTightGap.isPresent() && skippedTightGap.get().equals(LocalDateTime.of(2026, 10, 1, 10, 30)));
    }

    private static void runDataDrivenTests(Path csvPath) {
        System.out.println("\n--- Data-driven проверка: " + csvPath + " ---");
        if (!Files.exists(csvPath)) {
            System.out.println("CSV файл не найден: " + csvPath);
            return;
        }
        BookingRepository repo = new BookingRepository();
        BookingService service = new BookingService(repo);
        LocalDateTime now = LocalDateTime.of(2026, 10, 1, 8, 0);
        int matched = 0;
        int total = 0;

        try {
            List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) {
                    continue;
                }
                total++;
                String[] parts = line.split(";", -1);
                String room = parts[0].trim();
                LocalDateTime start = LocalDateTime.parse(parts[1].trim());
                LocalDateTime end = LocalDateTime.parse(parts[2].trim());
                String expected = parts[3].trim();

                String actual;
                try {
                    service.book("CSV-" + i, room, start, end, now);
                    actual = "OK";
                } catch (IllegalArgumentException e) {
                    actual = "ERROR";
                }
                if (actual.equals(expected)) {
                    matched++;
                }
                System.out.println("Row " + i + ": " + room + " [" + start + " .. " + end + "] -> "
                        + actual + " (expected=" + expected + ")");
            }
            System.out.println("CSV Summary: " + matched + " / " + total + " MATCH");
            System.out.println("Next free 30m slot for R1 from 09:30 -> "
                    + service.addNextFreeSlot("R1", LocalDateTime.of(2026, 10, 1, 9, 30), Duration.ofMinutes(30)).orElse(null));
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
                BookingService service = new BookingService(new BookingRepository());
                LocalDateTime now = LocalDateTime.of(2026, 10, 1, 8, 0);
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (room;startISO;endISO) или 'exit':");
                while (sc.hasNextLine()) {
                    String line = sc.nextLine().trim();
                    if ("exit".equalsIgnoreCase(line)) {
                        break;
                    }
                    String[] p = line.split(";", -1);
                    if (p.length != 3) {
                        continue;
                    }
                    try {
                        Booking b = service.book("INT", p[0].trim(), LocalDateTime.parse(p[1].trim()),
                                LocalDateTime.parse(p[2].trim()), now);
                        System.out.println("Забронировано: " + b);
                    } catch (Exception e) {
                        System.out.println("Отклонено: " + e.getMessage());
                    }
                }
            }
        }
    }
}
