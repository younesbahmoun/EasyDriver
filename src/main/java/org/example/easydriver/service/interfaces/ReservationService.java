package org.example.easydriver.service.interfaces;

import org.example.easydriver.dto.Reservation.ReservationCreateRequest;
import org.example.easydriver.dto.Reservation.ReservationResponse;

import java.util.List;

public interface ReservationService {

    ReservationResponse create(ReservationCreateRequest request);

    List<ReservationResponse> getMyReservations(Long passengerId);

    void cancel(Long reservationId, Long passengerId);
}
