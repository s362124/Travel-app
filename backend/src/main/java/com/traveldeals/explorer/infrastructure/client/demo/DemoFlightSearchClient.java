package com.traveldeals.explorer.infrastructure.client.demo;

import com.traveldeals.explorer.domain.model.Airport;
import com.traveldeals.explorer.domain.model.FlightOffer;
import com.traveldeals.explorer.domain.model.Price;
import com.traveldeals.explorer.domain.model.Route;
import com.traveldeals.explorer.domain.port.FlightSearchGateway;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

@Component
@ConditionalOnProperty(name = "app.flight-search.provider", havingValue = "demo", matchIfMissing = true)
public class DemoFlightSearchClient implements FlightSearchGateway {

    private static final List<String> AIRLINES = List.of("SK", "DY", "LH", "KL", "BA", "UA", "DL", "AF");
    private static final Map<String, BigDecimal> CABIN_MULTIPLIER = Map.of(
            "ECONOMY", BigDecimal.ONE,
            "PREMIUM_ECONOMY", new BigDecimal("1.35"),
            "BUSINESS", new BigDecimal("2.10"),
            "FIRST", new BigDecimal("3.10")
    );

    @Override
    public List<FlightOffer> search(
            String origin,
            String destination,
            LocalDate departureDate,
            LocalDate returnDate,
            Boolean nonStop,
            String travelClass
    ) {
        boolean nonStopOnly = Boolean.TRUE.equals(nonStop);
        String normalizedClass = normalizeTravelClass(travelClass);
        Random random = seededRandom(origin, destination, departureDate, returnDate, nonStopOnly, normalizedClass);
        OffsetDateTime firstDeparture = departureDate.atTime(5, 30).atOffset(ZoneOffset.UTC);

        int offerCount = nonStopOnly ? 6 : 9;
        List<FlightOffer> offers = java.util.stream.IntStream.range(0, offerCount)
                .mapToObj(index -> buildOffer(
                        origin,
                        destination,
                        departureDate,
                        firstDeparture,
                        index,
                        random,
                        nonStopOnly,
                        normalizedClass
                ))
                .sorted(Comparator.comparing(offer -> offer.price().amount()))
                .toList();

        return offers;
    }

    private FlightOffer buildOffer(
            String origin,
            String destination,
            LocalDate departureDate,
            OffsetDateTime firstDeparture,
            int index,
            Random random,
            boolean nonStopOnly,
            String normalizedClass
    ) {
        int departureOffsetMinutes = 55 + (index * 92) + random.nextInt(35);
        int durationMinutes = nonStopOnly ? 130 + random.nextInt(285) : 190 + random.nextInt(430);
        OffsetDateTime departureTime = firstDeparture.plusMinutes(departureOffsetMinutes);
        OffsetDateTime arrivalTime = departureTime.plusMinutes(durationMinutes);

        int baseFare = 180 + (durationMinutes / 5) + random.nextInt(140);
        BigDecimal multiplier = CABIN_MULTIPLIER.getOrDefault(normalizedClass, BigDecimal.ONE);
        BigDecimal finalFare = BigDecimal.valueOf(baseFare)
                .multiply(multiplier)
                .setScale(2, RoundingMode.HALF_UP);

        String airline = AIRLINES.get((index + random.nextInt(AIRLINES.size())) % AIRLINES.size());
        String offerId = "demo-%s-%s-%s-%02d".formatted(origin, destination, departureDate, index + 1);

        Route route = new Route(
                new Airport(origin),
                new Airport(destination),
                departureTime,
                arrivalTime,
                Duration.ofMinutes(durationMinutes)
        );
        Price price = new Price(finalFare, "USD");
        return new FlightOffer(offerId, airline, route, price);
    }

    private Random seededRandom(
            String origin,
            String destination,
            LocalDate departureDate,
            LocalDate returnDate,
            boolean nonStopOnly,
            String normalizedClass
    ) {
        int seed = Objects.hash(origin, destination, departureDate, returnDate, nonStopOnly, normalizedClass);
        return new Random(seed);
    }

    private String normalizeTravelClass(String value) {
        if (value == null) {
            return "ECONOMY";
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        return normalized.isEmpty() ? "ECONOMY" : normalized;
    }
}
