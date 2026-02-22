package com.traveldeals.explorer.domain.exception;

public class SavedTripNotFoundException extends RuntimeException {

    public SavedTripNotFoundException(Long id) {
        super("Saved trip with id %d was not found".formatted(id));
    }
}
