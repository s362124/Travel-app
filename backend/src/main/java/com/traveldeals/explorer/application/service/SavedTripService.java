package com.traveldeals.explorer.application.service;

import com.traveldeals.explorer.domain.model.Price;
import com.traveldeals.explorer.domain.model.Route;
import com.traveldeals.explorer.domain.model.SavedTrip;
import com.traveldeals.explorer.domain.port.SavedTripStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
public class SavedTripService {

    private final SavedTripStore savedTripStore;
    private final Clock clock;

    public SavedTripService(SavedTripStore savedTripStore, Clock clock) {
        this.savedTripStore = savedTripStore;
        this.clock = clock;
    }

    @Transactional
    public SavedTrip create(String airline, Route route, Price price) {
        SavedTrip newTrip = new SavedTrip(null, airline, route, price, Instant.now(clock));
        return savedTripStore.save(newTrip);
    }

    @Transactional(readOnly = true)
    public List<SavedTrip> list() {
        return savedTripStore.findAll();
    }

    @Transactional
    public void delete(Long id) {
        savedTripStore.deleteById(id);
    }
}
