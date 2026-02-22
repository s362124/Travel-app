package com.traveldeals.explorer.infrastructure.persistence.mapper;

import com.traveldeals.explorer.domain.model.Airport;
import com.traveldeals.explorer.domain.model.Price;
import com.traveldeals.explorer.domain.model.Route;
import com.traveldeals.explorer.domain.model.SavedTrip;
import com.traveldeals.explorer.infrastructure.persistence.entity.SavedTripEntity;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class SavedTripEntityMapper {

    private static final String DEFAULT_CURRENCY = "USD";

    public SavedTripEntity toEntity(SavedTrip savedTrip) {
        SavedTripEntity entity = new SavedTripEntity();
        entity.setId(savedTrip.id());
        entity.setOrigin(savedTrip.route().origin().code());
        entity.setDestination(savedTrip.route().destination().code());
        entity.setAirline(savedTrip.airline());
        entity.setDepartureTime(savedTrip.route().departureTime());
        entity.setArrivalTime(savedTrip.route().arrivalTime());
        entity.setDuration(savedTrip.route().duration().toString());
        entity.setPrice(savedTrip.price().amount());
        entity.setCreatedAt(savedTrip.createdAt());
        return entity;
    }

    public SavedTrip toDomain(SavedTripEntity entity) {
        return new SavedTrip(
                entity.getId(),
                entity.getAirline(),
                new Route(
                        new Airport(entity.getOrigin()),
                        new Airport(entity.getDestination()),
                        entity.getDepartureTime(),
                        entity.getArrivalTime(),
                        Duration.parse(entity.getDuration())
                ),
                new Price(entity.getPrice(), DEFAULT_CURRENCY),
                entity.getCreatedAt()
        );
    }
}
