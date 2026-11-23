package org.example.easydriver.mapper;


import org.example.easydriver.dto.StopPoint.StopPointCreateRequest;
import org.example.easydriver.dto.StopPoint.StopPointResponse;
import org.example.easydriver.dto.Trip.TripCreateRequest;
import org.example.easydriver.dto.Trip.TripResponse;
import org.example.easydriver.entity.StopPoint;
import org.example.easydriver.entity.Trip;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TripMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicle", ignore = true)
    @Mapping(target = "stopPoints", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Trip toEntity(TripCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "trip", ignore = true)
    StopPoint toEntity(StopPointCreateRequest request);

    @Mapping(target = "vehicleId", source = "vehicle.id")
    @Mapping(target = "driverId", source = "vehicle.driver.id")
    TripResponse toResponse(Trip trip);

    StopPointResponse toResponse(StopPoint stopPoint);

    List<StopPointResponse> toStopPointResponses(List<StopPoint> stopPoints);
}

