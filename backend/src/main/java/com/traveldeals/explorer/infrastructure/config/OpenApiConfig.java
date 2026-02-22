package com.traveldeals.explorer.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI travelDealsOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Travel Deals Explorer API")
                .description("REST API for searching flights and managing saved trip favorites")
                .version("v1")
                .contact(new Contact().name("Travel Deals Explorer")));
    }
}
