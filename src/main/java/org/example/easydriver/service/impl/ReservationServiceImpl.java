package org.example.easydriver.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.easydriver.dto.Reservation.ReservationCreateRequest;
import org.example.easydriver.dto.Reservation.ReservationResponse;
import org.example.easydriver.entity.Passenger;
import org.example.easydriver.entity.Reservation;
import org.example.easydriver.entity.StopPoint;
import org.example.easydriver.entity.Trip;
import org.example.easydriver.enums.ReservationStatus;
import org.example.easydriver.enums.TripStatus;
import org.example.easydriver.exception.BusinessRuleException;
import org.example.easydriver.exception.ResourceNotFoundException;
import org.example.easydriver.mapper.ReservationMapper;
import org.example.easydriver.repository.PassengerRepository;
import org.example.easydriver.repository.ReservationRepository;
import org.example.easydriver.repository.StopPointRepository;
import org.example.easydriver.repository.TripRepository;
import org.example.easydriver.service.interfaces.ReservationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final TripRepository tripRepository;
    private final PassengerRepository passengerRepository;
    private final StopPointRepository stopPointRepository;
    private final ReservationMapper reservationMapper;

    @Override
    @Transactional
    public ReservationResponse create(ReservationCreateRequest request) {

        // 1. Lock the trip to prevent concurrent reservations
        Trip trip = tripRepository.findByIdForUpdate(request.tripId())
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found."));

        // 2. Check trip status
        if (trip.getStatus() != TripStatus.PUBLISHED) {
            throw new BusinessRuleException("Reservations are only allowed on published trips.");
        }

        // 3. Load passenger
        Passenger passenger = passengerRepository.findById(request.passengerId())
                .orElseThrow(() -> new ResourceNotFoundException("Passenger not found."));

        // 4. Prevent driver from booking their own trip
        if (trip.getVehicle().getDriver().getUser().getId().equals(passenger.getUser().getId())) {
            throw new BusinessRuleException("A driver cannot book a seat on their own trip.");
        }

        // 5. Check existing confirmed reservation
        boolean alreadyReserved = reservationRepository.existsByTripIdAndPassengerIdAndStatus(
                trip.getId(), passenger.getId(), ReservationStatus.CONFIRMED);

        if (alreadyReserved) {
            throw new BusinessRuleException("Passenger already has a confirmed reservation for this trip.");
        }

        // 6. Load pickup and drop-off points belonging to this trip
        StopPoint pickupPoint = stopPointRepository.findByIdAndTripId(request.pickupPointId(), trip.getId())
                .orElseThrow(() -> new BusinessRuleException("Pickup point does not belong to this trip."));

        StopPoint dropOffPoint = stopPointRepository.findByIdAndTripId(request.dropOffPointId(), trip.getId())
                .orElseThrow(() -> new BusinessRuleException("Drop-off point does not belong to this trip."));

        // 7. Check pickup is in the future and comes before drop-off
        if (!pickupPoint.getPassageTime().isAfter(LocalDateTime.now())) {
            throw new BusinessRuleException("Pickup time must be in the future.");
        }

        if (pickupPoint.getStopOrder() >= dropOffPoint.getStopOrder()) {
            throw new BusinessRuleException("Pickup point must be before drop-off point.");
        }

        // 8. Calculate remaining seats
        int reservedSeats = reservationRepository.sumReservedSeats(trip.getId(), ReservationStatus.CONFIRMED);
        int remainingSeats = trip.getAvailableSeats() - reservedSeats;

        if (request.numberOfSeats() > remainingSeats) {
            throw new BusinessRuleException("Not enough seats available for this reservation.");
        }

        // 9. Calculate segment price
        BigDecimal segmentPrice = dropOffPoint.getPriceFromDeparture().subtract(pickupPoint.getPriceFromDeparture());
        BigDecimal totalAmount = segmentPrice.multiply(BigDecimal.valueOf(request.numberOfSeats()));

        // 10. Create reservation
        Reservation reservation = reservationMapper.toEntity(request);
        reservation.setTrip(trip);
        reservation.setPassenger(passenger);
        reservation.setPickupPoint(pickupPoint);
        reservation.setDropOffPoint(dropOffPoint);
        reservation.setTotalAmount(totalAmount);
        reservation.setStatus(ReservationStatus.CONFIRMED);

        Reservation savedReservation = reservationRepository.save(reservation);

        // 11. Update trip status
        int newRemainingSeats = remainingSeats - request.numberOfSeats();

        if (newRemainingSeats == 0) {
            trip.setStatus(TripStatus.FULL);
        }

        log.info("Reservation created successfully. ID: {}, Trip ID: {}", savedReservation.getId(), trip.getId());

        return reservationMapper.toResponse(savedReservation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getMyReservations(Long passengerId) {

        if (!passengerRepository.existsById(passengerId)) {
            throw new ResourceNotFoundException("Passenger not found.");
        }

        return reservationRepository.findByPassengerIdOrderByCreatedAtDesc(passengerId).stream()
                .map(reservationMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void cancel(Long reservationId, Long passengerId) {

        // 1. Find reservation to get its trip ID
        Reservation initialReservation = reservationRepository.findByIdAndPassengerId(reservationId, passengerId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found."));

        Long tripId = initialReservation.getTrip().getId();

        // 2. Lock trip first, using the same lock order as create()
        Trip trip = tripRepository.findByIdForUpdate(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found."));

        // 3. Reload reservation after acquiring the trip lock
        Reservation reservation = reservationRepository.findByIdAndPassengerId(reservationId, passengerId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found."));

        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new BusinessRuleException("Only confirmed reservations can be cancelled.");
        }

        // 4. Get the actual trip departure time (first stop point)
        StopPoint departurePoint = trip.getStopPoints()
                .stream()
                .min(Comparator.comparing(StopPoint::getStopOrder))
                .orElseThrow(() -> new BusinessRuleException("Trip has no departure point."));

        // 5. Check 24-hour cancellation deadline
        if (LocalDateTime.now().isAfter(departurePoint.getPassageTime().minusHours(24))) {
            throw new BusinessRuleException("Reservations can only be cancelled at least 24 hours before departure.");
        }

        // 6. Cancel and flush reservation before recalculating seats
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.saveAndFlush(reservation);

        // 7. Recalculate remaining seats
        int reservedSeats = reservationRepository.sumReservedSeats(trip.getId(), ReservationStatus.CONFIRMED);
        int remainingSeats = trip.getAvailableSeats() - reservedSeats;

        // 8. Reopen trip if seats become available
        if (remainingSeats > 0 && trip.getStatus() == TripStatus.FULL) {
            trip.setStatus(TripStatus.PUBLISHED);
        }

        log.info("Reservation cancelled successfully. ID: {}, Trip ID: {}", reservation.getId(), trip.getId());
    }
}
