package com.traveldeals.explorer.infrastructure.client.amadeus;

import com.fasterxml.jackson.databind.JsonNode;
import com.traveldeals.explorer.api.exception.ExternalApiException;
import com.traveldeals.explorer.infrastructure.config.AmadeusProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.locks.ReentrantLock;

@Component
@ConditionalOnProperty(name = "app.flight-search.provider", havingValue = "amadeus")
public class AmadeusTokenClient {

    private final WebClient webClient;
    private final AmadeusProperties properties;
    private final ReentrantLock lock = new ReentrantLock();
    private volatile CachedToken cachedToken;

    public AmadeusTokenClient(
            @Qualifier("amadeusWebClient") WebClient webClient,
            AmadeusProperties properties
    ) {
        this.webClient = webClient;
        this.properties = properties;
    }

    public String getValidToken() {
        validateCredentials();
        CachedToken token = cachedToken;
        if (token != null && token.isValid()) {
            return token.value();
        }

        lock.lock();
        try {
            if (cachedToken != null && cachedToken.isValid()) {
                return cachedToken.value();
            }
            cachedToken = fetchToken();
            return cachedToken.value();
        } finally {
            lock.unlock();
        }
    }

    private void validateCredentials() {
        if (!StringUtils.hasText(properties.clientId()) || !StringUtils.hasText(properties.clientSecret())) {
            throw new ExternalApiException("Amadeus credentials are missing. Set AMADEUS_CLIENT_ID and AMADEUS_CLIENT_SECRET.");
        }
    }

    private CachedToken fetchToken() {
        try {
            JsonNode response = webClient.post()
                    .uri(properties.tokenPath())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData("grant_type", "client_credentials")
                            .with("client_id", properties.clientId())
                            .with("client_secret", properties.clientSecret()))
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block(Duration.ofSeconds(properties.requestTimeoutSeconds()));

            if (response == null || !response.hasNonNull("access_token")) {
                throw new ExternalApiException("Amadeus token response did not include access_token");
            }

            String accessToken = response.get("access_token").asText();
            int expiresInSeconds = response.path("expires_in").asInt(1200);
            Instant expiresAt = Instant.now().plusSeconds(Math.max(expiresInSeconds - 30L, 30L));
            return new CachedToken(accessToken, expiresAt);
        } catch (WebClientResponseException ex) {
            throw new ExternalApiException("Failed to authenticate with Amadeus: " + ex.getStatusCode(), ex);
        } catch (RuntimeException ex) {
            throw new ExternalApiException("Failed to fetch Amadeus access token", ex);
        }
    }

    private record CachedToken(String value, Instant expiresAt) {
        boolean isValid() {
            return Instant.now().isBefore(expiresAt);
        }
    }
}
