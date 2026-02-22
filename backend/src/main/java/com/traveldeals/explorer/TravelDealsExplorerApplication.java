package com.traveldeals.explorer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class TravelDealsExplorerApplication {

    public static void main(String[] args) {
        SpringApplication.run(TravelDealsExplorerApplication.class, args);
    }
}
