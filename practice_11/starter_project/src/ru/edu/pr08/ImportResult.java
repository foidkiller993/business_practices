package ru.edu.pr08;

import java.util.List;

public class ImportResult {
    private final int accepted;
    private final int rejected;
    private final List<ImportError> errors;

    public ImportResult(int accepted, int rejected, List<ImportError> errors) {
        this.accepted = accepted;
        this.rejected = rejected;
        this.errors = List.copyOf(errors);
    }

    public int accepted() {
        return accepted;
    }

    public int rejected() {
        return rejected;
    }

    public List<ImportError> errors() {
        return errors;
    }
}
