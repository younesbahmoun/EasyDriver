package org.example.easydriver.dto.Trip;


import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.example.easydriver.dto.StopPoint.StopPointCreateRequest;

import java.util.List;

public record TripCreateRequest(

        @NotNull(message = "{trip.vehicleId.required}")
        @Positive(message = "{trip.vehicleId.positive}")
        Long vehicleId,

        @NotNull(message = "{trip.availableSeats.required}")
        @Min(value = 1, message = "{trip.availableSeats.min}")
        Integer availableSeats,

        @NotEmpty(message = "{trip.stopPoints.required}")
        @Size(min = 2, message = "{trip.stopPoints.min}")
        List<@Valid StopPointCreateRequest> stopPoints

) {}

