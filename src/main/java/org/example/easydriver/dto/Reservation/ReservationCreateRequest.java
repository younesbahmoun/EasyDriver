package org.example.easydriver.dto.Reservation;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReservationCreateRequest(

        @NotNull(message = "{reservation.tripId.required}")
        @Positive(message = "{reservation.tripId.positive}")
        Long tripId,

        @NotNull(message = "{reservation.passengerId.required}")
        @Positive(message = "{reservation.passengerId.positive}")
        Long passengerId,

        @NotNull(message = "{reservation.pickupPointId.required}")
        @Positive(message = "{reservation.pickupPointId.positive}")
        Long pickupPointId,

        @NotNull(message = "{reservation.dropOffPointId.required}")
        @Positive(message = "{reservation.dropOffPointId.positive}")
        Long dropOffPointId,

        @NotNull(message = "{reservation.numberOfSeats.required}")
        @Min(value = 1, message = "{reservation.numberOfSeats.min}")
        Integer numberOfSeats

) {}
