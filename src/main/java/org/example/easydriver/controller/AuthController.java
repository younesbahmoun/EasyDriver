package org.example.easydriver.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.easydriver.dto.Auth.*;
import org.example.easydriver.service.interfaces.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register/driver")
    public ResponseEntity<RegistrationResponse> registerDriver(@Valid @RequestBody RegisterDriverRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerDriver(request));
    }

    @PostMapping("/register/passenger")
    public ResponseEntity<RegistrationResponse> registerPassenger(@Valid @RequestBody RegisterPassengerRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerPassenger(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(request);
        return ResponseEntity.noContent().build();
    }
}