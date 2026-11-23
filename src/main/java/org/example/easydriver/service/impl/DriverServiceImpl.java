package org.example.easydriver.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.easydriver.dto.Driver.DriverCreateRequest;
import org.example.easydriver.dto.Driver.DriverResponse;
import org.example.easydriver.dto.Driver.DriverUpdateRequest;
import org.example.easydriver.entity.Driver;
import org.example.easydriver.exception.DuplicateResourceException;
import org.example.easydriver.exception.ResourceNotFoundException;
import org.example.easydriver.mapper.DriverMapper;
import org.example.easydriver.repository.DriverRepository;
import org.example.easydriver.service.interfaces.DriverService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DriverServiceImpl implements DriverService {

    private final DriverRepository driverRepository;
    private final DriverMapper driverMapper;

    @Override
    public DriverResponse create(DriverCreateRequest request) {

        log.info("Creating driver with email: {}", request.email());

        if (driverRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateResourceException("Driver email already exists: " + request.email());
        }

        if (driverRepository.existsByLicenseNumber(request.licenseNumber())) {
            throw new DuplicateResourceException("License number already exists: " + request.licenseNumber());
        }

        Driver driver = driverMapper.toEntity(request);

        Driver savedDriver = driverRepository.save(driver);

        log.info("Driver created successfully with id: {}", savedDriver.getId());

        return driverMapper.toResponse(savedDriver);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DriverResponse> getAll() {

        return driverRepository.findAll()
                .stream()
                .map(driverMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DriverResponse getById(Long id) {

        Driver driver = findDriverById(id);

        return driverMapper.toResponse(driver);
    }

    @Override
    public DriverResponse update(Long id, DriverUpdateRequest request) {

        log.info("Updating driver with id: {}", id);

        Driver driver = findDriverById(id);

        if (driverRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new DuplicateResourceException("Driver email already exists: " + request.email());
        }

        if (driverRepository.existsByLicenseNumberAndIdNot(request.licenseNumber(), id)) {
            throw new DuplicateResourceException("License number already exists: " + request.licenseNumber());
        }

        driverMapper.updateEntity(request, driver);

        Driver updatedDriver = driverRepository.save(driver);

        log.info("Driver updated successfully with id: {}", id);

        return driverMapper.toResponse(updatedDriver);
    }

    @Override
    public void delete(Long id) {

        log.info("Deleting driver with id: {}", id);

        Driver driver = findDriverById(id);

        driverRepository.delete(driver);

        log.info("Driver deleted successfully with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DriverResponse> searchByNameOrEmail(String keyword, Pageable pageable) {

        return driverRepository.searchByNameOrEmail(keyword.trim(), pageable)
                .map(driverMapper::toResponse);
    }

    private Driver findDriverById(Long id) {

        return driverRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + id));
    }
}