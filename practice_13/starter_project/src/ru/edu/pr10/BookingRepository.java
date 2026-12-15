package ru.edu.pr10;

import java.util.ArrayList;
import java.util.List;

public class BookingRepository {
    private final List<Booking> storage = new ArrayList<>();

    public void save(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("booking is null");
        }
        storage.add(booking);
    }

    public List<Booking> findByRoom(String roomId) {
        List<Booking> result = new ArrayList<>();
        if (roomId == null) {
            return List.of();
        }
        for (int i = 0; i < storage.size(); i++) {
            Booking current = storage.get(i);
            if (roomId.equals(current.roomId())) {
                result.add(current);
            }
        }
        return List.copyOf(result);
    }
}
