package org.example.easydriver.dto.Vehicle;

import java.time.LocalDateTime;

public record VehicleResponse(

        Long id,
        String brand,
        String model,
        String registrationNumber,
        String color,
        Integer maxCapacity,
        Long driverId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {}
