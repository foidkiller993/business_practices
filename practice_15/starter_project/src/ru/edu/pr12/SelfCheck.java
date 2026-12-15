package ru.edu.pr12;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SelfCheck {
    private static int passed = 0;
    private static int failed = 0;

    // Вариант 10 (Часть Б): изолированная проверка формата идентификатора INTERNAL
    public static boolean addInternalFormatTest(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        if (!Character.isLetter(id.charAt(0))) {
            return false;
        }
        for (int i = 1; i < id.length(); i++) {
            if (!Character.isLetterOrDigit(id.charAt(i))) {
                return false;
            }
        }
        return true;
    }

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
        ChannelFactory factory = new ChannelFactory();
        NotificationService service = new NotificationService(factory);

        NotificationRequest demo = new NotificationRequest(ChannelType.EMAIL, "user@example.com", "hello");
        System.out.println("DEMO NotificationRequest: type=" + demo.type()
                + ", recipient=" + demo.recipient()
                + ", message=" + demo.message());

        verify("T01 NotificationRequest accessors",
                demo.type() == ChannelType.EMAIL
                        && "user@example.com".equals(demo.recipient())
                        && "hello".equals(demo.message()));

        EmailChannel email = new EmailChannel();
        verify("T02 EmailChannel.supports valid email",
                email.supports(new NotificationRequest(ChannelType.EMAIL, "user@example.com", "hi")));
        verify("T03 EmailChannel.supports without '@'",
                !email.supports(new NotificationRequest(ChannelType.EMAIL, "user", "hi")));
        verify("T04 EmailChannel.send success=true",
                email.send(new NotificationRequest(ChannelType.EMAIL, "user@example.com", "hi")).success());

        SmsChannel sms = new SmsChannel();
        verify("T05 SmsChannel.supports valid phone",
                sms.supports(new NotificationRequest(ChannelType.SMS, "+79990000000", "code")));
        verify("T06 SmsChannel.supports without '+'",
                !sms.supports(new NotificationRequest(ChannelType.SMS, "89990000000", "code")));
        verify("T07 SmsChannel.send success=true",
                sms.send(new NotificationRequest(ChannelType.SMS, "+79990000000", "code")).success());

        InternalChannel internal = new InternalChannel();
        verify("T08 InternalChannel.supports valid alphanumeric id (u100)",
                internal.supports(new NotificationRequest(ChannelType.INTERNAL, "u100", "ping")));
        verify("T09 InternalChannel.supports empty recipient -> false",
                !internal.supports(new NotificationRequest(ChannelType.INTERNAL, "", "ping")));

        verify("T10 ChannelFactory.get(EMAIL)", factory.get(ChannelType.EMAIL) instanceof EmailChannel);
        verify("T11 ChannelFactory.get(SMS)", factory.get(ChannelType.SMS) instanceof SmsChannel);
        verify("T12 ChannelFactory.get(INTERNAL)", factory.get(ChannelType.INTERNAL) instanceof InternalChannel);

        verify("T13 NotificationService.notify valid EMAIL",
                service.notify(new NotificationRequest(ChannelType.EMAIL, "a@b.ru", "hello")).success());
        NotificationResult r14 = service.notify(new NotificationRequest(ChannelType.SMS, "12345", "hello"));
        verify("T14 NotificationService.notify invalid SMS -> invalid recipient",
                !r14.success() && "invalid recipient".equals(r14.details()));
        verify("T15 NotificationService.notify empty INTERNAL recipient -> false",
                !service.notify(new NotificationRequest(ChannelType.INTERNAL, "", "hello")).success());
        verify("T16 NotificationService.notify null type -> controlled error",
                !service.notify(new NotificationRequest(null, "user@example.com", "hello")).success());
        verify("T17 NotificationService.notify empty message -> controlled error (R2)",
                !service.notify(new NotificationRequest(ChannelType.EMAIL, "user@example.com", "  ")).success());

        // 18. DI-тест с подменной фабрикой на основе Map
        final Map<ChannelType, NotificationChannel> stubs = new HashMap<>();
        stubs.put(ChannelType.INTERNAL, new NotificationChannel() {
            @Override
            public boolean supports(NotificationRequest r) {
                return true;
            }

            @Override
            public NotificationResult send(NotificationRequest r) {
                return new NotificationResult(true, "MOCK_OK");
            }
        });
        NotificationService mockService = new NotificationService(new ChannelFactory() {
            @Override
            public NotificationChannel get(ChannelType t) {
                return stubs.get(t);
            }
        });
        NotificationResult r18 = mockService.notify(new NotificationRequest(ChannelType.INTERNAL, "x", "msg"));
        verify("T18 DI with stub ChannelFactory", r18.success() && "MOCK_OK".equals(r18.details()));

        // 19-22: Тесты Варианта 10 (Часть А и Часть Б)
        verify("T19 [V10-A] InternalChannel boundary cases: a, a1 -> true; 1a, a-1 -> false",
                internal.supports(new NotificationRequest(ChannelType.INTERNAL, "a", "hi"))
                        && internal.supports(new NotificationRequest(ChannelType.INTERNAL, "a1", "hi"))
                        && !internal.supports(new NotificationRequest(ChannelType.INTERNAL, "1a", "hi"))
                        && !internal.supports(new NotificationRequest(ChannelType.INTERNAL, "a-1", "hi")));

        NotificationResult okInt = service.notify(new NotificationRequest(ChannelType.INTERNAL, "u100", "ok"));
        NotificationResult badInt1 = service.notify(new NotificationRequest(ChannelType.INTERNAL, "100u", "bad"));
        NotificationResult badInt2 = service.notify(new NotificationRequest(ChannelType.INTERNAL, "u-100", "bad"));
        verify("T20 [V10-A] NotificationService enforces R2 for INTERNAL format",
                okInt.success() && !badInt1.success() && !badInt2.success());

        verify("T21 [V10-B] addInternalFormatTest(u100) == true, a1 == true",
                addInternalFormatTest("u100") && addInternalFormatTest("a1"));

        // Воспроизведение дефекта старой проверки (u-100 / 100u проходили !isBlank()) и подтверждение исправления
        boolean oldNaiveCheckWouldAccept = !"a-1".isBlank();
        verify("T22 [V10-B] addInternalFormatTest rejects 100u and a-1 (defect reproduction & fix)",
                oldNaiveCheckWouldAccept && !addInternalFormatTest("100u") && !addInternalFormatTest("a-1"));
    }

    private static void runCsvChecks(Path csvPath) {
        System.out.println("\n--- Data-driven проверка: " + csvPath + " ---");
        if (!Files.exists(csvPath)) {
            System.out.println("CSV файл не найден: " + csvPath);
            return;
        }
        NotificationService service = new NotificationService(new ChannelFactory());
        int total = 0;
        int ok = 0;
        int err = 0;
        try {
            List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.isBlank()) {
                    continue;
                }
                total++;
                String[] parts = line.split(";", -1);
                ChannelType type = ChannelType.valueOf(parts[0].trim());
                String recipient = parts.length > 1 ? parts[1] : "";
                String message = parts.length > 2 ? parts[2] : "";
                NotificationResult res = service.notify(new NotificationRequest(type, recipient, message));
                if (res.success()) {
                    ok++;
                } else {
                    err++;
                }
                System.out.println("Row " + i + ": " + type + " | '" + recipient + "' -> success="
                        + res.success() + " (" + res.details() + ")");
            }
            System.out.println("CSV Summary: total=" + total + ", success=" + ok + ", failed=" + err);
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
                NotificationService service = new NotificationService(new ChannelFactory());
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (TYPE;recipient;message) или 'exit':");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine().trim();
                    if ("exit".equalsIgnoreCase(s)) {
                        break;
                    }
                    String[] p = s.split(";", -1);
                    if (p.length < 3) {
                        continue;
                    }
                    try {
                        NotificationResult res = service.notify(new NotificationRequest(
                                ChannelType.valueOf(p[0].trim().toUpperCase()), p[1], p[2]));
                        System.out.println("Результат: success=" + res.success() + ", details=" + res.details());
                    } catch (Exception e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
            }
        }
    }
}
