package org.example.easydriver.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.easydriver.dto.Auth.*;
import org.example.easydriver.entity.Driver;
import org.example.easydriver.entity.Passenger;
import org.example.easydriver.entity.RefreshToken;
import org.example.easydriver.entity.User;
import org.example.easydriver.enums.Role;
import org.example.easydriver.exception.DuplicateResourceException;
import org.example.easydriver.exception.ResourceNotFoundException;
import org.example.easydriver.mapper.AuthMapper;
import org.example.easydriver.repository.DriverRepository;
import org.example.easydriver.repository.PassengerRepository;
import org.example.easydriver.repository.UserRepository;
import org.example.easydriver.security.JwtService;
import org.example.easydriver.security.RefreshTokenService;
import org.example.easydriver.service.interfaces.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final DriverRepository driverRepository;
    private final PassengerRepository passengerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthMapper authMapper;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public AuthResponse registerDriver(RegisterDriverRequest request) {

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

        // Issue JWT tokens immediately after registration (auto-login)
        String accessToken = jwtService.generateAccessToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        return new AuthResponse(
                accessToken,
                refreshToken.getToken(),
                user.getId(),
                user.getEmail(),
                user.getRole()
        );
    }

    @Override
    @Transactional
    public AuthResponse registerPassenger(RegisterPassengerRequest request) {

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

        // Issue JWT tokens immediately after registration (auto-login)
        String accessToken = jwtService.generateAccessToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        return new AuthResponse(
                accessToken,
                refreshToken.getToken(),
                user.getId(),
                user.getEmail(),
                user.getRole()
        );
    }

    // Dans AuthServiceImpl
    @Transactional
    @Override
    public AuthResponse login(LoginRequest request) {

        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String accessToken = jwtService.generateAccessToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        return new AuthResponse(
                accessToken,
                refreshToken.getToken(),
                user.getId(),
                user.getEmail(),
                user.getRole()
        );
    }

    @Transactional
    @Override
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken rotatedToken = refreshTokenService.verifyAndRotate(request.refreshToken());
        User user = rotatedToken.getUser();
        String newAccessToken = jwtService.generateAccessToken(user);

        return new AuthResponse(
                newAccessToken,
                rotatedToken.getToken(),
                user.getId(),
                user.getEmail(),
                user.getRole()
        );
    }

    @Transactional
    @Override
    public void logout(RefreshTokenRequest request) {
        refreshTokenService.revokeToken(request.refreshToken());
    }

    private void validateEmail(String email) {

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Email already exists");
        }
    }
}
