package com.traveldeals.explorer.domain.model;

import java.time.Instant;
import java.util.Objects;

public record SavedTrip(
        Long id,
        String airline,
        Route route,
        Price price,
        Instant createdAt
) {

    public SavedTrip {
        Objects.requireNonNull(airline, "Airline is required");
        Objects.requireNonNull(route, "Route is required");
        Objects.requireNonNull(price, "Price is required");
        Objects.requireNonNull(createdAt, "Created time is required");
    }
}
