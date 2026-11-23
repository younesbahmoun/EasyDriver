package org.example.easydriver.mapper;

import org.example.easydriver.dto.Reservation.ReservationCreateRequest;
import org.example.easydriver.dto.Reservation.ReservationResponse;
import org.example.easydriver.entity.Reservation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReservationMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "trip", ignore = true)
    @Mapping(target = "passenger", ignore = true)
    @Mapping(target = "pickupPoint", ignore = true)
    @Mapping(target = "dropOffPoint", ignore = true)
    @Mapping(target = "totalAmount", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Reservation toEntity(ReservationCreateRequest request);

    @Mapping(target = "tripId", source = "trip.id")
    @Mapping(target = "passengerId", source = "passenger.id")
    @Mapping(target = "pickupPointId", source = "pickupPoint.id")
    @Mapping(target = "pickupCity", source = "pickupPoint.city")
    @Mapping(target = "dropOffPointId", source = "dropOffPoint.id")
    @Mapping(target = "dropOffCity", source = "dropOffPoint.city")
    ReservationResponse toResponse(Reservation reservation);
}
