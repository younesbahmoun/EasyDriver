package org.example.easydriver.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.easydriver.dto.Driver.DriverCreateRequest;
import org.example.easydriver.dto.Driver.DriverResponse;
import org.example.easydriver.dto.Driver.DriverUpdateRequest;
import org.example.easydriver.entity.Driver;
import org.example.easydriver.entity.User;
import org.example.easydriver.enums.Role;
import org.example.easydriver.exception.DuplicateResourceException;
import org.example.easydriver.exception.ResourceNotFoundException;
import org.example.easydriver.mapper.DriverMapper;
import org.example.easydriver.repository.DriverRepository;
import org.example.easydriver.repository.UserRepository;
import org.example.easydriver.service.interfaces.DriverService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DriverServiceImpl implements DriverService {

    private final DriverRepository driverRepository;
    private final UserRepository userRepository;
    private final DriverMapper driverMapper;

    @Override
    public DriverResponse create(DriverCreateRequest request) {

        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        String normalizedLicense = request.licenseNumber().trim();

        log.info("Creating driver with email: {}", normalizedEmail);

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Driver email already exists: " + normalizedEmail);
        }

        if (driverRepository.existsByLicenseNumber(normalizedLicense)) {
            throw new DuplicateResourceException("License number already exists: " + normalizedLicense);
        }

        User user = driverMapper.toUser(request);
        user.setEmail(normalizedEmail);
        user.setRole(Role.DRIVER);

        User savedUser = userRepository.save(user);

        Driver driver = driverMapper.toEntity(request);
        driver.setLicenseNumber(normalizedLicense);
        driver.setUser(savedUser);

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
        User user = driver.getUser();

        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        String normalizedLicense = request.licenseNumber().trim();

        if (userRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, user.getId())) {
            throw new DuplicateResourceException("Driver email already exists: " + normalizedEmail);
        }

        if (driverRepository.existsByLicenseNumberAndIdNot(normalizedLicense, id)) {
            throw new DuplicateResourceException("License number already exists: " + normalizedLicense);
        }

        driverMapper.updateUser(request, user);
        user.setEmail(normalizedEmail);

        driverMapper.updateEntity(request, driver);
        driver.setLicenseNumber(normalizedLicense);

        userRepository.save(user);
        Driver updatedDriver = driverRepository.save(driver);

        log.info("Driver updated successfully with id: {}", id);

        return driverMapper.toResponse(updatedDriver);
    }

    @Override
    public void delete(Long id) {

        log.info("Deleting driver with id: {}", id);

        Driver driver = findDriverById(id);
        User user = driver.getUser();

        driverRepository.delete(driver);
        userRepository.delete(user);

        log.info("Driver deleted successfully with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DriverResponse> searchByNameOrEmail(String keyword, Pageable pageable) {

        return driverRepository.searchByNameOrEmail(keyword.trim(), pageable)
                .map(driverMapper::toResponse);
    }

    private Driver findDriverById(Long id) {

        return driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + id));
    }
}
