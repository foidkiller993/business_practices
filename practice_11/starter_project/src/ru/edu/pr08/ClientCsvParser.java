package ru.edu.pr08;

public class ClientCsvParser {
    public ClientDraft parse(String line, int lineNumber) {
        if (line == null || line.isBlank()) {
            return null;
        }
        String[] parts = line.split(";", -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("ожидается 3 поля, получено " + parts.length);
        }
        String inn = parts[0];
        String name = parts[1];
        String email = parts[2];
        if (!inn.equals(inn.trim()) || !name.equals(name.trim()) || !email.equals(email.trim())) {
            throw new IllegalArgumentException("лишние пробелы в начале или конце поля");
        }
        return new ClientDraft(inn, name, email);
    }
}
