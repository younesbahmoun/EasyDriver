package org.example.easydriver.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.easydriver.dto.Reservation.ReservationCreateRequest;
import org.example.easydriver.dto.Reservation.ReservationResponse;
import org.example.easydriver.service.interfaces.ReservationService;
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
    public ResponseEntity<ReservationResponse> create(@Valid @RequestBody ReservationCreateRequest request) {

        ReservationResponse response = reservationService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/passenger/{passengerId}")
    public ResponseEntity<List<ReservationResponse>> getMyReservations(@PathVariable Long passengerId) {

        return ResponseEntity.ok(reservationService.getMyReservations(passengerId));
    }

    @PatchMapping("/{reservationId}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable Long reservationId, @RequestParam Long passengerId) {

        reservationService.cancel(reservationId, passengerId);

        return ResponseEntity.noContent().build();
    }
}