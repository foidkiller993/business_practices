package ru.edu.pr08;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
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

    private static void runUnitTests() throws IOException {
        Client demo = new Client("7712345678", "ООО Ромашка", "info@r.ru");
        System.out.println("DEMO Client record: inn=" + demo.inn()
                + ", name=" + demo.name()
                + ", email=" + demo.email());

        ClientCsvParser parser = new ClientCsvParser();
        ClientValidator validator = new ClientValidator();

        ClientDraft d1 = parser.parse("1234567890;Иван;ivan@mail.ru", 2);
        verify("T01 ClientCsvParser корректная строка -> inn=1234567890",
                d1 != null && "1234567890".equals(d1.inn()));

        boolean threwFields = false;
        try {
            parser.parse("1234567890;Иван", 3);
        } catch (IllegalArgumentException e) {
            threwFields = e.getMessage().contains("ожидается 3 поля");
        }
        verify("T02 ClientCsvParser 2 поля -> IAE", threwFields);
        verify("T03 ClientCsvParser пустая строка -> null", parser.parse("   ", 4) == null);

        verify("T04 ClientValidator ИНН 10 цифр -> valid",
                validator.validate(new ClientDraft("1234567890", "ООО Тест", "a@b.ru")).isEmpty());
        verify("T05 ClientValidator ИНН 12 цифр -> valid",
                validator.validate(new ClientDraft("123456789012", "ИП Иванов", "a@b.ru")).isEmpty());
        verify("T06 ClientValidator ИНН 11 цифр -> ошибка",
                validator.validate(new ClientDraft("12345678901", "ООО", "a@b.ru")).toString().contains("10 или 12"));
        verify("T07 ClientValidator ИНН с буквами -> ошибка",
                validator.validate(new ClientDraft("12345abc90", "ООО", "a@b.ru")).toString().contains("только цифры"));
        verify("T08 ClientValidator email с @ -> valid",
                validator.validate(new ClientDraft("1234567890", "ООО", "user@mail.ru")).isEmpty());
        verify("T09 ClientValidator email без @ -> ошибка",
                validator.validate(new ClientDraft("1234567890", "ООО", "usermail.ru")).toString().contains("@"));
        verify("T10 ClientValidator email пустая левая часть -> ошибка",
                validator.validate(new ClientDraft("1234567890", "ООО", "@mail.ru")).toString().contains("левая часть"));

        Path tempDir = Files.createTempDirectory("pr11_misha_");
        Path validCsv = tempDir.resolve("valid.csv");
        Files.writeString(validCsv,
                "inn;name;email\n"
                        + "1111111111;Клиент 1;c1@mail.ru\n"
                        + "2222222222;Клиент 2;c2@mail.ru\n"
                        + "3333333333;Клиент 3;c3@mail.ru\n", StandardCharsets.UTF_8);
        ImportResult r11 = new ClientImporter(new ClientRepository()).importFile(validCsv);
        verify("T11 ClientImporter валидный файл -> accepted=3, rejected=0",
                r11.accepted() == 3 && r11.rejected() == 0);

        Path badCsv = tempDir.resolve("bad.csv");
        Files.writeString(badCsv,
                "inn;name;email\n"
                        + "1111111111;Ок;ok@mail.ru\n"
                        + "123;Плохой ИНН;ok2@mail.ru\n"
                        + "2222222222;Без собаки;badmail\n", StandardCharsets.UTF_8);
        ImportResult r12 = new ClientImporter(new ClientRepository()).importFile(badCsv);
        verify("T12 ClientImporter с 2 плохими строками -> accepted=1, rejected=2 (R6)",
                r12.accepted() == 1 && r12.rejected() == 2 && r12.errors().size() == 2);

        boolean threwMissing = false;
        try {
            new ClientImporter(new ClientRepository()).importFile(tempDir.resolve("absent.csv"));
        } catch (IOException e) {
            threwMissing = true;
        }
        verify("T13 ClientImporter несуществующий файл -> IOException (R7)", threwMissing);

        Path headerAndDup = tempDir.resolve("hdr_dup.csv");
        Files.writeString(headerAndDup,
                "inn;name;email\n"
                        + "4444444444;Первый;one@mail.ru\n"
                        + "\n"
                        + "4444444444;Дубликат;two@mail.ru\n"
                        + "5555555555;Второй;three@mail.ru\n", StandardCharsets.UTF_8);
        ImportResult r14 = new ClientImporter(new ClientRepository()).importFile(headerAndDup);
        verify("T14 Заголовок пропущен, пустые строки игнорируются, дубликат отклонён (R1, R8)",
                r14.accepted() == 2 && r14.rejected() == 1);
        verify("T15 Повторный подсчёт дубликата ИНН", r14.rejected() == 1);
        verify("T16 Пустые строки не попадают в статистику", (r14.accepted() + r14.rejected()) == 3);

        ImportResult r17 = new ImportResult(5, 2, List.of(new ImportError(4, "причина")));
        verify("T17 ImportResult getters (5, 2)", r17.accepted() == 5 && r17.rejected() == 2);
        verify("T18 ImportError форматируется как 'строка N: причина' (R5)",
                "строка 4: причина".equals(r17.errors().get(0).toString())
                        && r12.errors().get(0).toString().startsWith("строка 3:"));

        // 19-22: Вариант 10 (Часть А и Часть Б)
        List<String> cyrLocalErr = validator.validate(new ClientDraft("1234567890", "Иван Петров", "иван@mail.ru"));
        List<String> cyrDomErr = validator.validate(new ClientDraft("1234567890", "Иван Петров", "ivan@почта.рф"));
        List<String> homoglyphErr = validator.validate(new ClientDraft("1234567890", "Анна", "aнna@mail.ru"));
        List<String> cyrNameValid = validator.validate(new ClientDraft("1234567890", "ООО Ромашка", "info@romashka.ru"));
        verify("T19 [V10-A] Кириллица и омоглифы в email отклоняются, кириллица в name разрешена",
                !cyrLocalErr.isEmpty() && !cyrDomErr.isEmpty() && !homoglyphErr.isEmpty() && cyrNameValid.isEmpty());

        Path cyrCsv = tempDir.resolve("cyr.csv");
        Files.writeString(cyrCsv,
                "inn;name;email\n"
                        + "1234567890;Ольга;olga@example.com\n"
                        + "1234567891;Иван;иван@example.com\n"
                        + "1234567892;Пётр;petr@mail.ru\n", StandardCharsets.UTF_8);
        ImportResult r20 = new ClientImporter(new ClientRepository()).importFile(cyrCsv);
        verify("T20 [V10-A] ClientImporter отклоняет строку с кириллицей в email и продолжает импорт",
                r20.accepted() == 2 && r20.rejected() == 1);

        verify("T21 [V10-B] addHasCyrillic распознаёт А-Я, а-я, Ё/ё и смешанные строки",
                validator.addHasCyrillic("иван@mail.ru")
                        && validator.addHasCyrillic("Ёлка")
                        && validator.addHasCyrillic("aнna@mail.ru"));

        verify("T22 [V10-B] addHasCyrillic возвращает false для латиницы, пустой строки и null",
                !validator.addHasCyrillic("ivan@mail.ru")
                        && !validator.addHasCyrillic("")
                        && !validator.addHasCyrillic(null));
    }

    private static void runDataDrivenTests(Path csvPath) {
        System.out.println("\n--- Data-driven проверка: " + csvPath + " ---");
        if (!Files.exists(csvPath)) {
            System.out.println("CSV файл не найден: " + csvPath);
            return;
        }
        try {
            ClientRepository repo = new ClientRepository();
            ClientImporter importer = new ClientImporter(repo);
            ImportResult result = importer.importFile(csvPath);
            System.out.println("Итог импорта: accepted=" + result.accepted()
                    + ", rejected=" + result.rejected()
                    + ", stored=" + repo.size());
            List<ImportError> errs = result.errors();
            for (int i = 0; i < errs.size(); i++) {
                System.out.println("  ERR -> " + errs.get(i));
            }
        } catch (IOException e) {
            System.out.println("Ошибка файла: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws IOException {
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
                ClientRepository repo = new ClientRepository();
                ClientImporter importer = new ClientImporter(repo);
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (путь к CSV) или 'exit':");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine().trim();
                    if (s.isEmpty() || "exit".equalsIgnoreCase(s)) {
                        break;
                    }
                    try {
                        ImportResult res = importer.importFile(Path.of(s));
                        System.out.println("accepted=" + res.accepted() + ", rejected=" + res.rejected());
                    } catch (IOException e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
            }
        }
    }
}
