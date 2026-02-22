package com.traveldeals.explorer.domain.model;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Objects;

public record Route(
        Airport origin,
        Airport destination,
        OffsetDateTime departureTime,
        OffsetDateTime arrivalTime,
        Duration duration
) {
    public Route {
        Objects.requireNonNull(origin, "Origin is required");
        Objects.requireNonNull(destination, "Destination is required");
        Objects.requireNonNull(departureTime, "Departure time is required");
        Objects.requireNonNull(arrivalTime, "Arrival time is required");
        Objects.requireNonNull(duration, "Duration is required");
    }
}
