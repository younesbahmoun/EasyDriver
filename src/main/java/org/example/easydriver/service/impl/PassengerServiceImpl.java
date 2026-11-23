package org.example.easydriver.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.easydriver.dto.Passenger.PassengerCreateRequest;
import org.example.easydriver.dto.Passenger.PassengerResponse;
import org.example.easydriver.dto.Passenger.PassengerUpdateRequest;
import org.example.easydriver.entity.Passenger;
import org.example.easydriver.exception.DuplicateResourceException;
import org.example.easydriver.exception.ResourceNotFoundException;
import org.example.easydriver.mapper.PassengerMapper;
import org.example.easydriver.repository.PassengerRepository;
import org.example.easydriver.service.interfaces.PassengerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PassengerServiceImpl implements PassengerService {

    private final PassengerRepository passengerRepository;
    private final PassengerMapper passengerMapper;

    @Override
    public PassengerResponse create(PassengerCreateRequest request) {

        log.info("Creating passenger with email: {}", request.email());

        if (passengerRepository.existsByEmailIgnoreCase(request.email())) {

            log.warn("Passenger creation rejected: email already exists: {}", request.email());

            throw new DuplicateResourceException("Passenger email already exists: " + request.email());
        }

        Passenger passenger = passengerMapper.toEntity(request);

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

        Passenger passenger = passengerRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Passenger not found with email: " + email));

        return passengerMapper.toResponse(passenger);
    }

    @Override
    public PassengerResponse update(Long id, PassengerUpdateRequest request) {

        log.info("Updating passenger with id: {}", id);

        Passenger passenger = findPassengerById(id);

        if (passengerRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new DuplicateResourceException("Passenger email already exists: " + request.email());
        }

        passengerMapper.updateEntity(request, passenger);

        Passenger updatedPassenger = passengerRepository.save(passenger);

        log.info("Passenger updated successfully with id: {}", id);

        return passengerMapper.toResponse(updatedPassenger);
    }

    @Override
    public void delete(Long id) {

        log.info("Deleting passenger with id: {}", id);

        Passenger passenger = findPassengerById(id);

        passengerRepository.delete(passenger);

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
