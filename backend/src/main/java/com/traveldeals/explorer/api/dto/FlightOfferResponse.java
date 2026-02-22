package com.traveldeals.explorer.api.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record FlightOfferResponse(
        String id,
        String origin,
        String destination,
        String airline,
        OffsetDateTime departureTime,
        OffsetDateTime arrivalTime,
        String duration,
        BigDecimal price,
        String currency
) {
}
