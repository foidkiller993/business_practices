package ru.edu.pr08;

import java.util.ArrayList;
import java.util.List;

public class ClientValidator {

    // Вариант 10 (Часть Б): проверяет наличие символов кириллицы в строке
    public boolean addHasCyrillic(String s) {
        if (s == null || s.isEmpty()) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (Character.UnicodeBlock.of(ch) == Character.UnicodeBlock.CYRILLIC) {
                return true;
            }
        }
        return false;
    }

    public List<String> validate(ClientDraft d) {
        List<String> errors = new ArrayList<>();
        if (d == null) {
            errors.add("пустая запись клиента");
            return errors;
        }

        // R3: ИНН 10 или 12 цифр
        String inn = d.inn();
        if (inn == null || inn.isEmpty()) {
            errors.add("ИНН не должен быть пустым");
        } else {
            boolean onlyDigits = true;
            for (int i = 0; i < inn.length(); i++) {
                if (!Character.isDigit(inn.charAt(i))) {
                    onlyDigits = false;
                    break;
                }
            }
            if (!onlyDigits) {
                errors.add("ИНН должен содержать только цифры");
            } else if (inn.length() != 10 && inn.length() != 12) {
                errors.add("ИНН должен содержать 10 или 12 цифр");
            }
        }

        // Наименование
        if (d.name() == null || d.name().isBlank()) {
            errors.add("наименование не должно быть пустым");
        }

        // R4 + Вариант 10 (Часть А): формат email и запрет русских букв
        String email = d.email();
        if (email == null || email.isEmpty()) {
            errors.add("email не должен быть пустым");
        } else {
            int firstAt = email.indexOf('@');
            int lastAt = email.lastIndexOf('@');
            if (firstAt < 0) {
                errors.add("email должен содержать @");
            } else if (firstAt != lastAt) {
                errors.add("email должен содержать ровно один символ @");
            } else if (firstAt == 0) {
                errors.add("email: пустая левая часть");
            } else if (firstAt == email.length() - 1) {
                errors.add("email: пустая правая часть");
            }
            if (addHasCyrillic(email)) {
                errors.add("email не должен содержать русских букв");
            }
        }

        return errors;
    }
}
