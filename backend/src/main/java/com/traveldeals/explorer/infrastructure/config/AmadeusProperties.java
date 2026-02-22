package com.traveldeals.explorer.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.amadeus")
public record AmadeusProperties(
        String baseUrl,
        String tokenPath,
        String flightSearchPath,
        String clientId,
        String clientSecret,
        Integer requestTimeoutSeconds
) {
}
