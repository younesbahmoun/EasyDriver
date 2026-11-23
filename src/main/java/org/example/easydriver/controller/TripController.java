package org.example.easydriver.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.easydriver.dto.Trip.TripCreateRequest;
import org.example.easydriver.dto.Trip.TripResponse;
import org.example.easydriver.dto.Trip.TripSearchRequest;
import org.example.easydriver.dto.Trip.TripSearchResponse;
import org.example.easydriver.service.interfaces.TripService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    @PostMapping
    public ResponseEntity<TripResponse> publish(@Valid @RequestBody TripCreateRequest request) {

        TripResponse response = tripService.publish(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TripResponse> getById(@PathVariable Long id) {

        return ResponseEntity.ok(tripService.getById(id));
    }

    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<TripResponse>> getMyTrips(@PathVariable Long driverId) {

        return ResponseEntity.ok(tripService.getMyTrips(driverId));
    }

    @PatchMapping("/{tripId}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long tripId, @RequestParam Long driverId) {

        tripService.cancel(tripId, driverId);
    }

    @PatchMapping("/{tripId}/complete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void complete(@PathVariable Long tripId, @RequestParam Long driverId) {

        tripService.complete(tripId, driverId);
    }
}

