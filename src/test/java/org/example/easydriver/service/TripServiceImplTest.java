package org.example.easydriver.service;

import org.example.easydriver.dto.StopPoint.StopPointCreateRequest;
import org.example.easydriver.dto.Trip.TripCreateRequest;
import org.example.easydriver.dto.Trip.TripResponse;
import org.example.easydriver.dto.Trip.TripSearchRequest;
import org.example.easydriver.dto.Trip.TripSearchResponse;
import org.example.easydriver.entity.Driver;
import org.example.easydriver.entity.StopPoint;
import org.example.easydriver.entity.Trip;
import org.example.easydriver.entity.Vehicle;
import org.example.easydriver.enums.ReservationStatus;
import org.example.easydriver.enums.TripStatus;
import org.example.easydriver.exception.AccessDeniedException;
import org.example.easydriver.exception.BusinessRuleException;
import org.example.easydriver.exception.ResourceNotFoundException;
import org.example.easydriver.mapper.TripMapper;
import org.example.easydriver.repository.ReservationRepository;
import org.example.easydriver.repository.TripRepository;
import org.example.easydriver.repository.VehicleRepository;
import org.example.easydriver.repository.projection.TripSearchProjection;
import org.example.easydriver.service.impl.TripServiceImpl;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
//import org.springframework.security.access.AccessDeniedException as SpringAccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.STRICT_STUBS)
@DisplayName("Trip Service Unit Tests")
class TripServiceImplTest {

    @Mock
    private TripRepository tripRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private TripMapper tripMapper;

    @InjectMocks
    private TripServiceImpl tripService;

    private Driver driver;
    private Vehicle vehicle;
    private Trip trip;

    private TripCreateRequest createRequest;
    private TripResponse tripResponse;

    private List<StopPointCreateRequest> validStopPoints;

    @BeforeEach
    void setUp() {

        driver = Driver.builder()
                .id(1L)
                .firstName("Younes")
                .lastName("Bahmoun")
                .email("younes@test.com")
                .licenseNumber("LIC-123")
                .build();

        vehicle = Vehicle.builder()
                .id(1L)
                .brand("Toyota")
                .model("Corolla")
                .registrationNumber("12345-A-6")
                .color("White")
                .maxCapacity(4)
                .driver(driver)
                .build();

        trip = Trip.builder()
                .id(1L)
                .availableSeats(3)
                .status(TripStatus.PUBLISHED)
                .vehicle(vehicle)
                .stopPoints(new ArrayList<>())
                .build();

        validStopPoints = List.of(
                new StopPointCreateRequest(
                        "Casablanca",
                        0,
                        LocalDateTime.now().plusDays(2),
                        BigDecimal.ZERO
                ),
                new StopPointCreateRequest(
                        "Marrakech",
                        1,
                        LocalDateTime.now().plusDays(2).plusHours(3),
                        new BigDecimal("100.00")
                )
        );

        createRequest = new TripCreateRequest(
                1L,
                3,
                validStopPoints
        );

        tripResponse = mock(TripResponse.class);
    }

    // =========================
    // PUBLISH
    // =========================

    @Nested
    @DisplayName("Publish Trip")
    class PublishTests {

        @Test
        @DisplayName("Should publish trip successfully")
        void shouldPublishTripSuccessfully() {

            StopPoint firstPoint = StopPoint.builder()
                    .city("Casablanca")
                    .stopOrder(0)
                    .passageTime(validStopPoints.get(0).passageTime())
                    .priceFromDeparture(BigDecimal.ZERO)
                    .build();

            StopPoint secondPoint = StopPoint.builder()
                    .city("Marrakech")
                    .stopOrder(1)
                    .passageTime(validStopPoints.get(1).passageTime())
                    .priceFromDeparture(new BigDecimal("100.00"))
                    .build();

            when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));

            when(tripMapper.toEntity(createRequest)).thenReturn(trip);

            when(tripMapper.toEntity(validStopPoints.get(0))).thenReturn(firstPoint);

