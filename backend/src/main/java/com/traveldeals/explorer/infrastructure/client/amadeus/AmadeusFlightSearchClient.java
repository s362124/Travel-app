package com.traveldeals.explorer.infrastructure.client.amadeus;

import com.fasterxml.jackson.databind.JsonNode;
import com.traveldeals.explorer.api.exception.ExternalApiException;
import com.traveldeals.explorer.domain.model.Airport;
import com.traveldeals.explorer.domain.model.FlightOffer;
import com.traveldeals.explorer.domain.model.Price;
import com.traveldeals.explorer.domain.model.Route;
import com.traveldeals.explorer.domain.port.FlightSearchGateway;
import com.traveldeals.explorer.infrastructure.config.AmadeusProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@ConditionalOnProperty(name = "app.flight-search.provider", havingValue = "amadeus")
public class AmadeusFlightSearchClient implements FlightSearchGateway {

    private final WebClient webClient;
    private final AmadeusProperties properties;
    private final AmadeusTokenClient tokenClient;

    public AmadeusFlightSearchClient(
            @Qualifier("amadeusWebClient") WebClient webClient,
            AmadeusProperties properties,
            AmadeusTokenClient tokenClient
    ) {
        this.webClient = webClient;
        this.properties = properties;
        this.tokenClient = tokenClient;
    }

    @Override
    public List<FlightOffer> search(
            String origin,
            String destination,
            LocalDate departureDate,
            LocalDate returnDate,
            Boolean nonStop,
            String travelClass
    ) {
        String token = tokenClient.getValidToken();
        try {
            JsonNode response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(properties.flightSearchPath())
                            .queryParam("originLocationCode", origin)
                            .queryParam("destinationLocationCode", destination)
                            .queryParam("departureDate", departureDate)
                            .queryParamIfPresent("returnDate", java.util.Optional.ofNullable(returnDate))
                            .queryParamIfPresent("nonStop", java.util.Optional.ofNullable(nonStop))
                            .queryParamIfPresent("travelClass", java.util.Optional.ofNullable(travelClass))
                            .queryParam("adults", 1)
                            .queryParam("max", 20)
                            .build())
                    .headers(headers -> headers.setBearerAuth(token))
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block(Duration.ofSeconds(properties.requestTimeoutSeconds()));

            return parseOffers(response);
        } catch (WebClientResponseException ex) {
            throw new ExternalApiException("Amadeus flight search failed: " + ex.getStatusCode(), ex);
        } catch (RuntimeException ex) {
            throw new ExternalApiException("Failed to fetch flight offers from Amadeus", ex);
        }
    }

    private List<FlightOffer> parseOffers(JsonNode response) {
        if (response == null || !response.has("data") || !response.get("data").isArray()) {
            return List.of();
        }

        List<FlightOffer> offers = new ArrayList<>();
        for (JsonNode offerNode : response.get("data")) {
            FlightOffer flightOffer = parseOffer(offerNode);
            if (flightOffer != null) {
                offers.add(flightOffer);
            }
        }
        return offers;
    }

    private FlightOffer parseOffer(JsonNode offerNode) {
        try {
            JsonNode itinerary = offerNode.path("itineraries").get(0);
            JsonNode segments = itinerary.path("segments");
            if (!segments.isArray() || segments.size() == 0) {
                return null;
            }

            JsonNode firstSegment = segments.get(0);
            JsonNode lastSegment = segments.get(segments.size() - 1);

            Airport origin = new Airport(firstSegment.path("departure").path("iataCode").asText());
            Airport destination = new Airport(lastSegment.path("arrival").path("iataCode").asText());
            OffsetDateTime departureTime = OffsetDateTime.parse(firstSegment.path("departure").path("at").asText());
            OffsetDateTime arrivalTime = OffsetDateTime.parse(lastSegment.path("arrival").path("at").asText());
            Duration duration = Duration.parse(itinerary.path("duration").asText());

            JsonNode priceNode = offerNode.path("price");
            BigDecimal amount = new BigDecimal(priceNode.path("grandTotal").asText("0"));
            String currency = priceNode.path("currency").asText("USD");
            Price price = new Price(amount, currency);

            String airline = "UNKNOWN";
            JsonNode validatingAirlineCodes = offerNode.path("validatingAirlineCodes");
            if (validatingAirlineCodes.isArray() && validatingAirlineCodes.size() > 0) {
                airline = validatingAirlineCodes.get(0).asText("UNKNOWN");
            }

            String offerId = offerNode.path("id").asText(UUID.randomUUID().toString());
            Route route = new Route(origin, destination, departureTime, arrivalTime, duration);
            return new FlightOffer(offerId, airline, route, price);
        } catch (DateTimeParseException | IllegalArgumentException | NullPointerException ex) {
            return null;
        }
    }
}
