package com.traveldeals.explorer.api.controller;

import com.traveldeals.explorer.api.dto.ApiDtoMapper;
import com.traveldeals.explorer.api.dto.SavedTripRequest;
import com.traveldeals.explorer.api.dto.SavedTripResponse;
import com.traveldeals.explorer.application.service.SavedTripService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@Validated
@RequestMapping("/api/saved-trips")
@Tag(name = "Saved Trips", description = "Manage saved trip favorites")
public class SavedTripController {

    private final SavedTripService savedTripService;
    private final ApiDtoMapper apiDtoMapper;

    public SavedTripController(SavedTripService savedTripService, ApiDtoMapper apiDtoMapper) {
        this.savedTripService = savedTripService;
        this.apiDtoMapper = apiDtoMapper;
    }

    @PostMapping
    @Operation(summary = "Save a trip")
    public ResponseEntity<SavedTripResponse> save(@Valid @RequestBody SavedTripRequest request) {
        var savedTrip = savedTripService.create(
                request.airline(),
                apiDtoMapper.toRoute(request),
                apiDtoMapper.toPrice(request)
        );
        SavedTripResponse response = apiDtoMapper.toSavedTripResponse(savedTrip);
        return ResponseEntity.created(URI.create("/api/saved-trips/" + response.id())).body(response);
    }

    @GetMapping
    @Operation(summary = "List saved trips")
    public List<SavedTripResponse> list() {
        return savedTripService.list()
                .stream()
                .map(apiDtoMapper::toSavedTripResponse)
                .toList();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a saved trip")
    public ResponseEntity<Void> delete(@PathVariable @Min(1) Long id) {
        savedTripService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
