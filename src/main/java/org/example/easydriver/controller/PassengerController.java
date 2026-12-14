package org.example.easydriver.controller;

import org.example.easydriver.dto.ApiResponse;
import org.example.easydriver.dto.Passenger.PassengerCreateRequest;
import org.example.easydriver.dto.Passenger.PassengerResponse;
import org.example.easydriver.dto.Passenger.PassengerUpdateRequest;
import org.example.easydriver.service.interfaces.PassengerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/passengers")
@RequiredArgsConstructor
public class PassengerController {

    private final PassengerService passengerService;

    @PostMapping
    public ResponseEntity<ApiResponse<PassengerResponse>> create(
            @Valid @RequestBody PassengerCreateRequest request) {

        PassengerResponse response = passengerService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Passenger created successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PassengerResponse>>> getAll() {
        List<PassengerResponse> response = passengerService.getAll();
        return ResponseEntity
                .ok(ApiResponse.success(response, "Passengers retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PassengerResponse>> getById(@PathVariable Long id) {
        PassengerResponse response = passengerService.getById(id);
        return ResponseEntity
                .ok(ApiResponse.success(response, "Passenger retrieved successfully"));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PassengerResponse>> getByEmail(@RequestParam String email) {
        PassengerResponse response = passengerService.getByEmail(email);
        return ResponseEntity
                .ok(ApiResponse.success(response, "Passenger retrieved successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PassengerResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody PassengerUpdateRequest request) {

        PassengerResponse response = passengerService.update(id, request);
        return ResponseEntity
                .ok(ApiResponse.success(response, "Passenger updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        passengerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
