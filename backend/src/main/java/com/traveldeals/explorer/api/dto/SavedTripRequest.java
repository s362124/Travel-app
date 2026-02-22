package com.traveldeals.explorer.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record SavedTripRequest(
        @NotBlank
        @Pattern(regexp = "^[A-Za-z]{3}$", message = "Origin must be a 3-letter IATA code")
        String origin,
        @NotBlank
        @Pattern(regexp = "^[A-Za-z]{3}$", message = "Destination must be a 3-letter IATA code")
        String destination,
        @NotBlank
        String airline,
        @NotNull
        OffsetDateTime departureTime,
        @NotNull
        OffsetDateTime arrivalTime,
        @NotBlank
        String duration,
        @NotNull
        @DecimalMin(value = "0.0", inclusive = true)
        BigDecimal price
) {
}
