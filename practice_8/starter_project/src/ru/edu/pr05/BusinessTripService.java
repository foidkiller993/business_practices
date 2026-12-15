package ru.edu.pr05;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BusinessTripService {
    private final List<BusinessTrip> storage = new ArrayList<>();

    public BusinessTrip create(String id, LocalDate start, LocalDate end) {
        BusinessTrip trip = new BusinessTrip(id, start, end);
        storage.add(trip);
        return trip;
    }

    public List<BusinessTrip> findByStatus(TripStatus status) {
        List<BusinessTrip> found = new ArrayList<>();
        for (int i = 0; i < storage.size(); i++) {
            BusinessTrip t = storage.get(i);
            if (t.getStatus() == status) {
                found.add(t);
            }
        }
        return List.copyOf(found);
    }

    public List<BusinessTrip> getAllTrips() {
        return List.copyOf(storage);
    }

    public boolean addIsFutureTrip(BusinessTrip trip) {
        return BusinessTrip.addIsFutureTrip(trip);
    }
}
