package ru.edu.pr04;

public record Employee(String id, String fullName) {
    public Employee {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("employee id is null or blank");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("employee fullName is null or blank");
        }
    }
}
