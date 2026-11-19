package org.example.easydriver.dto.StopPoint;


import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StopPointResponse(
        Long id,
        String city,
        Integer stopOrder,
        LocalDateTime passageTime,
        BigDecimal priceFromDeparture
) {}

