package com.traveldeals.explorer.application.service;

import com.traveldeals.explorer.domain.model.Airport;
import com.traveldeals.explorer.domain.model.Price;
import com.traveldeals.explorer.domain.model.Route;
import com.traveldeals.explorer.domain.model.SavedTrip;
import com.traveldeals.explorer.domain.port.SavedTripStore;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class SavedTripServiceTest {

    @Test
    void createShouldPersistTripWithClockTimestamp() {
        SavedTripStore store = Mockito.mock(SavedTripStore.class);
        Instant fixedInstant = Instant.parse("2026-01-01T00:00:00Z");
        Clock fixedClock = Clock.fixed(fixedInstant, ZoneOffset.UTC);
        SavedTripService service = new SavedTripService(store, fixedClock);

        Route route = new Route(
                new Airport("JFK"),
                new Airport("SFO"),
                OffsetDateTime.parse("2026-02-10T08:00:00-05:00"),
                OffsetDateTime.parse("2026-02-10T11:45:00-08:00"),
                Duration.ofHours(6)
        );
        Price price = new Price(BigDecimal.valueOf(320.00), "USD");

        Mockito.when(store.save(Mockito.any(SavedTrip.class)))
                .thenAnswer(invocation -> {
                    SavedTrip input = invocation.getArgument(0);
                    return new SavedTrip(1L, input.airline(), input.route(), input.price(), input.createdAt());
                });

        SavedTrip saved = service.create("AA", route, price);

        ArgumentCaptor<SavedTrip> captor = ArgumentCaptor.forClass(SavedTrip.class);
        Mockito.verify(store).save(captor.capture());

        assertThat(captor.getValue().createdAt()).isEqualTo(fixedInstant);
        assertThat(saved.id()).isEqualTo(1L);
        assertThat(saved.airline()).isEqualTo("AA");
    }
}
