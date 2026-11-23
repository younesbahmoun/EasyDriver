package org.example.easydriver.dto.Trip;


import org.example.easydriver.dto.StopPoint.StopPointResponse;
import org.example.easydriver.enums.TripStatus;

import java.time.LocalDateTime;
import java.util.List;

public record TripResponse(
        Long id,
        Long vehicleId,
        Long driverId,
        Integer availableSeats,
        TripStatus status,
        List<StopPointResponse> stopPoints,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
