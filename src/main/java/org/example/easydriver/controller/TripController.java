package org.example.easydriver.controller;

import org.example.easydriver.dto.ApiResponse;
import org.example.easydriver.dto.Trip.TripCreateRequest;
import org.example.easydriver.dto.Trip.TripResponse;
import org.example.easydriver.dto.Trip.TripSearchRequest;
import org.example.easydriver.dto.Trip.TripSearchResponse;
import org.example.easydriver.service.interfaces.TripService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequestMapping("/api/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    @PostMapping
    public ResponseEntity<ApiResponse<TripResponse>> publish(
            @Valid @RequestBody TripCreateRequest request) {

        TripResponse response = tripService.publish(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Trip published successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TripResponse>> getById(@PathVariable Long id) {
        TripResponse response = tripService.getById(id);
        return ResponseEntity
                .ok(ApiResponse.success(response, "Trip retrieved successfully"));
    }

    @GetMapping("/driver/{driverId}")
    public ResponseEntity<ApiResponse<List<TripResponse>>> getMyTrips(@PathVariable Long driverId) {
        List<TripResponse> response = tripService.getMyTrips(driverId);
        return ResponseEntity
                .ok(ApiResponse.success(response, "Driver trips retrieved successfully"));
    }

    @PatchMapping("/{tripId}/cancel")
    public ResponseEntity<Void> cancel(
            @PathVariable Long tripId,
            @RequestParam Long driverId) {

        tripService.cancel(tripId, driverId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{tripId}/complete")
    public ResponseEntity<Void> complete(
            @PathVariable Long tripId,
            @RequestParam Long driverId) {

        tripService.complete(tripId, driverId);
        return ResponseEntity.noContent().build();
    }
}
