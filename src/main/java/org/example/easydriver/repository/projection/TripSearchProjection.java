package org.example.easydriver.repository.projection;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface TripSearchProjection {

    Long getTripId();

    Long getVehicleId();

    Long getDriverId();

    Integer getAvailableSeats();

    String getDepartureCity();

    String getArrivalCity();

    LocalDateTime getDepartureTime();

    LocalDateTime getArrivalTime();

    BigDecimal getSegmentPrice();
}
