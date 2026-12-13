package org.example.easydriver.controller;

import org.example.easydriver.dto.ApiResponse;
import org.example.easydriver.dto.Reservation.ReservationCreateRequest;
import org.example.easydriver.dto.Reservation.ReservationResponse;
import org.example.easydriver.service.interfaces.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ApiResponse<ReservationResponse>> create(
            @Valid @RequestBody ReservationCreateRequest request) {

        ReservationResponse response = reservationService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Reservation created successfully"));
    }

    @GetMapping("/passenger/{passengerId}")
    public ResponseEntity<ApiResponse<List<ReservationResponse>>> getMyReservations(
            @PathVariable Long passengerId) {

        List<ReservationResponse> response = reservationService.getMyReservations(passengerId);
        return ResponseEntity
                .ok(ApiResponse.success(response, "Reservations retrieved successfully"));
    }

    @PatchMapping("/{reservationId}/cancel")
    public ResponseEntity<Void> cancel(
            @PathVariable Long reservationId,
            @RequestParam Long passengerId) {

        reservationService.cancel(reservationId, passengerId);
        return ResponseEntity.noContent().build();
    }
}
