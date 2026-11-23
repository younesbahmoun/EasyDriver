package org.example.easydriver.service;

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
import org.example.easydriver.service.impl.ReservationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
@DisplayName("Reservation Service Unit Tests")
class ReservationServiceImplTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private TripRepository tripRepository;

    @Mock
    private PassengerRepository passengerRepository;

    @Mock
    private StopPointRepository stopPointRepository;

    @Mock
    private ReservationMapper reservationMapper;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    private Trip trip;
    private Passenger passenger;
    private StopPoint pickupPoint;
    private StopPoint dropOffPoint;
    private Reservation reservation;

    private ReservationCreateRequest request;
    private ReservationResponse response;

    private static final Long TRIP_ID = 1L;
    private static final Long PASSENGER_ID = 2L;
    private static final Long RESERVATION_ID = 10L;
    private static final Long PICKUP_POINT_ID = 10L;
    private static final Long DROP_OFF_POINT_ID = 20L;

    private static final BigDecimal PICKUP_PRICE = new BigDecimal("0.00");
    private static final BigDecimal DROP_OFF_PRICE = new BigDecimal("50.00");

    private static final int AVAILABLE_SEATS = 4;
    private static final int NUMBER_OF_SEATS = 2;

    @BeforeEach
    void setUp() {

        // Real domain entities
        trip = Trip.builder()
                .id(TRIP_ID)
                .status(TripStatus.PUBLISHED)
                .availableSeats(AVAILABLE_SEATS)
                .build();

        passenger = Passenger.builder()
                .id(PASSENGER_ID)
                .build();

        pickupPoint = StopPoint.builder()
                .id(PICKUP_POINT_ID)
                .stopOrder(1)
                .priceFromDeparture(PICKUP_PRICE)
                .build();

        dropOffPoint = StopPoint.builder()
                .id(DROP_OFF_POINT_ID)
                .stopOrder(2)
                .priceFromDeparture(DROP_OFF_PRICE)
                .build();

        reservation = Reservation.builder().build();

        request = new ReservationCreateRequest(
                TRIP_ID,
                PASSENGER_ID,
                PICKUP_POINT_ID,
                DROP_OFF_POINT_ID,
                NUMBER_OF_SEATS
        );

        // Response is only used as the mapper's return value
        response = mock(ReservationResponse.class);
    }

    // =========================================================
    // CREATE RESERVATION
    // =========================================================

    @Nested
    @DisplayName("Create Reservation")
    class CreateReservationTests {

        @Test
        @DisplayName("Should create reservation successfully")
        void shouldCreateReservationSuccessfully() {

            givenValidCreateRequest(0);

            ReservationResponse result = reservationService.create(request);

            // Then: response
            assertThat(result).isEqualTo(response);

            // Then: reservation state
            assertThat(reservation.getTrip()).isEqualTo(trip);
            assertThat(reservation.getPassenger()).isEqualTo(passenger);
            assertThat(reservation.getPickupPoint()).isEqualTo(pickupPoint);
            assertThat(reservation.getDropOffPoint()).isEqualTo(dropOffPoint);

            assertThat(reservation.getTotalAmount()).isEqualByComparingTo("100.00");

            assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);

            // Then: repository interactions
            verify(tripRepository).findByIdForUpdate(TRIP_ID);
            verify(reservationRepository).save(reservation);

            // Trip still has available seats
            assertThat(trip.getStatus()).isEqualTo(TripStatus.PUBLISHED);
        }

        @Test
        @DisplayName("Should throw exception when trip does not exist")
        void shouldThrowWhenTripNotFound() {

            when(tripRepository.findByIdForUpdate(TRIP_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> reservationService.create(request))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Trip not found.");

            verifyNoInteractions(passengerRepository);
            verifyNoInteractions(reservationRepository);
            verifyNoInteractions(stopPointRepository);
            verifyNoInteractions(reservationMapper);
        }

        @Test
        @DisplayName("Should reject reservation when trip is not published")
        void shouldRejectWhenTripNotPublished() {

            trip.setStatus(TripStatus.CANCELLED);

            when(tripRepository.findByIdForUpdate(TRIP_ID)).thenReturn(Optional.of(trip));

            assertThatThrownBy(() -> reservationService.create(request))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Reservations are only allowed on published trips.");

            verifyNoInteractions(passengerRepository);
            verifyNoInteractions(reservationRepository);
            verifyNoInteractions(stopPointRepository);
            verifyNoInteractions(reservationMapper);
        }

        @Test
        @DisplayName("Should throw exception when passenger does not exist")
        void shouldThrowWhenPassengerNotFound() {

            when(tripRepository.findByIdForUpdate(TRIP_ID)).thenReturn(Optional.of(trip));

            when(passengerRepository.findById(PASSENGER_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> reservationService.create(request))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Passenger not found.");

            verifyNoInteractions(stopPointRepository);
            verifyNoInteractions(reservationMapper);
        }

        @Test
        @DisplayName("Should reject duplicate confirmed reservation")
        void shouldRejectDuplicateReservation() {

            when(tripRepository.findByIdForUpdate(TRIP_ID)).thenReturn(Optional.of(trip));

            when(passengerRepository.findById(PASSENGER_ID)).thenReturn(Optional.of(passenger));

            when(reservationRepository.existsByTripIdAndPassengerIdAndStatus(TRIP_ID, PASSENGER_ID, ReservationStatus.CONFIRMED)).thenReturn(true);

            assertThatThrownBy(() -> reservationService.create(request))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Passenger already has a confirmed reservation for this trip.");

            verifyNoInteractions(stopPointRepository);
            verify(reservationRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should reject pickup point that does not belong to trip")
        void shouldRejectInvalidPickupPoint() {

            givenTripAndPassengerExist();

            when(stopPointRepository.findByIdAndTripId(PICKUP_POINT_ID, TRIP_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> reservationService.create(request))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Pickup point does not belong to this trip.");

            verify(stopPointRepository, never()).findByIdAndTripId(DROP_OFF_POINT_ID, TRIP_ID);

            verify(reservationRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should reject drop-off point that does not belong to trip")
        void shouldRejectInvalidDropOffPoint() {

            givenTripAndPassengerExist();

            when(stopPointRepository.findByIdAndTripId(PICKUP_POINT_ID, TRIP_ID)).thenReturn(Optional.of(pickupPoint));

            when(stopPointRepository.findByIdAndTripId(DROP_OFF_POINT_ID, TRIP_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> reservationService.create(request))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Drop-off point does not belong to this trip.");

            verify(reservationRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should reject pickup point after drop-off point")
        void shouldRejectInvalidStopPointOrder() {

            givenTripAndPassengerExist();

            pickupPoint.setStopOrder(2);
            dropOffPoint.setStopOrder(1);

            givenStopPointsExist();

            assertThatThrownBy(() -> reservationService.create(request))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Pickup point must be before drop-off point.");

            verify(reservationRepository, never()).save(any());
            verifyNoInteractions(reservationMapper);
        }

        @Test
        @DisplayName("Should reject reservation when there are not enough seats")
        void shouldRejectWhenNotEnoughSeats() {

            givenTripAndPassengerExist();
            givenStopPointsExist();

            when(reservationRepository.sumReservedSeats(TRIP_ID, ReservationStatus.CONFIRMED)).thenReturn(3);

            assertThatThrownBy(() -> reservationService.create(request))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Not enough seats available for this reservation.");

            verify(reservationRepository, never()).save(any());
            verifyNoInteractions(reservationMapper);
        }

        @Test
        @DisplayName("Should mark trip as FULL when all seats are reserved")
        void shouldMarkTripAsFull() {

            givenValidCreateRequest(2);

            reservationService.create(request);

            assertThat(trip.getStatus()).isEqualTo(TripStatus.FULL);

            assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);

            verify(reservationRepository).save(reservation);
        }

        // -----------------------------------------------------
        // Create Reservation Test Helpers
        // -----------------------------------------------------

        private void givenValidCreateRequest(int reservedSeats) {

            givenTripAndPassengerExist();
            givenStopPointsExist();

            when(reservationRepository.sumReservedSeats(TRIP_ID, ReservationStatus.CONFIRMED)).thenReturn(reservedSeats);

            when(reservationMapper.toEntity(request)).thenReturn(reservation);

            when(reservationRepository.save(reservation)).thenReturn(reservation);

            when(reservationMapper.toResponse(reservation)).thenReturn(response);
        }

        private void givenTripAndPassengerExist() {

            when(tripRepository.findByIdForUpdate(TRIP_ID)).thenReturn(Optional.of(trip));

            when(passengerRepository.findById(PASSENGER_ID)).thenReturn(Optional.of(passenger));

            when(reservationRepository.existsByTripIdAndPassengerIdAndStatus(TRIP_ID, PASSENGER_ID, ReservationStatus.CONFIRMED)).thenReturn(false);
        }

        private void givenStopPointsExist() {

            when(stopPointRepository.findByIdAndTripId(PICKUP_POINT_ID, TRIP_ID)).thenReturn(Optional.of(pickupPoint));

            when(stopPointRepository.findByIdAndTripId(DROP_OFF_POINT_ID, TRIP_ID)).thenReturn(Optional.of(dropOffPoint));
        }
    }

    // =========================================================
    // GET MY RESERVATIONS
    // =========================================================

    @Nested
    @DisplayName("Get My Reservations")
    class GetMyReservationsTests {

        @Test
        @DisplayName("Should return passenger reservations")
        void shouldReturnReservations() {

            Reservation first = Reservation.builder().build();
            Reservation second = Reservation.builder().build();

            ReservationResponse firstResponse = mock(ReservationResponse.class);
            ReservationResponse secondResponse = mock(ReservationResponse.class);

            when(passengerRepository.existsById(PASSENGER_ID)).thenReturn(true);

            when(reservationRepository.findByPassengerIdOrderByCreatedAtDesc(PASSENGER_ID)).thenReturn(List.of(first, second));

            when(reservationMapper.toResponse(first)).thenReturn(firstResponse);

            when(reservationMapper.toResponse(second)).thenReturn(secondResponse);

            List<ReservationResponse> result = reservationService.getMyReservations(PASSENGER_ID);

            assertThat(result).containsExactly(firstResponse, secondResponse);

            verify(passengerRepository).existsById(PASSENGER_ID);

            verify(reservationRepository).findByPassengerIdOrderByCreatedAtDesc(PASSENGER_ID);

            verify(reservationMapper).toResponse(first);
            verify(reservationMapper).toResponse(second);
        }

        @Test
        @DisplayName("Should return empty list when passenger has no reservations")
        void shouldReturnEmptyListWhenNoReservations() {

            when(passengerRepository.existsById(PASSENGER_ID)).thenReturn(true);

            when(reservationRepository.findByPassengerIdOrderByCreatedAtDesc(PASSENGER_ID)).thenReturn(List.of());

            List<ReservationResponse> result = reservationService.getMyReservations(PASSENGER_ID);

            assertThat(result).isEmpty();

            verifyNoInteractions(reservationMapper);
        }

        @Test
        @DisplayName("Should throw exception when passenger does not exist")
        void shouldThrowWhenPassengerNotFound() {

            when(passengerRepository.existsById(PASSENGER_ID)).thenReturn(false);

            assertThatThrownBy(() -> reservationService.getMyReservations(PASSENGER_ID))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Passenger not found.");

            verifyNoInteractions(reservationRepository);
            verifyNoInteractions(reservationMapper);
        }
    }

    // =========================================================
    // CANCEL RESERVATION
    // =========================================================

    @Nested
    @DisplayName("Cancel Reservation")
    class CancelReservationTests {

        @Test
        @DisplayName("Should cancel reservation successfully")
        void shouldCancelReservationSuccessfully() {

            givenValidCancellation(ReservationStatus.CONFIRMED, TripStatus.PUBLISHED, LocalDateTime.now().plusDays(3), 2);

            reservationService.cancel(RESERVATION_ID, PASSENGER_ID);

            assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);

            assertThat(trip.getStatus()).isEqualTo(TripStatus.PUBLISHED);

            verify(tripRepository).findByIdForUpdate(TRIP_ID);

            verify(reservationRepository, times(2)).findByIdAndPassengerId(RESERVATION_ID, PASSENGER_ID);
        }

        @Test
        @DisplayName("Should throw exception when reservation does not exist")
        void shouldThrowWhenReservationNotFound() {

            when(reservationRepository.findByIdAndPassengerId(RESERVATION_ID, PASSENGER_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> reservationService.cancel(RESERVATION_ID, PASSENGER_ID))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Reservation not found");

            verifyNoInteractions(tripRepository);
        }

        @Test
        @DisplayName("Should throw exception when trip does not exist")
        void shouldThrowWhenTripNotFound() {

            reservation.setTrip(trip);

            when(reservationRepository.findByIdAndPassengerId(RESERVATION_ID, PASSENGER_ID)).thenReturn(Optional.of(reservation));

            when(tripRepository.findByIdForUpdate(TRIP_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> reservationService.cancel(RESERVATION_ID, PASSENGER_ID))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Trip not found");

            verify(reservationRepository, times(1)).findByIdAndPassengerId(RESERVATION_ID, PASSENGER_ID);
        }

        @Test
        @DisplayName("Should reject cancellation of non-confirmed reservation")
        void shouldRejectNonConfirmedReservation() {

            givenReservationAndTripExist(ReservationStatus.CANCELLED);

            assertThatThrownBy(() -> reservationService.cancel(RESERVATION_ID, PASSENGER_ID))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Only confirmed reservations");

            assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);

            verify(reservationRepository, times(2)).findByIdAndPassengerId(RESERVATION_ID, PASSENGER_ID);

            verify(reservationRepository, never()).sumReservedSeats(anyLong(), any());

        }

        @Test
        @DisplayName("Should reopen FULL trip when seats become available")
        void shouldReopenFullTrip() {

            givenValidCancellation(
                    ReservationStatus.CONFIRMED,
                    TripStatus.FULL,
                    LocalDateTime.now().plusDays(3),
                    2
            );

            reservationService.cancel(RESERVATION_ID, PASSENGER_ID);

            assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);

            assertThat(trip.getStatus()).isEqualTo(TripStatus.PUBLISHED);
        }

        @Test
        @DisplayName("Should keep trip FULL when no seats become available")
        void shouldKeepTripFullWhenNoSeatsAvailable() {

            givenValidCancellation(
                    ReservationStatus.CONFIRMED,
                    TripStatus.FULL,
                    LocalDateTime.now().plusDays(3),
                    4
            );

            reservationService.cancel(RESERVATION_ID, PASSENGER_ID);

            assertThat(reservation.getStatus())
                    .isEqualTo(ReservationStatus.CANCELLED);

            assertThat(trip.getStatus())
                    .isEqualTo(TripStatus.FULL);
        }

        @Test
        @DisplayName("Should reject cancellation when trip has no departure point")
        void shouldRejectWhenTripHasNoDeparturePoint() {

            givenReservationAndTripExist(ReservationStatus.CONFIRMED);

            trip.setStopPoints(new ArrayList<>());

            assertThatThrownBy(() -> reservationService.cancel(RESERVATION_ID, PASSENGER_ID))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Trip has no departure point");

            assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
        }

        // -----------------------------------------------------
        // Cancel Reservation Test Helpers
        // -----------------------------------------------------

        private void givenValidCancellation(
                ReservationStatus reservationStatus,
                TripStatus tripStatus,
                LocalDateTime departureTime,
                int reservedSeats
        ) {

            givenReservationAndTripExist(reservationStatus);

            trip.setStatus(tripStatus);

            StopPoint departurePoint = StopPoint.builder()
                    .id(PICKUP_POINT_ID)
                    .stopOrder(0)
                    .passageTime(departureTime)
                    .priceFromDeparture(BigDecimal.ZERO)
                    .build();

            trip.setStopPoints(new ArrayList<>(List.of(departurePoint)));

            when(reservationRepository.sumReservedSeats(TRIP_ID, ReservationStatus.CONFIRMED)).thenReturn(reservedSeats);
        }

        private void givenReservationAndTripExist(ReservationStatus reservationStatus) {

            reservation.setTrip(trip);
            reservation.setStatus(reservationStatus);

            when(reservationRepository.findByIdAndPassengerId(RESERVATION_ID, PASSENGER_ID)).thenReturn(Optional.of(reservation));

            when(tripRepository.findByIdForUpdate(TRIP_ID)).thenReturn(Optional.of(trip));
        }
    }
}