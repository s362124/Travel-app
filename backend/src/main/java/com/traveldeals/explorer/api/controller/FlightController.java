package com.traveldeals.explorer.api.controller;

import com.traveldeals.explorer.api.dto.ApiDtoMapper;
import com.traveldeals.explorer.api.dto.FlightSearchResponse;
import com.traveldeals.explorer.api.exception.BadRequestException;
import com.traveldeals.explorer.application.service.FlightSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Locale;

@RestController
@Validated
@RequestMapping("/api/flights")
@Tag(name = "Flights", description = "Search available flight offers")
public class FlightController {

    private final FlightSearchService flightSearchService;
    private final ApiDtoMapper apiDtoMapper;

    public FlightController(FlightSearchService flightSearchService, ApiDtoMapper apiDtoMapper) {
        this.flightSearchService = flightSearchService;
        this.apiDtoMapper = apiDtoMapper;
    }

    @GetMapping("/search")
    @Operation(summary = "Search flights", description = "Returns normalized flight offers from external provider")
    public FlightSearchResponse searchFlights(
            @RequestParam
            @Pattern(regexp = "^[A-Za-z]{3}$", message = "origin must be a 3-letter IATA code")
            String origin,
            @RequestParam
            @Pattern(regexp = "^[A-Za-z]{3}$", message = "destination must be a 3-letter IATA code")
            String destination,
            @RequestParam
            @NotNull
            @FutureOrPresent(message = "departureDate must be today or in the future")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate departureDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate returnDate,
            @RequestParam(required = false)
            Boolean nonStop,
            @RequestParam(required = false)
            @Pattern(
                    regexp = "^(ECONOMY|PREMIUM_ECONOMY|BUSINESS|FIRST)$",
                    message = "travelClass must be one of: ECONOMY, PREMIUM_ECONOMY, BUSINESS, FIRST"
            )
            String travelClass
    ) {
        if (returnDate != null && returnDate.isBefore(departureDate)) {
            throw new BadRequestException("returnDate cannot be before departureDate");
        }
        var offers = flightSearchService.search(
                        origin.toUpperCase(Locale.ROOT),
                        destination.toUpperCase(Locale.ROOT),
                        departureDate,
                        returnDate,
                        nonStop,
                        travelClass
                )
                .stream()
                .map(apiDtoMapper::toFlightOfferResponse)
                .toList();
        return new FlightSearchResponse(offers);
    }
}
