package ru.edu.pr05;

import java.time.LocalDate;

public class BusinessTrip {
    private final String id;
    private final LocalDate start;
    private final LocalDate end;
    private TripStatus status = TripStatus.DRAFT;
    private String rejectionReason;

    public BusinessTrip(String id, LocalDate start, LocalDate end) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id is null or blank");
        }
        if (start == null || end == null || start.isAfter(end)) {
            throw new IllegalArgumentException("start must be <= end");
        }
        this.id = id.trim();
        this.start = start;
        this.end = end;
    }

    public void submit() {
        if (status != TripStatus.DRAFT) {
            throw new IllegalStateException("Ошибка перехода: " + status + " → SUBMITTED недопустим");
        }
        // Вариант 10 (Часть А): R3 блокирует submit, если дата начала в прошлом
        if (start.isBefore(LocalDate.now())) {
            throw new IllegalStateException("R3: нельзя отправить заявку с датой начала в прошлом (" + start + ")");
        }
        this.status = TripStatus.SUBMITTED;
    }

    public void approve() {
        if (status != TripStatus.SUBMITTED) {
            throw new IllegalStateException("Ошибка перехода: " + status + " → APPROVED недопустим");
        }
        this.status = TripStatus.APPROVED;
    }

    public void reject(String reason) {
        if (status != TripStatus.SUBMITTED) {
            throw new IllegalStateException("Ошибка перехода: " + status + " → REJECTED недопустим");
        }
        if (reason == null || reason.length() < 10) {
            int len = (reason == null) ? 0 : reason.length();
            throw new IllegalArgumentException("rejectionReason must be at least 10 characters, got " + len);
        }
        this.rejectionReason = reason;
        this.status = TripStatus.REJECTED;
    }

    public void cancel() {
        if (status == TripStatus.REJECTED || status == TripStatus.COMPLETED || status == TripStatus.CANCELLED) {
            throw new IllegalStateException("Ошибка перехода: " + status + " → CANCELLED недопустим");
        }
        this.status = TripStatus.CANCELLED;
    }

    public void complete() {
        complete(LocalDate.now());
    }

    public void complete(LocalDate today) {
        if (status != TripStatus.APPROVED) {
            throw new IllegalStateException("Ошибка перехода: " + status + " → COMPLETED недопустим");
        }
        if (today == null || today.isBefore(end)) {
            throw new IllegalStateException("complete возможен только после " + end);
        }
        this.status = TripStatus.COMPLETED;
    }

    // Вариант 10 (Часть Б): true, если дата начала строго в будущем
    public static boolean addIsFutureTrip(BusinessTrip trip) {
        if (trip == null || trip.start == null) {
            return false;
        }
        return trip.start.isAfter(LocalDate.now());
    }

    public String getId() {
        return id;
    }

    public LocalDate getStart() {
        return start;
    }

    public LocalDate getEnd() {
        return end;
    }

    public TripStatus getStatus() {
        return status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    @Override
    public String toString() {
        return "BusinessTrip{id='" + id + "', start=" + start + ", end=" + end + ", status=" + status + "}";
    }
}
