package org.example.easydriver.dto.Reservation;

import org.example.easydriver.enums.ReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        Long tripId,
        Long passengerId,
        Long pickupPointId,
        String pickupCity,
        Long dropOffPointId,
        String dropOffCity,
        Integer numberOfSeats,
        BigDecimal totalAmount,
        ReservationStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
