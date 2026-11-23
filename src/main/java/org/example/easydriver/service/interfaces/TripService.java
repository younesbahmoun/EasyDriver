package org.example.easydriver.service.interfaces;


import org.example.easydriver.dto.Trip.TripCreateRequest;
import org.example.easydriver.dto.Trip.TripResponse;

import java.util.List;

public interface TripService {

    TripResponse publish(TripCreateRequest request);

    TripResponse getById(Long id);

    List<TripResponse> getMyTrips(Long driverId);

    void cancel(Long tripId, Long driverId);

    void complete(Long tripId, Long driverId);
}

