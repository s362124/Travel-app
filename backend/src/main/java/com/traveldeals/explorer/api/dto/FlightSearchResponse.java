package com.traveldeals.explorer.api.dto;

import java.util.List;

public record FlightSearchResponse(List<FlightOfferResponse> offers) {
}
