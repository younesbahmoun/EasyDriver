package org.example.easydriver.controller;

import org.example.easydriver.dto.ApiResponse;
import org.example.easydriver.dto.Auth.AuthResponse;
import org.example.easydriver.dto.Auth.LoginRequest;
import org.example.easydriver.dto.Auth.RegisterDriverRequest;
import org.example.easydriver.dto.Auth.RegisterPassengerRequest;
import org.example.easydriver.dto.Auth.RefreshTokenRequest;
import org.example.easydriver.service.interfaces.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register/driver")
    public ResponseEntity<ApiResponse<AuthResponse>> registerDriver(
            @Valid @RequestBody RegisterDriverRequest request) {

        AuthResponse response = authService.registerDriver(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Driver registered successfully"));
    }

    @PostMapping("/register/passenger")
    public ResponseEntity<ApiResponse<AuthResponse>> registerPassenger(
            @Valid @RequestBody RegisterPassengerRequest request) {

        AuthResponse response = authService.registerPassenger(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Passenger registered successfully"));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);
        return ResponseEntity
                .ok(ApiResponse.success(response, "Login successful"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {

        AuthResponse response = authService.refreshToken(request);
        return ResponseEntity
                .ok(ApiResponse.success(response, "Token refreshed successfully"));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @Valid @RequestBody RefreshTokenRequest request) {

        authService.logout(request);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.<Void>success(null, "Logged out successfully"));
    }
}
