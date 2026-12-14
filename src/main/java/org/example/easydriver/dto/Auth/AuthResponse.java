package org.example.easydriver.dto.Auth;

import org.example.easydriver.enums.Role;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        Long userId,
        String email,
        Role role
) {
    public AuthResponse(String accessToken, String refreshToken, Long userId, String email, Role role) {
        this(accessToken, refreshToken, "Bearer", userId, email, role);
    }
}