            when(tripMapper.toEntity(validStopPoints.get(1))).thenReturn(secondPoint);

            when(tripRepository.save(trip)).thenReturn(trip);

            when(tripMapper.toResponse(trip)).thenReturn(tripResponse);

            TripResponse result = tripService.publish(createRequest);

            assertThat(result).isEqualTo(tripResponse);
            assertThat(trip.getVehicle()).isEqualTo(vehicle);
            assertThat(trip.getStopPoints()).hasSize(2);
            assertThat(trip.getStopPoints().get(0).getTrip()).isEqualTo(trip);
            assertThat(trip.getStopPoints().get(1).getTrip()).isEqualTo(trip);

            verify(vehicleRepository).findById(1L);
            verify(tripMapper).toEntity(createRequest);
            verify(tripRepository).save(trip);
            verify(tripMapper).toResponse(trip);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when vehicle does not exist")
        void shouldThrowExceptionWhenVehicleDoesNotExist() {

            when(vehicleRepository.findById(1L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> tripService.publish(createRequest))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Vehicle not found with id: 1");

            verify(vehicleRepository).findById(1L);
            verifyNoInteractions(tripMapper);
            verify(tripRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should reject available seats exceeding vehicle capacity")
        void shouldRejectSeatsExceedingVehicleCapacity() {

            TripCreateRequest request = new TripCreateRequest(
                    1L,
                    5,
                    validStopPoints
            );

            when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));

            assertThatThrownBy(() -> tripService.publish(request))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Available seats cannot exceed vehicle capacity");

            verify(vehicleRepository).findById(1L);
            verifyNoInteractions(tripMapper);
            verify(tripRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should reject stop point orders that are not consecutive")
        void shouldRejectInvalidStopPointOrders() {

            List<StopPointCreateRequest> points = List.of(
                    validStopPoints.getFirst(),
                    new StopPointCreateRequest(
                            "Marrakech",
                            2,
                            LocalDateTime.now().plusDays(2).plusHours(3),
                            new BigDecimal("100.00")
                    )
            );

            TripCreateRequest request = new TripCreateRequest(1L, 3, points);

            when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));

            assertThatThrownBy(() -> tripService.publish(request))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Stop point orders must start at 0");

            verifyNoInteractions(tripMapper);
            verify(tripRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should reject duplicate cities")
        void shouldRejectDuplicateCities() {

            List<StopPointCreateRequest> points = List.of(
                    validStopPoints.getFirst(),
                    new StopPointCreateRequest(
                            " casablanca ",
                            1,
                            LocalDateTime.now().plusDays(2).plusHours(3),
                            new BigDecimal("100.00")
                    )
            );

            TripCreateRequest request = new TripCreateRequest(1L, 3, points);

            when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));

            assertThatThrownBy(() -> tripService.publish(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("A city cannot appear more than once");

            verifyNoInteractions(tripMapper);
            verify(tripRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should reject departure time in the past")
        void shouldRejectPastDepartureTime() {

            List<StopPointCreateRequest> points = List.of(
                    new StopPointCreateRequest(
                            "Casablanca",
                            0,
                            LocalDateTime.now().minusHours(1),
                            BigDecimal.ZERO
                    ),
                    validStopPoints.get(1)
            );

            TripCreateRequest request = new TripCreateRequest(1L, 3, points);

            when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));

            assertThatThrownBy(() -> tripService.publish(request))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Trip departure must be in the future");

            verifyNoInteractions(tripMapper);
            verify(tripRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should reject stop point times that are not strictly increasing")
        void shouldRejectInvalidPassageTimes() {

            LocalDateTime sameTime = LocalDateTime.now().plusDays(2).plusHours(2);

            List<StopPointCreateRequest> points = List.of(
                    new StopPointCreateRequest(
                            "Casablanca", 0, sameTime, BigDecimal.ZERO
                    ),
                    new StopPointCreateRequest(
                            "Marrakech", 1, sameTime, new BigDecimal("100.00")
                    )
            );

            TripCreateRequest request = new TripCreateRequest(1L, 3, points);

            when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));


            assertThatThrownBy(() -> tripService.publish(request))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Stop point passage times must be strictly increasing.");

            verifyNoInteractions(tripMapper);
            verify(tripRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should reject departure point price different from zero")
        void shouldRejectNonZeroDeparturePrice() {

            List<StopPointCreateRequest> points = List.of(
                    new StopPointCreateRequest(
                            "Casablanca",
                            0,
                            LocalDateTime.now().plusDays(2),
                            new BigDecimal("10.00")
                    ),
                    validStopPoints.get(1)
            );

            TripCreateRequest request = new TripCreateRequest(1L, 3, points);

            when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));

            assertThatThrownBy(() -> tripService.publish(request))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("departure point price must be zero");

            verifyNoInteractions(tripMapper);
            verify(tripRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should reject prices that are not strictly increasing")
        void shouldRejectInvalidPrices() {

            List<StopPointCreateRequest> points = List.of(
                    validStopPoints.get(0),
                    new StopPointCreateRequest(
                            "Marrakech",
                            1,
                            validStopPoints.get(1).passageTime(),
                            BigDecimal.ZERO
                    )
            );

            TripCreateRequest request = new TripCreateRequest(1L, 3, points);

            when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));

            assertThatThrownBy(() -> tripService.publish(request))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("prices must be strictly increasing");

            verifyNoInteractions(tripMapper);
            verify(tripRepository, never()).save(any());
        }
    }

    // =========================
    // GET BY ID
    // =========================

    @Nested
    @DisplayName("Get Trip By ID")
    class GetByIdTests {

        @Test
        @DisplayName("Should return trip when ID exists")
        void shouldReturnTripWhenIdExists() {

            when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));

            when(tripMapper.toResponse(trip)).thenReturn(tripResponse);

            TripResponse result = tripService.getById(1L);

            assertThat(result).isEqualTo(tripResponse);

            verify(tripRepository).findById(1L);
            verify(tripMapper).toResponse(trip);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when trip does not exist")
        void shouldThrowExceptionWhenTripDoesNotExist() {

            when(tripRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> tripService.getById(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Trip not found with id: 99");

            verify(tripRepository).findById(99L);
            verifyNoInteractions(tripMapper);
        }
    }

    // =========================
    // GET MY TRIPS
    // =========================

    @Nested
    @DisplayName("Get My Trips")
    class GetMyTripsTests {

        @Test
        @DisplayName("Should return driver's trips")
        void shouldReturnDriversTrips() {

//            List<Trip> tripList = List.of(trip, trip, trip);

            when(tripRepository.findByVehicleDriverId(1L)).thenReturn(List.of(trip));
//            when(tripRepository.findByVehicleDriverId(1L)).thenReturn(tripList);

            when(tripMapper.toResponse(trip)).thenReturn(tripResponse);

            List<TripResponse> result = tripService.getMyTrips(1L);

            assertThat(result)
                    .hasSize(1)
                    .containsExactly(tripResponse);
//                    .hasSize(3)
//                    .containsOnly(tripResponse);

            verify(tripRepository).findByVehicleDriverId(1L);
//            verify(tripMapper, times(3)).toResponse(trip);
            verify(tripMapper).toResponse(trip);
        }

        @Test
        @DisplayName("Should return empty list when driver has no trips")
        void shouldReturnEmptyListWhenDriverHasNoTrips() {

            when(tripRepository.findByVehicleDriverId(1L)).thenReturn(List.of());

            List<TripResponse> result = tripService.getMyTrips(1L);

            assertThat(result).isEmpty();

            verify(tripRepository).findByVehicleDriverId(1L);
            verifyNoInteractions(tripMapper);
        }
    }

    // =========================
    // SEARCH TRIPS
    // =========================

    @Nested
    @DisplayName("Search Trips")
    class SearchTripsTests {

        private TripSearchRequest searchRequest;

        @BeforeEach
        void setUpSearchRequest() {
            searchRequest = new TripSearchRequest(
                    "Casablanca",
                    "Marrakech",
                    LocalDate.now().plusDays(2),
                    new BigDecimal("200.00")
            );
        }

        @Test
        @DisplayName("Should return paginated search results")
        void shouldReturnPaginatedSearchResults() {

            TripSearchProjection projection = mock(TripSearchProjection.class);

            when(projection.getTripId()).thenReturn(1L);
            when(projection.getVehicleId()).thenReturn(1L);
            when(projection.getDriverId()).thenReturn(1L);
            when(projection.getAvailableSeats()).thenReturn(3);
            when(projection.getDepartureCity()).thenReturn("Casablanca");
            when(projection.getArrivalCity()).thenReturn("Marrakech");
            when(projection.getDepartureTime())
                    .thenReturn(LocalDateTime.now().plusDays(2));
            when(projection.getArrivalTime())
                    .thenReturn(LocalDateTime.now().plusDays(2).plusHours(3));
            when(projection.getSegmentPrice())
                    .thenReturn(new BigDecimal("100.00"));

            Page<TripSearchProjection> projectionPage =
                    new PageImpl<>(List.of(projection));

            when(tripRepository.searchTrips(
                    eq("Casablanca"),
                    eq("Marrakech"),
                    any(LocalDateTime.class),
                    any(LocalDateTime.class),
                    eq(new BigDecimal("200.00")),
                    eq(TripStatus.PUBLISHED),
                    any(Pageable.class)
            )).thenReturn(projectionPage);

            Page<TripSearchResponse> result =
                    tripService.searchTrips(searchRequest, 0, 10);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getTotalElements()).isEqualTo(1);

            TripSearchResponse response = result.getContent().get(0);

            assertThat(response.tripId()).isEqualTo(1L);
            assertThat(response.departureCity()).isEqualTo("Casablanca");
            assertThat(response.arrivalCity()).isEqualTo("Marrakech");
            assertThat(response.segmentPrice())
                    .isEqualByComparingTo("100.00");

            verify(tripRepository).searchTrips(
                    eq("Casablanca"),
                    eq("Marrakech"),
                    any(LocalDateTime.class),
                    any(LocalDateTime.class),
                    eq(new BigDecimal("200.00")),
                    eq(TripStatus.PUBLISHED),
                    any(Pageable.class)
            );
        }

        @Test
        @DisplayName("Should reject negative page number")
        void shouldRejectNegativePage() {

            assertThatThrownBy(() ->
                    tripService.searchTrips(searchRequest, -1, 10))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Invalid pagination parameters");

            verifyNoInteractions(tripRepository);
        }

        @Test
        @DisplayName("Should reject page size less than one")
        void shouldRejectInvalidPageSize() {

            assertThatThrownBy(() ->
                    tripService.searchTrips(searchRequest, 0, 0))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Invalid pagination parameters");

            verifyNoInteractions(tripRepository);
        }

        @Test
        @DisplayName("Should reject page size greater than one hundred")
        void shouldRejectPageSizeGreaterThanMaximum() {

            assertThatThrownBy(() ->
                    tripService.searchTrips(searchRequest, 0, 101))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Invalid pagination parameters");

            verifyNoInteractions(tripRepository);
        }

        @Test
        @DisplayName("Should reject identical departure and arrival cities")
        void shouldRejectSameDepartureAndArrivalCity() {

            TripSearchRequest request = new TripSearchRequest(
                    "Casablanca",
                    " casablanca ",
                    LocalDate.now().plusDays(2),
                    null
            );

            assertThatThrownBy(() ->
                    tripService.searchTrips(request, 0, 10))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining(
                            "Departure city and arrival city must be different");

            verifyNoInteractions(tripRepository);
        }
    }

    // =========================
    // CANCEL TRIP
    // =========================

    @Nested
    @DisplayName("Cancel Trip")
    class CancelTests {

        @Test
        @DisplayName("Should cancel trip and its confirmed reservations")
        void shouldCancelTripSuccessfully() {

            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(trip));

            when(reservationRepository.cancelConfirmedReservations(
                    1L,
                    ReservationStatus.CONFIRMED,
                    ReservationStatus.CANCELLED
            )).thenReturn(2);

            tripService.cancel(1L, 1L);

            assertThat(trip.getStatus()).isEqualTo(TripStatus.CANCELLED);

            verify(tripRepository).findByIdForUpdate(1L);

            verify(reservationRepository).cancelConfirmedReservations(
                    1L,
                    ReservationStatus.CONFIRMED,
                    ReservationStatus.CANCELLED
            );
        }

        @Test
        @DisplayName("Should reject cancellation when trip is already completed")
        void shouldRejectCancellationWhenTripIsCompleted() {

            trip.setStatus(TripStatus.COMPLETED);

            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(trip));

            assertThatThrownBy(() -> tripService.cancel(1L, 1L))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Only published or full trips can be cancelled");

            verifyNoInteractions(reservationRepository);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when trip does not exist")
        void shouldThrowExceptionWhenTripDoesNotExist() {

            when(tripRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> tripService.cancel(99L, 1L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Trip not found with id: 99");

            verifyNoInteractions(reservationRepository);
        }

        @Test
        @DisplayName("Should throw AccessDeniedException when driver does not own trip")
        void shouldRejectCancellationByAnotherDriver() {

            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(trip));

            assertThatThrownBy(() -> tripService.cancel(1L, 99L))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessageContaining("not allowed to access this trip");

            verifyNoInteractions(reservationRepository);
        }
    }

    // =========================
    // COMPLETE TRIP
    // =========================

    @Nested
    @DisplayName("Complete Trip")
    class CompleteTests {

        @Test
        @DisplayName("Should complete trip after departure time")
        void shouldCompleteTripAfterDeparture() {

            StopPoint departure = StopPoint.builder()
                    .city("Casablanca")
                    .stopOrder(0)
                    .passageTime(LocalDateTime.now().minusHours(1))
                    .priceFromDeparture(BigDecimal.ZERO)
                    .trip(trip)
                    .build();

            trip.setStopPoints(new ArrayList<>(List.of(departure)));

            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(trip));

            tripService.complete(1L, 1L);

            assertThat(trip.getStatus()).isEqualTo(TripStatus.COMPLETED);

            verify(tripRepository).findByIdForUpdate(1L);
            verifyNoInteractions(reservationRepository);
        }

        @Test
        @DisplayName("Should reject completing trip before departure time")
        void shouldRejectCompletingTripBeforeDeparture() {

            StopPoint departure = StopPoint.builder()
                    .city("Casablanca")
                    .stopOrder(0)
                    .passageTime(LocalDateTime.now().plusHours(2))
                    .priceFromDeparture(BigDecimal.ZERO)
                    .trip(trip)
                    .build();

            trip.setStopPoints(new ArrayList<>(List.of(departure)));

            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(trip));

            assertThatThrownBy(() -> tripService.complete(1L, 1L))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("A trip cannot be completed before its departure time");

            assertThat(trip.getStatus()).isEqualTo(TripStatus.PUBLISHED);
        }

        @Test
        @DisplayName("Should reject completing a cancelled trip")
        void shouldRejectCompletingCancelledTrip() {

            trip.setStatus(TripStatus.CANCELLED);

            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(trip));

            assertThatThrownBy(() -> tripService.complete(1L, 1L))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Only published or full trips can be completed");
        }

        @Test
        @DisplayName("Should throw AccessDeniedException when another driver tries to complete trip")
        void shouldRejectCompletionByAnotherDriver() {

            when(tripRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(trip));

            assertThatThrownBy(() -> tripService.complete(1L, 99L))
                    .isInstanceOf(AccessDeniedException.class)
                    .hasMessageContaining("not allowed to access this trip");
        }
    }
}
