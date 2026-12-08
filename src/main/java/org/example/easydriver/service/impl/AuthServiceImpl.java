package org.example.easydriver.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.easydriver.dto.Auth.RegisterDriverRequest;
import org.example.easydriver.dto.Auth.RegisterPassengerRequest;
import org.example.easydriver.dto.Auth.RegistrationResponse;
import org.example.easydriver.entity.Driver;
import org.example.easydriver.entity.Passenger;
import org.example.easydriver.entity.User;
import org.example.easydriver.enums.Role;
import org.example.easydriver.exception.DuplicateResourceException;
import org.example.easydriver.mapper.AuthMapper;
import org.example.easydriver.repository.DriverRepository;
import org.example.easydriver.repository.PassengerRepository;
import org.example.easydriver.repository.UserRepository;
import org.example.easydriver.service.interfaces.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final DriverRepository driverRepository;
    private final PassengerRepository passengerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthMapper authMapper;

    @Override
    @Transactional
    public RegistrationResponse registerDriver(RegisterDriverRequest request) {

        validateEmail(request.email());

        if (driverRepository.existsByLicenseNumber(request.licenseNumber())) {
            throw new DuplicateResourceException("License number already exists");
        }

        // Create User from DTO
        User user = authMapper.toUser(request);

        // Encode password and assign role
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.DRIVER);

        userRepository.save(user);

        // Create Driver profile
        Driver driver = authMapper.toDriver(request);
        driver.setUser(user);

        driverRepository.save(driver);

        return new RegistrationResponse(
                user.getId(),
                driver.getId(),
                user.getEmail(),
                user.getRole()
        );
    }

    @Override
    @Transactional
    public RegistrationResponse registerPassenger(RegisterPassengerRequest request) {

        validateEmail(request.email());

        // Create User from DTO
        User user = authMapper.toUser(request);

        // Encode password and assign role
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.PASSENGER);

        userRepository.save(user);

        // Create Passenger profile
        Passenger passenger = authMapper.toPassenger(request);
        passenger.setUser(user);

        passengerRepository.save(passenger);

        return new RegistrationResponse(
                user.getId(),
                passenger.getId(),
                user.getEmail(),
                user.getRole()
        );
    }

    private void validateEmail(String email) {

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Email already exists");
        }
    }
}
