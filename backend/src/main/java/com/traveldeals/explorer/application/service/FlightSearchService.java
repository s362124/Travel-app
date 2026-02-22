package com.traveldeals.explorer.application.service;

import com.traveldeals.explorer.domain.model.FlightOffer;
import com.traveldeals.explorer.domain.port.FlightSearchGateway;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class FlightSearchService {

    private final FlightSearchGateway flightSearchGateway;

    public FlightSearchService(FlightSearchGateway flightSearchGateway) {
        this.flightSearchGateway = flightSearchGateway;
    }

    public List<FlightOffer> search(String origin, String destination, LocalDate departureDate) {
        return search(origin, destination, departureDate, null, null, null);
    }

    public List<FlightOffer> search(
            String origin,
            String destination,
            LocalDate departureDate,
            LocalDate returnDate,
            Boolean nonStop,
            String travelClass
    ) {
        return flightSearchGateway.search(
                origin,
                destination,
                departureDate,
                returnDate,
                nonStop,
                travelClass
        );
    }
}
