package org.example.easydriver.service.impl;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.easydriver.dto.StopPoint.StopPointCreateRequest;
import org.example.easydriver.dto.Trip.TripCreateRequest;
import org.example.easydriver.dto.Trip.TripResponse;
import org.example.easydriver.dto.Trip.TripSearchRequest;
import org.example.easydriver.dto.Trip.TripSearchResponse;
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
import org.example.easydriver.service.interfaces.TripService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TripServiceImpl implements TripService {

    private final TripRepository tripRepository;
    private final VehicleRepository vehicleRepository;
    private final ReservationRepository reservationRepository;
    private final TripMapper tripMapper;

    @Override
    @Transactional
    public TripResponse publish(TripCreateRequest request) {

        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + request.vehicleId()));

        validateAvailableSeats(request.availableSeats(), vehicle);
        validateStopPoints(request.stopPoints());

        Trip trip = tripMapper.toEntity(request);
        trip.setVehicle(vehicle);

        List<StopPoint> stopPoints = request.stopPoints().stream()
                .sorted(Comparator.comparing(StopPointCreateRequest::stopOrder))
                .map(stopPointRequest -> {
                    StopPoint stopPoint = tripMapper.toEntity(stopPointRequest);
                    stopPoint.setTrip(trip);
                    return stopPoint;
                })
//                .toList(); // java 21 : Unmodifiable List
                .collect(Collectors.toCollection(ArrayList::new));


        trip.setStopPoints(stopPoints); // UnsupportedOperationException if use .toList()
//        trip.setStopPoints(new ArrayList<>(stopPoints));

        Trip savedTrip = tripRepository.save(trip);

        log.info("Trip published successfully with id: {}", savedTrip.getId());

        return tripMapper.toResponse(savedTrip);
    }

    @Override
    @Transactional(readOnly = true)
    public TripResponse getById(Long id) {

        Trip trip = findTripById(id);

        return tripMapper.toResponse(trip);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TripResponse> getMyTrips(Long driverId) {

        return tripRepository.findByVehicleDriverId(driverId)
                .stream()
                .map(tripMapper::toResponse)
                .toList();
    }

    private void validateAvailableSeats(Integer availableSeats, Vehicle vehicle) {

        if (availableSeats > vehicle.getMaxCapacity()) {
            throw new BusinessRuleException("Available seats cannot exceed vehicle capacity.");
        }
    }

    private void validateStopPoints(List<StopPointCreateRequest> stopPoints) {

        List<StopPointCreateRequest> sortedPoints = stopPoints.stream()
                .sorted(Comparator.comparing(StopPointCreateRequest::stopOrder))
                .toList();

        validateOrders(sortedPoints);
        validateCities(sortedPoints);
        validatePassageTimes(sortedPoints);
        validatePrices(sortedPoints);
    }

    private void validateOrders(List<StopPointCreateRequest> points) {

        for (int i = 0; i < points.size(); i++) {

            if (points.get(i).stopOrder() != i) {
                throw new BusinessRuleException("Stop point orders must start at 0 and be consecutive.");
            }
        }
    }

    private void validateCities(List<StopPointCreateRequest> points) {

        Set<String> cities = new HashSet<>();

        for (StopPointCreateRequest point : points) {

            String normalizedCity = point.city().trim().toLowerCase(Locale.ROOT);

            if (!cities.add(normalizedCity)) {
                throw new IllegalArgumentException("A city cannot appear more than once in the same trip.");
            }
        }
    }

    private void validatePassageTimes(List<StopPointCreateRequest> points) {

        LocalDateTime now = LocalDateTime.now();

        if (!points.getFirst().passageTime().isAfter(now)) {
            throw new BusinessRuleException("Trip departure must be in the future.");
        }

        for (int i = 1; i < points.size(); i++) {

            if (points.get(i).passageTime().isBefore(points.get(i - 1).passageTime())) {

                throw new BusinessRuleException("Stop point passage times must be strictly increasing.");
            }
        }
    }

    private void validatePrices(List<StopPointCreateRequest> points) {

        if (points.getFirst().priceFromDeparture().compareTo(BigDecimal.ZERO) != 0) {

            throw new BusinessRuleException("The departure point price must be zero.");
        }

        for (int i = 1; i < points.size(); i++) {

            if (points.get(i).priceFromDeparture().compareTo(points.get(i - 1).priceFromDeparture()) <= 0) {

                throw new BusinessRuleException("Stop point prices must be strictly increasing.");
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TripSearchResponse> searchTrips(TripSearchRequest request, int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessRuleException("Invalid pagination parameters.");
        }

        if (request.departureCity().trim().equalsIgnoreCase(request.arrivalCity().trim())) {
            throw new BusinessRuleException("Departure city and arrival city must be different.");
        }

        LocalDateTime startDate = request.date().atStartOfDay();
        LocalDateTime endDate = request.date().plusDays(1).atStartOfDay();

        Pageable pageable = PageRequest.of(page, size);

        Page<TripSearchProjection> results = tripRepository.searchTrips(
                request.departureCity(),
                request.arrivalCity(),
                startDate,
                endDate,
                request.maxPrice(),
                TripStatus.PUBLISHED,
                pageable
        );

        return results.map(result -> new TripSearchResponse(
                result.getTripId(),
                result.getVehicleId(),
                result.getDriverId(),
                result.getAvailableSeats(),
                result.getDepartureCity(),
                result.getArrivalCity(),
                result.getDepartureTime(),
                result.getArrivalTime(),
                result.getSegmentPrice()
        ));
    }

    @Override
    @Transactional
    public void cancel(Long tripId, Long driverId) {

        log.info("Cancelling trip with id: {}", tripId);

        Trip trip = getTripForDriver(tripId, driverId);

        if (trip.getStatus() != TripStatus.PUBLISHED && trip.getStatus() != TripStatus.FULL) {
            throw new BusinessRuleException(
                    "Only published or full trips can be cancelled."
            );
        }

        reservationRepository.cancelConfirmedReservations(
                tripId,
                ReservationStatus.CONFIRMED,
                ReservationStatus.CANCELLED
        );

        trip.setStatus(TripStatus.CANCELLED);

        log.info("Trip cancelled successfully with id: {}", tripId);
    }

    @Override
    @Transactional
    public void complete(Long tripId, Long driverId) {

        log.info("Completing trip with id: {}", tripId);

        Trip trip = getTripForDriver(tripId, driverId);

        if (trip.getStatus() != TripStatus.PUBLISHED && trip.getStatus() != TripStatus.FULL) {
            throw new BusinessRuleException("Only published or full trips can be completed.");
        }

        LocalDateTime departureTime = trip.getStopPoints().stream()
                .min(Comparator.comparing(StopPoint::getStopOrder))
                .orElseThrow(() -> new BusinessRuleException("Trip has no departure point."))
                .getPassageTime();

        if (LocalDateTime.now().isBefore(departureTime)) {
            throw new BusinessRuleException("A trip cannot be completed before its departure time.");
        }

        trip.setStatus(TripStatus.COMPLETED);

        log.info("Trip completed successfully with id: {}", tripId);
    }

    private Trip getTripForDriver(Long tripId, Long driverId) {

        Trip trip = tripRepository.findByIdForUpdate(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found with id: " + tripId));

        if (!trip.getVehicle().getDriver().getId().equals(driverId)) {
            throw new AccessDeniedException("You are not allowed to access this trip.");
        }

        return trip;
    }

    private Trip findTripById(Long id) {

        return tripRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Trip not found with id: " + id));
    }
}

