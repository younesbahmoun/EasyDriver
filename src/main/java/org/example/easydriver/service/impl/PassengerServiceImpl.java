package org.example.easydriver.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.easydriver.dto.Passenger.PassengerCreateRequest;
import org.example.easydriver.dto.Passenger.PassengerResponse;
import org.example.easydriver.dto.Passenger.PassengerUpdateRequest;
import org.example.easydriver.entity.Passenger;
import org.example.easydriver.entity.User;
import org.example.easydriver.enums.Role;
import org.example.easydriver.exception.DuplicateResourceException;
import org.example.easydriver.exception.ResourceNotFoundException;
import org.example.easydriver.mapper.PassengerMapper;
import org.example.easydriver.repository.PassengerRepository;
import org.example.easydriver.repository.UserRepository;
import org.example.easydriver.service.interfaces.PassengerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PassengerServiceImpl implements PassengerService {

    private final PassengerRepository passengerRepository;
    private final UserRepository userRepository;
    private final PassengerMapper passengerMapper;

    @Override
    public PassengerResponse create(PassengerCreateRequest request) {

        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        log.info("Creating passenger with email: {}", normalizedEmail);

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            log.warn("Passenger creation rejected: email already exists: {}", normalizedEmail);
            throw new DuplicateResourceException("Passenger email already exists: " + normalizedEmail);
        }

        User user = passengerMapper.toUser(request);
        user.setEmail(normalizedEmail);
        user.setRole(Role.PASSENGER);

        User savedUser = userRepository.save(user);

        Passenger passenger = Passenger.builder()
                .user(savedUser)
                .build();

        Passenger savedPassenger = passengerRepository.save(passenger);

        log.info("Passenger created successfully with id: {}", savedPassenger.getId());

        return passengerMapper.toResponse(savedPassenger);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PassengerResponse> getAll() {

        return passengerRepository.findAll()
                .stream()
                .map(passengerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PassengerResponse getById(Long id) {

        Passenger passenger = findPassengerById(id);

        return passengerMapper.toResponse(passenger);
    }

    @Override
    @Transactional(readOnly = true)
    public PassengerResponse getByEmail(String email) {

        Passenger passenger = passengerRepository.findByUserEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Passenger not found with email: " + email));

        return passengerMapper.toResponse(passenger);
    }

    @Override
    public PassengerResponse update(Long id, PassengerUpdateRequest request) {

        log.info("Updating passenger with id: {}", id);

        Passenger passenger = findPassengerById(id);
        User user = passenger.getUser();

        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, user.getId())) {
            throw new DuplicateResourceException("Passenger email already exists: " + normalizedEmail);
        }

        passengerMapper.updateUser(request, user);
        user.setEmail(normalizedEmail);

        userRepository.save(user);

        log.info("Passenger updated successfully with id: {}", id);

        return passengerMapper.toResponse(passenger);
    }

    @Override
    public void delete(Long id) {

        log.info("Deleting passenger with id: {}", id);

        Passenger passenger = findPassengerById(id);
        User user = passenger.getUser();

        passengerRepository.delete(passenger);
        userRepository.delete(user);

        log.info("Passenger deleted successfully with id: {}", id);
    }

    private Passenger findPassengerById(Long id) {

        return passengerRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Passenger not found with id: {}", id);
                    return new ResourceNotFoundException("Passenger not found with id: " + id);
                });
    }
}
