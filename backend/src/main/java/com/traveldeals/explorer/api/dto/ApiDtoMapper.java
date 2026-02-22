package com.traveldeals.explorer.api.dto;

import com.traveldeals.explorer.api.exception.BadRequestException;
import com.traveldeals.explorer.domain.model.Airport;
import com.traveldeals.explorer.domain.model.FlightOffer;
import com.traveldeals.explorer.domain.model.Price;
import com.traveldeals.explorer.domain.model.Route;
import com.traveldeals.explorer.domain.model.SavedTrip;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.format.DateTimeParseException;

@Component
public class ApiDtoMapper {

    private static final String DEFAULT_CURRENCY = "USD";

    public FlightOfferResponse toFlightOfferResponse(FlightOffer offer) {
        return new FlightOfferResponse(
                offer.externalId(),
                offer.route().origin().code(),
                offer.route().destination().code(),
                offer.airline(),
                offer.route().departureTime(),
                offer.route().arrivalTime(),
                offer.route().duration().toString(),
                offer.price().amount(),
                offer.price().currency()
        );
    }

    public SavedTripResponse toSavedTripResponse(SavedTrip savedTrip) {
        return new SavedTripResponse(
                savedTrip.id(),
                savedTrip.route().origin().code(),
                savedTrip.route().destination().code(),
                savedTrip.airline(),
                savedTrip.route().departureTime(),
                savedTrip.route().arrivalTime(),
                savedTrip.route().duration().toString(),
                savedTrip.price().amount(),
                savedTrip.createdAt()
        );
    }

    public Route toRoute(SavedTripRequest request) {
        return new Route(
                new Airport(request.origin()),
                new Airport(request.destination()),
                request.departureTime(),
                request.arrivalTime(),
                parseDuration(request.duration())
        );
    }

    public Price toPrice(SavedTripRequest request) {
        return new Price(request.price(), DEFAULT_CURRENCY);
    }

    private Duration parseDuration(String rawDuration) {
        try {
            return Duration.parse(rawDuration);
        } catch (DateTimeParseException ex) {
            throw new BadRequestException("Duration must be in ISO-8601 format, for example PT6H20M");
        }
    }
}
