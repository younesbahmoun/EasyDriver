package org.example.easydriver.repository;

import org.example.easydriver.entity.Reservation;
import org.example.easydriver.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

//    COALESCE return 0 not null if trip have 0 reservation
    @Query("""
        SELECT COALESCE(SUM(r.numberOfSeats), 0)
        FROM Reservation r
        WHERE r.trip.id = :tripId
        AND r.status = :status
        """)
    Integer sumReservedSeats(
            @Param("tripId") Long tripId,
            @Param("status") ReservationStatus status
    );

    boolean existsByTripIdAndPassengerIdAndStatus(
            Long tripId,
            Long passengerId,
            ReservationStatus status
    );

    List<Reservation> findByPassengerIdOrderByCreatedAtDesc(Long passengerId);

    Optional<Reservation> findByIdAndPassengerId(Long id, Long passengerId);

    @Modifying
    @Query("""
    UPDATE Reservation r
    SET r.status = :cancelledStatus
    WHERE r.trip.id = :tripId
      AND r.status = :confirmedStatus
    """)
    int cancelConfirmedReservations(
            @Param("tripId") Long tripId,
            @Param("confirmedStatus") ReservationStatus confirmedStatus,
            @Param("cancelledStatus") ReservationStatus cancelledStatus
    );
}
