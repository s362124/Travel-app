package com.traveldeals.explorer.domain.model;

import java.util.Objects;

public record FlightOffer(
        String externalId,
        String airline,
        Route route,
        Price price
) {

    public FlightOffer {
        Objects.requireNonNull(externalId, "External id is required");
        Objects.requireNonNull(airline, "Airline is required");
        Objects.requireNonNull(route, "Route is required");
        Objects.requireNonNull(price, "Price is required");
    }
}
