package org.example.easydriver.service;

import org.example.easydriver.dto.Reservation.ReservationCreateRequest;
import org.example.easydriver.dto.Reservation.ReservationResponse;
import org.example.easydriver.entity.*;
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
import org.example.easydriver.support.MockUsers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.STRICT_STUBS)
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

    private User driverUser;
    private User passengerUser;
    private Driver driver;
    private Vehicle vehicle;
    private Trip trip;
    private Passenger passenger;
    private StopPoint pickupPoint;
    private StopPoint dropOffPoint;
    private Reservation reservation;
    private ReservationCreateRequest createRequest;
    private ReservationResponse reservationResponse;

    @BeforeEach
    void setUp() {

        driverUser = MockUsers.driverUser();
        driverUser.setId(1L);

        passengerUser = MockUsers.passengerUser();
        passengerUser.setId(2L);

        driver = Driver.builder()
                .id(1L)
                .licenseNumber("LIC-123")
                .user(driverUser)
                .build();

        vehicle = Vehicle.builder()
                .id(1L)
                .brand("Toyota")
                .model("Corolla")
                .registrationNumber("12345-A-6")
                .maxCapacity(4)
                .driver(driver)
                .build();

        pickupPoint = StopPoint.builder()
                .id(10L)
                .city("Casablanca")
                .stopOrder(0)
                .passageTime(LocalDateTime.now().plusDays(2))
                .priceFromDeparture(BigDecimal.ZERO)
                .build();

        dropOffPoint = StopPoint.builder()
                .id(20L)
                .city("Marrakech")
                .stopOrder(1)
                .passageTime(LocalDateTime.now().plusDays(2).plusHours(3))
                .priceFromDeparture(new BigDecimal("100.00"))
                .build();

        trip = Trip.builder()
                .id(1L)
                .availableSeats(3)
                .status(TripStatus.PUBLISHED)
                .vehicle(vehicle)
                .stopPoints(List.of(pickupPoint, dropOffPoint))
                .build();

        passenger = Passenger.builder()
                .id(1L)
                .user(passengerUser)
                .build();

        reservation = Reservation.builder()
                .id(1L)
                .numberOfSeats(2)
                .status(ReservationStatus.CONFIRMED)
                .trip(trip)
                .passenger(passenger)
                .pickupPoint(pickupPoint)
                .dropOffPoint(dropOffPoint)
                .build();

        createRequest = new ReservationCreateRequest(
                1L,
                1L,
                10L,
                20L,
                2
        );

        reservationResponse = mock(ReservationResponse.class);
    }

    // =========================
    // CREATE
    // =========================

    @Nested
    @DisplayName("Create Reservation")
    class CreateTests {

        @Test
        @DisplayName("Should create reservation and keep trip PUBLISHED when seats remain")
        void shouldCreateReservationSuccessfully() {

            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(trip));
            when(passengerRepository.findById(1L)).thenReturn(Optional.of(passenger));
            when(reservationRepository.existsByTripIdAndPassengerIdAndStatus(1L, 1L, ReservationStatus.CONFIRMED))
                    .thenReturn(false);
            when(stopPointRepository.findByIdAndTripId(10L, 1L)).thenReturn(Optional.of(pickupPoint));
            when(stopPointRepository.findByIdAndTripId(20L, 1L)).thenReturn(Optional.of(dropOffPoint));
            when(reservationRepository.sumReservedSeats(1L, ReservationStatus.CONFIRMED)).thenReturn(0);
            when(reservationMapper.toEntity(createRequest)).thenReturn(reservation);
            when(reservationRepository.save(reservation)).thenReturn(reservation);
            when(reservationMapper.toResponse(reservation)).thenReturn(reservationResponse);

            ReservationResponse result = reservationService.create(createRequest);

            assertThat(result).isEqualTo(reservationResponse);
            assertThat(reservation.getTotalAmount()).isEqualByComparingTo("200.00");
            assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
            assertThat(trip.getStatus()).isEqualTo(TripStatus.PUBLISHED);

            verify(reservationRepository).save(reservation);
        }

        @Test
        @DisplayName("Should mark trip FULL when last seats are reserved")
        void shouldMarkTripFullWhenNoSeatsRemain() {

            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(trip));
            when(passengerRepository.findById(1L)).thenReturn(Optional.of(passenger));
            when(reservationRepository.existsByTripIdAndPassengerIdAndStatus(1L, 1L, ReservationStatus.CONFIRMED))
                    .thenReturn(false);
            when(stopPointRepository.findByIdAndTripId(10L, 1L)).thenReturn(Optional.of(pickupPoint));
            when(stopPointRepository.findByIdAndTripId(20L, 1L)).thenReturn(Optional.of(dropOffPoint));
            when(reservationRepository.sumReservedSeats(1L, ReservationStatus.CONFIRMED)).thenReturn(1);
            when(reservationMapper.toEntity(createRequest)).thenReturn(reservation);
            when(reservationRepository.save(reservation)).thenReturn(reservation);
            when(reservationMapper.toResponse(reservation)).thenReturn(reservationResponse);

            reservationService.create(createRequest);

            assertThat(trip.getStatus()).isEqualTo(TripStatus.FULL);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when trip does not exist")
        void shouldThrowWhenTripNotFound() {

            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> reservationService.create(createRequest))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Trip not found");

            verifyNoInteractions(passengerRepository, reservationRepository, reservationMapper);
        }

        @Test
        @DisplayName("Should reject reservation when trip is not PUBLISHED")
        void shouldRejectWhenTripNotPublished() {

            trip.setStatus(TripStatus.FULL);
            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(trip));

            assertThatThrownBy(() -> reservationService.create(createRequest))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Reservations are only allowed on published trips");

            verifyNoInteractions(passengerRepository, reservationRepository);
        }

        @Test
        @DisplayName("Should reject when driver tries to book their own trip")
        void shouldRejectDriverBookingOwnTrip() {

            passenger.setUser(driverUser);

            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(trip));
            when(passengerRepository.findById(1L)).thenReturn(Optional.of(passenger));

            assertThatThrownBy(() -> reservationService.create(createRequest))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("A driver cannot book a seat on their own trip");

            verifyNoInteractions(reservationRepository, reservationMapper);
        }

        @Test
        @DisplayName("Should reject duplicate confirmed reservation by same passenger")
        void shouldRejectDuplicateConfirmedReservation() {

            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(trip));
            when(passengerRepository.findById(1L)).thenReturn(Optional.of(passenger));
            when(reservationRepository.existsByTripIdAndPassengerIdAndStatus(1L, 1L, ReservationStatus.CONFIRMED))
                    .thenReturn(true);

            assertThatThrownBy(() -> reservationService.create(createRequest))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Passenger already has a confirmed reservation");

            verify(reservationRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should reject when pickup time is in the past")
        void shouldRejectPastPickupTime() {

            pickupPoint.setPassageTime(LocalDateTime.now().minusMinutes(10));

            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(trip));
            when(passengerRepository.findById(1L)).thenReturn(Optional.of(passenger));
            when(reservationRepository.existsByTripIdAndPassengerIdAndStatus(1L, 1L, ReservationStatus.CONFIRMED))
                    .thenReturn(false);
            when(stopPointRepository.findByIdAndTripId(10L, 1L)).thenReturn(Optional.of(pickupPoint));
            when(stopPointRepository.findByIdAndTripId(20L, 1L)).thenReturn(Optional.of(dropOffPoint));

            assertThatThrownBy(() -> reservationService.create(createRequest))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Pickup time must be in the future");
        }

        @Test
        @DisplayName("Should reject when pickup order is greater than or equal to drop-off order")
        void shouldRejectInvalidStopPointOrder() {

            pickupPoint.setStopOrder(2);
            dropOffPoint.setStopOrder(1);

            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(trip));
            when(passengerRepository.findById(1L)).thenReturn(Optional.of(passenger));
            when(reservationRepository.existsByTripIdAndPassengerIdAndStatus(1L, 1L, ReservationStatus.CONFIRMED))
                    .thenReturn(false);
            when(stopPointRepository.findByIdAndTripId(10L, 1L)).thenReturn(Optional.of(pickupPoint));
            when(stopPointRepository.findByIdAndTripId(20L, 1L)).thenReturn(Optional.of(dropOffPoint));

            assertThatThrownBy(() -> reservationService.create(createRequest))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Pickup point must be before drop-off point");
        }

        @Test
        @DisplayName("Should reject when requested seats exceed remaining seats")
        void shouldRejectWhenNotEnoughSeats() {

            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(trip));
            when(passengerRepository.findById(1L)).thenReturn(Optional.of(passenger));
            when(reservationRepository.existsByTripIdAndPassengerIdAndStatus(1L, 1L, ReservationStatus.CONFIRMED))
                    .thenReturn(false);
            when(stopPointRepository.findByIdAndTripId(10L, 1L)).thenReturn(Optional.of(pickupPoint));
            when(stopPointRepository.findByIdAndTripId(20L, 1L)).thenReturn(Optional.of(dropOffPoint));
            when(reservationRepository.sumReservedSeats(1L, ReservationStatus.CONFIRMED)).thenReturn(2);

            assertThatThrownBy(() -> reservationService.create(createRequest))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Not enough seats available");

            verify(reservationRepository, never()).save(any());
        }
    }

    // =========================
    // GET MY RESERVATIONS
    // =========================

    @Nested
    @DisplayName("Get My Reservations")
    class GetMyReservationsTests {

        @Test
        @DisplayName("Should return passenger reservations")
        void shouldReturnPassengerReservations() {

            when(passengerRepository.existsById(1L)).thenReturn(true);
            when(reservationRepository.findByPassengerIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(reservation));
            when(reservationMapper.toResponse(reservation)).thenReturn(reservationResponse);

            List<ReservationResponse> result = reservationService.getMyReservations(1L);

            assertThat(result).containsExactly(reservationResponse);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when passenger does not exist")
        void shouldThrowWhenPassengerNotFound() {

            when(passengerRepository.existsById(99L)).thenReturn(false);

            assertThatThrownBy(() -> reservationService.getMyReservations(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Passenger not found");

            verifyNoInteractions(reservationRepository, reservationMapper);
        }
    }

    // =========================
    // CANCEL
    // =========================

    @Nested
    @DisplayName("Cancel Reservation")
    class CancelTests {

        @Test
        @DisplayName("Should cancel reservation and reopen FULL trip to PUBLISHED")
        void shouldCancelReservationAndReopenTrip() {

            trip.setStatus(TripStatus.FULL);

            when(reservationRepository.findByIdAndPassengerId(1L, 1L)).thenReturn(Optional.of(reservation));
            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(trip));
            when(reservationRepository.sumReservedSeats(1L, ReservationStatus.CONFIRMED)).thenReturn(1);

            reservationService.cancel(1L, 1L);

            assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
            assertThat(trip.getStatus()).isEqualTo(TripStatus.PUBLISHED);

            verify(reservationRepository).saveAndFlush(reservation);
        }

        @Test
        @DisplayName("Should reject cancellation when reservation is not CONFIRMED")
        void shouldRejectWhenReservationAlreadyCancelled() {

            reservation.setStatus(ReservationStatus.CANCELLED);

            when(reservationRepository.findByIdAndPassengerId(1L, 1L)).thenReturn(Optional.of(reservation));
            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(trip));

            assertThatThrownBy(() -> reservationService.cancel(1L, 1L))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Only confirmed reservations can be cancelled");

            verify(reservationRepository, never()).saveAndFlush(any());
        }

        @Test
        @DisplayName("Should reject cancellation less than 24 hours before departure")
        void shouldRejectCancellationWithin24Hours() {

            pickupPoint.setPassageTime(LocalDateTime.now().plusHours(12));

            when(reservationRepository.findByIdAndPassengerId(1L, 1L)).thenReturn(Optional.of(reservation));
            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(trip));

            assertThatThrownBy(() -> reservationService.cancel(1L, 1L))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("at least 24 hours before departure");

            verify(reservationRepository, never()).saveAndFlush(any());
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when reservation does not belong to passenger")
        void shouldThrowWhenReservationNotFound() {

            when(reservationRepository.findByIdAndPassengerId(1L, 99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> reservationService.cancel(1L, 99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Reservation not found");

            verifyNoInteractions(tripRepository);
        }
    }
}
