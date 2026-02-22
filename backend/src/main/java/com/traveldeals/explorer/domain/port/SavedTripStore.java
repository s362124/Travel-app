package com.traveldeals.explorer.domain.port;

import com.traveldeals.explorer.domain.model.SavedTrip;

import java.util.List;

public interface SavedTripStore {

    SavedTrip save(SavedTrip savedTrip);

    List<SavedTrip> findAll();

    void deleteById(Long id);
}
