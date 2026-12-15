package ru.edu.pr08;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ClientImporter {
    private final ClientRepository repository;
    private final ClientCsvParser parser = new ClientCsvParser();
    private final ClientValidator validator = new ClientValidator();

    public ClientImporter(ClientRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("repository is null");
        }
        this.repository = repository;
    }

    public ImportResult importFile(Path path) throws IOException {
        if (path == null || !Files.exists(path)) {
            throw new IOException("Файл не найден: " + path);
        }

        int accepted = 0;
        int rejected = 0;
        List<ImportError> errors = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine(); // R1: пропуск заголовка
            if (header == null) {
                return new ImportResult(0, 0, errors);
            }

            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank() || line.trim().startsWith("#")) {
                    continue;
                }
                // R6: try/catch внутри цикла, чтобы ошибка одной строки не прерывала импорт
                try {
                    ClientDraft draft = parser.parse(line, lineNumber);
                    if (draft == null) {
                        continue;
                    }
                    List<String> valErrors = validator.validate(draft);
                    if (!valErrors.isEmpty()) {
                        rejected++;
                        errors.add(new ImportError(lineNumber, String.join("; ", valErrors)));
                        continue;
                    }
                    if (repository.findByInn(draft.inn()) != null) {
                        rejected++;
                        errors.add(new ImportError(lineNumber, "дубликат ИНН " + draft.inn()));
                        continue;
                    }
                    repository.save(new Client(draft.inn(), draft.name(), draft.email()));
                    accepted++;
                } catch (Exception e) {
                    rejected++;
                    errors.add(new ImportError(lineNumber, e.getMessage()));
                }
            }
        }

        return new ImportResult(accepted, rejected, errors);
    }
}
