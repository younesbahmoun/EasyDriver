package org.example.easydriver.dto.Trip;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TripSearchRequest(

        @NotBlank(message = "{trip.search.departureCity.required}")
        String departureCity,

        @NotBlank(message = "{trip.search.arrivalCity.required}")
        String arrivalCity,

        @NotNull(message = "{trip.search.date.required}")
        LocalDate date,

        @DecimalMin(value = "0.00", message = "{trip.search.maxPrice.min}")
        @Digits(integer = 8, fraction = 2,
                message = "{trip.search.maxPrice.digits}")
        BigDecimal maxPrice

) {}
