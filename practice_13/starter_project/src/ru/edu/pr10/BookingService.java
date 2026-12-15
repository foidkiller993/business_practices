package ru.edu.pr10;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class BookingService {

    // Вариант 10 (Часть А): минимальная длительность снижена с 15 до 5 минут
    public static final Duration MIN_DURATION = Duration.ofMinutes(5);
    public static final Duration MAX_DURATION = Duration.ofHours(8);

    private final BookingRepository repository;

    public BookingService(BookingRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("repository is null");
        }
        this.repository = repository;
    }

    public Booking book(String id, String room, LocalDateTime start, LocalDateTime end, LocalDateTime now) {
        if (id == null || id.isBlank() || room == null || room.isBlank()
                || start == null || end == null || now == null) {
            throw new IllegalArgumentException("booking parameters must not be empty");
        }

        // R1: окончание строго позже начала
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("R1: end must be after start");
        }

        // R2 (Вариант 10): длительность от 5 минут до 8 часов включительно
        Duration duration = Duration.between(start, end);
        if (duration.compareTo(MIN_DURATION) < 0 || duration.compareTo(MAX_DURATION) > 0) {
            throw new IllegalArgumentException("R2: duration must be between 5 minutes and 8 hours");
        }

        // R5: начало бронирования не может быть в прошлом
        if (start.isBefore(now)) {
            throw new IllegalArgumentException("R5: booking cannot start in the past");
        }

        // R3 и R4: проверка доступности комнаты
        if (!isAvailable(room, start, end)) {
            throw new IllegalArgumentException("R3: room is not available");
        }

        Booking booking = new Booking(id, room, start, end);
        repository.save(booking);
        return booking;
    }

    public boolean isAvailable(String room, LocalDateTime start, LocalDateTime end) {
        if (room == null || start == null || end == null) {
            return false;
        }
        List<Booking> existing = repository.findByRoom(room);
        for (int i = 0; i < existing.size(); i++) {
            if (overlaps(existing.get(i), start, end)) {
                return false;
            }
        }
        return true;
    }

    boolean overlaps(Booking b, LocalDateTime start, LocalDateTime end) {
        return start.isBefore(b.end()) && b.start().isBefore(end);
    }

    // Вариант 10 (Часть Б): поиск ближайшего свободного начала для интервала длительностью length
    public Optional<LocalDateTime> addNextFreeSlot(String room, LocalDateTime from, Duration length) {
        if (room == null || room.isBlank() || from == null
                || length == null || length.isNegative() || length.isZero()) {
            return Optional.empty();
        }
        List<Booking> existing = repository.findByRoom(room);
        LocalDateTime candidate = from;
        boolean shifted = true;
        while (shifted) {
            shifted = false;
            LocalDateTime candidateEnd = candidate.plus(length);
            for (int i = 0; i < existing.size(); i++) {
                Booking b = existing.get(i);
                if (overlaps(b, candidate, candidateEnd) && b.end().isAfter(candidate)) {
                    candidate = b.end();
                    shifted = true;
                }
            }
        }
        return Optional.of(candidate);
    }
}
