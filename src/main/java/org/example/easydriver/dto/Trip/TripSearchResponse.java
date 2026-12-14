package org.example.easydriver.dto.Trip;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TripSearchResponse(
        Long tripId,
        Long vehicleId,
        Long driverId,
        Integer availableSeats,
        String departureCity,
        String arrivalCity,
        LocalDateTime departureTime,
        LocalDateTime arrivalTime,
        BigDecimal segmentPrice
) {}
