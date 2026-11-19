package org.example.easydriver.dto.StopPoint;


import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StopPointCreateRequest(

        @NotBlank(message = "{trip.stopPoint.city.required}")
        @Size(max = 100, message = "{trip.stopPoint.city.size}")
        String city,

        @NotNull(message = "{trip.stopPoint.order.required}")
        @Min(value = 0, message = "{trip.stopPoint.order.min}")
        Integer stopOrder,

        @NotNull(message = "{trip.stopPoint.passageTime.required}")
        LocalDateTime passageTime,

        @NotNull(message = "{trip.stopPoint.price.required}")
        @DecimalMin(value = "0.00", message = "{trip.stopPoint.price.min}")
        @Digits(integer = 8, fraction = 2, message = "{trip.stopPoint.price.digits}")
        BigDecimal priceFromDeparture

) {}

