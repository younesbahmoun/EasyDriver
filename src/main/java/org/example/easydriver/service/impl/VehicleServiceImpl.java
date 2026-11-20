package org.example.easydriver.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.easydriver.dto.Vehicle.VehicleCreateRequest;
import org.example.easydriver.dto.Vehicle.VehicleResponse;
import org.example.easydriver.dto.Vehicle.VehicleUpdateRequest;
import org.example.easydriver.entity.Driver;
import org.example.easydriver.entity.Vehicle;
import org.example.easydriver.exception.BusinessRuleException;
import org.example.easydriver.exception.DuplicateResourceException;
import org.example.easydriver.exception.ResourceNotFoundException;
import org.example.easydriver.mapper.VehicleMapper;
import org.example.easydriver.repository.DriverRepository;
import org.example.easydriver.repository.TripRepository;
import org.example.easydriver.repository.VehicleRepository;
import org.example.easydriver.service.interfaces.VehicleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final TripRepository tripRepository;
    private final VehicleMapper vehicleMapper;

    @Override
    public VehicleResponse create(VehicleCreateRequest request) {

        log.info("Creating vehicle with registration number: {}", request.registrationNumber());

        if (vehicleRepository.existsByRegistrationNumberIgnoreCase(request.registrationNumber())) {

            log.warn("Vehicle creation rejected: registration number already exists: {}", request.registrationNumber());

            throw new DuplicateResourceException("Vehicle registration number already exists: " + request.registrationNumber());
        }

        Driver driver = findDriverById(request.driverId());

        Vehicle vehicle = vehicleMapper.toEntity(request);

        vehicle.setDriver(driver);

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        log.info("Vehicle created successfully with id: {}", savedVehicle.getId());

        return vehicleMapper.toResponse(savedVehicle);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponse> getAll() {

        return vehicleRepository.findAll()
                .stream()
                .map(vehicleMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse getById(Long id) {

        Vehicle vehicle = findVehicleById(id);

        return vehicleMapper.toResponse(vehicle);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponse> getByDriverId(Long driverId) {

        findDriverById(driverId);

        return vehicleRepository.findByDriverId(driverId)
                .stream()
                .map(vehicleMapper::toResponse)
                .toList();
    }

    @Override
    public VehicleResponse update(Long id, VehicleUpdateRequest request) {

        log.info("Updating vehicle with id: {}", id);

        Vehicle vehicle = findVehicleById(id);

        if (vehicleRepository.existsByRegistrationNumberIgnoreCaseAndIdNot(request.registrationNumber(), id)) {

            log.warn("Vehicle update rejected: registration number already exists: {}", request.registrationNumber());

            throw new DuplicateResourceException("Vehicle registration number already exists: " + request.registrationNumber());
        }

        vehicleMapper.updateEntity(request, vehicle);

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);

        log.info("Vehicle updated successfully with id: {}", id);

        return vehicleMapper.toResponse(updatedVehicle);
    }

    @Override
    @Transactional
    public void delete(Long id) {

        log.info("Deleting vehicle with id: {}", id);

        Vehicle vehicle = findVehicleById(id);

        if (tripRepository.existsByVehicleId(id)) {
            throw new BusinessRuleException("Cannot delete vehicle because it is associated with one or more trips.");
        }

        vehicleRepository.delete(vehicle);

        log.info("Vehicle deleted successfully with id: {}", id);
    }

    private Vehicle findVehicleById(Long id) {

        return vehicleRepository.findById(id)
                .orElseThrow(() -> {

                    log.warn("Vehicle not found with id: {}", id);

                    return new ResourceNotFoundException("Vehicle not found with id: " + id);
                });
    }

    private Driver findDriverById(Long id) {

        return driverRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Driver not found with id: {}", id);

                    return new ResourceNotFoundException("Driver not found with id: " + id);
                });
    }
}
