package com.traveldeals.explorer.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;

public record SavedTripResponse(
        Long id,
        String origin,
        String destination,
        String airline,
        OffsetDateTime departureTime,
        OffsetDateTime arrivalTime,
        String duration,
        BigDecimal price,
        Instant createdAt
) {
}
