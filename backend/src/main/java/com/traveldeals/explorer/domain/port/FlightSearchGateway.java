package com.traveldeals.explorer.domain.port;

import com.traveldeals.explorer.domain.model.FlightOffer;

import java.time.LocalDate;
import java.util.List;

public interface FlightSearchGateway {

    List<FlightOffer> search(
            String origin,
            String destination,
            LocalDate departureDate,
            LocalDate returnDate,
            Boolean nonStop,
            String travelClass
    );
}
