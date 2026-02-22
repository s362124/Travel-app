package com.traveldeals.explorer.application.service;

import com.traveldeals.explorer.domain.model.Airport;
import com.traveldeals.explorer.domain.model.FlightOffer;
import com.traveldeals.explorer.domain.model.Price;
import com.traveldeals.explorer.domain.model.Route;
import com.traveldeals.explorer.domain.port.FlightSearchGateway;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FlightSearchServiceTest {

    @Test
    void shouldReturnOffersFromGateway() {
        FlightOffer expectedOffer = new FlightOffer(
                "offer-1",
                "LH",
                new Route(
                        new Airport("MUC"),
                        new Airport("LHR"),
                        OffsetDateTime.parse("2026-05-10T08:00:00+02:00"),
                        OffsetDateTime.parse("2026-05-10T09:30:00+01:00"),
                        Duration.ofMinutes(150)
                ),
                new Price(BigDecimal.valueOf(120.00), "EUR")
        );

        FlightSearchGateway gateway = Mockito.mock(FlightSearchGateway.class);
        Mockito.when(gateway.search("MUC", "LHR", LocalDate.parse("2026-05-10"), null, null, null))
                .thenReturn(List.of(expectedOffer));

        FlightSearchService service = new FlightSearchService(gateway);
        List<FlightOffer> offers = service.search("MUC", "LHR", LocalDate.parse("2026-05-10"), null, null, null);

        assertThat(offers).containsExactly(expectedOffer);
    }
}
